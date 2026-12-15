package com.twowpower.igaming;

import org.jetbrains.annotations.NotNull;
import java.io.ByteArrayOutputStream;
import java.net.*;
import java.net.http.*;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.*;

/** Thread-safe synchronous directory client. Operations throw {@link SdkException} on failure. */
public final class IgamingClient {
    private static final String JSON = "application/json";
    private static final String REPORT = "application/vnd.2wpower.compliance-report+json";
    private final String base;
    private final Duration timeout;
    private final HttpClient client;

    /** Uses the public API with a 15 second deadline. */
    public IgamingClient() { this("https://api.2wpower.com", Duration.ofSeconds(15)); }

    /**
     * Creates a direct HTTP/1.1 client.
     * @param origin HTTPS origin or literal loopback HTTP origin
     * @param timeout positive deadline representable in nanoseconds
     */
    public IgamingClient(@NotNull String origin, @NotNull Duration timeout) {
        try {
            URI uri = URI.create(origin);
            String host = uri.getHost();
            boolean local = "[::1]".equals(host) || host != null && host.matches("127(\\.(0|[1-9][0-9]{0,2})){3}");
            if (host == null || uri.getRawUserInfo() != null || uri.getRawQuery() != null
                    || uri.getRawFragment() != null || !uri.getRawPath().matches("/?")
                    || uri.getPort() == 0 || uri.getPort() > 65535 || uri.getRawAuthority().endsWith(":")
                    || !(uri.getScheme().equalsIgnoreCase("https")
                    || local && uri.getScheme().equalsIgnoreCase("http")) || timeout.toNanos() <= 0)
                throw new SdkException.Input();
            base = origin.replaceFirst("/$", "");
            this.timeout = timeout;
            client = HttpClient.newBuilder().version(HttpClient.Version.HTTP_1_1)
                    .proxy(HttpClient.Builder.NO_PROXY).followRedirects(HttpClient.Redirect.NEVER)
                    .connectTimeout(timeout).build();
        } catch (RuntimeException e) {
            throw new SdkException.Input();
        }
    }

    private static String country(@NotNull String code) {
        if (code == null || !code.matches("[a-zA-Z]{2}")) throw new SdkException.Input();
        return "?country=" + code;
    }

    /**
     * @param code two ASCII letters
     * @return geographic market profile
     */
    public @NotNull GeoResponse getGeoProfile(@NotNull String code) {
        return call("/v1/geo" + country(code), GeoResponse.class, JSON, null);
    }

    /** @return provider directory */
    public @NotNull ProviderListResponse listProviders() {
        return call("/v1/providers", ProviderListResponse.class, JSON, null);
    }

    /** @return complete catalog */
    public @NotNull CatalogResponse getCatalog() {
        return call("/v1/catalog", CatalogResponse.class, JSON, null);
    }

    /**
     * @param query search text, empty for all games
     * @return matching games
     */
    public @NotNull GameSearchResponse searchGames(@NotNull String query) {
        if (query == null || !StandardCharsets.UTF_8.newEncoder().canEncode(query)) throw new SdkException.Input();
        String encoded = URLEncoder.encode(query, StandardCharsets.UTF_8).replace("+", "%20").replace("*","%2A");
        return call("/v1/games/search?q=" + encoded, GameSearchResponse.class, JSON, null);
    }

    /**
     * @param request wagering inputs in a single currency
     * @return theoretical calculation
     */
    public @NotNull WageringCalculationResponse calculateWagering(@NotNull WageringRequest request) {
        return call("/v1/calculate/wagering", WageringCalculationResponse.class, JSON, Contract.encode(request));
    }

    /**
     * @param code two ASCII letters
     * @return reference snapshot for the jurisdiction
     */
    public @NotNull ComplianceReport getComplianceReport(@NotNull String code) {
        return call("/v1/compliance-report" + country(code), ComplianceReport.class, REPORT, null);
    }

    private <T> T call(String path, Class<T> type, String mime, byte[] body) {
        var builder = HttpRequest.newBuilder(URI.create(base + path)).timeout(timeout).header("Accept", mime).header("Accept-Encoding", "identity");
        if (body != null) builder.header("Content-Type", JSON).POST(oneShot(body));
        long start = System.nanoTime();
        var future = client.sendAsync(builder.build(), info -> new LimitedBody(info, mime));
        try {
            var response = future.get(timeout.toNanos() - (System.nanoTime() - start), TimeUnit.NANOSECONDS);
            if (System.nanoTime() - start > timeout.toNanos()) throw new SdkException.Timeout();
            if (response.statusCode() != 200) throw new SdkException.Http(response.statusCode());
            if (response.body() == null) throw new SdkException.Response();
            return Contract.decode(response.body(), type);
        } catch (TimeoutException e) {
            future.cancel(true);
            throw new SdkException.Timeout();
        } catch (InterruptedException e) {
            future.cancel(true);
            Thread.currentThread().interrupt();
            throw new SdkException.Network();
        } catch (ExecutionException e) {
            if (e.getCause() instanceof HttpTimeoutException) throw new SdkException.Timeout();
            throw new SdkException.Network();
        }
    }

    // A null stream signals that the body cannot be supplied again.
    static HttpRequest.BodyPublisher oneShot(byte[] body) {
        var source = new java.util.concurrent.atomic.AtomicReference<>(new java.io.ByteArrayInputStream(body));
        return HttpRequest.BodyPublishers.fromPublisher(
                HttpRequest.BodyPublishers.ofInputStream(() -> source.getAndSet(null)), body.length);
    }

    private static final class LimitedBody implements HttpResponse.BodySubscriber<byte[]> {
        private final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        private final CompletableFuture<byte[]> result = new CompletableFuture<>();
        private Flow.Subscription subscription;
        private final boolean accept;

        private static boolean validLength(String text) {
            String digits = text.replaceFirst("^0+(?!$)", "");
            return digits.matches("[0-9]{1,7}") && Integer.parseInt(digits) <= 2097152;
        }

        LimitedBody(HttpResponse.ResponseInfo info, String mime) {
            var types = info.headers().allValues("Content-Type");
            var encodings = info.headers().allValues("Content-Encoding");
            var lengths = info.headers().allValues("Content-Length");
            accept = info.statusCode() == 200
                    && (encodings.isEmpty() || encodings.size() == 1 && "identity".equalsIgnoreCase(encodings.get(0)))
                    && (lengths.isEmpty() || lengths.size() == 1 && validLength(lengths.get(0)))
                    && types.size() == 1 && types.get(0).matches(
                "(?i)\\Q" + mime + "\\E(?:[ \\t]*;[ \\t]*charset=(?:utf-8|\"utf-8\"))?");
        }

        public CompletionStage<byte[]> getBody() { return result; }
        public void onSubscribe(Flow.Subscription sub) {
            subscription = sub;
            if (accept) sub.request(1);
            else reject();
        }
        private void reject() {
            result.complete(null);
            subscription.cancel();
        }
        public void onNext(List<ByteBuffer> buffers) {
            for (var buffer : buffers) {
                if (buffer.remaining() > 2097152 - bytes.size()) {
                    reject();
                    return;
                }
                byte[] chunk = new byte[buffer.remaining()];
                buffer.get(chunk);
                bytes.writeBytes(chunk);
            }
            subscription.request(1);
        }
        public void onComplete() { result.complete(bytes.toByteArray()); }
        public void onError(Throwable error) { result.completeExceptionally(error); }
    }
}
