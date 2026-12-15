package com.twowpower.igaming;

import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.net.*;
import java.time.Duration;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.IntStream;
import static java.nio.charset.StandardCharsets.UTF_8;
import static org.junit.jupiter.api.Assertions.*;

class ClientTest {
    HttpServer server;
    IgamingClient client;
    String origin;
    volatile String path, method, input, accept;
    volatile String mime = "application/json; charset=utf-8";
    volatile byte[] data;
    volatile int status = 200;
    volatile boolean slow, drop, fixed;
    volatile String encoding;
    volatile long declared;
    final java.util.concurrent.CountDownLatch started=new java.util.concurrent.CountDownLatch(1);
    AtomicInteger count = new AtomicInteger();

    @BeforeEach void start() throws Exception {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1",0),0);
        server.createContext("/", exchange -> {
            try (exchange) {
                count.incrementAndGet();
                path = exchange.getRequestURI().toASCIIString();
                method = exchange.getRequestMethod();
                input = new String(exchange.getRequestBody().readAllBytes(), UTF_8);
                accept = exchange.getRequestHeaders().getFirst("Accept");
                if (drop) return;
                exchange.getResponseHeaders().set("Content-Type",mime);
                exchange.getResponseHeaders().set("Location","/secret");
                byte[] bytes = data;
                if (encoding!=null)
                    for (var coding:encoding.split(";",-1)) exchange.getResponseHeaders().add("Content-Encoding",coding);
                exchange.sendResponseHeaders(status,fixed ? bytes.length : declared);
                started.countDown();
                if (slow) {
                    for (int i=0;i<30;i++) {
                        exchange.getResponseBody().write(32);
                        exchange.getResponseBody().flush();
                        try { Thread.sleep(50); } catch (InterruptedException e) { return; }
                    }
                }
                exchange.getResponseBody().write(bytes);
            }
        });
        server.start();
        origin = "http://127.0.0.1:" + server.getAddress().getPort();
        client = new IgamingClient(origin+"/", Duration.ofSeconds(5));
        fixture(GeoResponse.class);
    }
    @AfterEach void stop() { server.stop(0); }
    void fixture(Class<?> type) throws Exception {
        try (var in = getClass().getResourceAsStream("/"+type.getSimpleName()+".json")) {
            data = in.readAllBytes();
        }
    }

    @Test void directory() throws Exception {
        assertEquals("BRL",client.getGeoProfile("BR").currency().code());
        assertEquals("/v1/geo?country=BR",path);
        assertEquals("GET",method);
        fixture(ProviderListResponse.class);
        assertFalse(client.listProviders().providers().isEmpty());
        assertEquals("/v1/providers",path);
        fixture(CatalogResponse.class);
        assertFalse(client.getCatalog().entries().isEmpty());
        assertEquals("/v1/catalog",path);
        fixture(GameSearchResponse.class);
        assertFalse(client.searchGames("a +&%/é").items().isEmpty());
        assertEquals("/v1/games/search?q=a%20%2B%26%25%2F%C3%A9",path);
        client.searchGames("");
        assertEquals("/v1/games/search?q=",path);
        fixture(ComplianceReport.class);
        assertThrows(SdkException.Response.class,()->client.getComplianceReport("br"));
        mime="application/vnd.2wpower.compliance-report+json";
        assertEquals("BR",client.getComplianceReport("BR").jurisdiction().country_code());
        assertEquals(mime,accept);
        assertEquals("/v1/compliance-report?country=BR",path);
    }

    @Test void wagering() throws Exception {
        fixture(WageringCalculationResponse.class);
        var result=client.calculateWagering(new WageringRequest(1.,0.,1.,100.,null));
        assertEquals(WageringType.BONUS_ONLY,result.wagering_type());
        assertEquals("POST",method);
        assertEquals("/v1/calculate/wagering",path);
        assertFalse(input.contains("wagering_type"));
        client.calculateWagering(new WageringRequest(0.,1.,1.,96.,WageringType.DEPOSIT_PLUS_BONUS));
        assertTrue(input.contains("deposit_plus_bonus"));
    }

    @Test void cannotReplay() {
        var publisher=IgamingClient.oneShot(new byte[]{1});
        var bytes=new AtomicInteger();
        var errors=new AtomicInteger();
        var sink=new java.util.concurrent.Flow.Subscriber<java.nio.ByteBuffer>() {
            public void onSubscribe(java.util.concurrent.Flow.Subscription s) { s.request(Long.MAX_VALUE); }
            public void onNext(java.nio.ByteBuffer b) { bytes.addAndGet(b.remaining()); }
            public void onComplete() {}
            public void onError(Throwable e) { errors.incrementAndGet(); }
        };
        publisher.subscribe(sink);
        publisher.subscribe(sink);
        assertEquals(1,bytes.get());
        assertEquals(1,errors.get());
    }

    @Test void lostPostResponse() {
        drop=true;
        assertThrows(SdkException.Network.class,()->client.calculateWagering(new WageringRequest(1.,1.,1.,96.,null)));
        assertEquals(1,count.get());
        assertTrue(input.contains("deposit_amount"));
    }

    @ParameterizedTest @ValueSource(strings={"gzip","br","deflate","bogus","identity, gzip","identity;identity","","identity!"})
    void unsupportedCoding(String coding) {
        encoding=coding;
        assertThrows(SdkException.Response.class,()->client.getGeoProfile("BR"));
    }

    @Test void compressed() throws Exception {
        var buf=new java.io.ByteArrayOutputStream();
        try(var gzip=new java.util.zip.GZIPOutputStream(buf)) { gzip.write(data); }
        data=buf.toByteArray();
        encoding="gzip";
        slow=true;
        assertTimeoutPreemptively(Duration.ofSeconds(1),()->
            assertThrows(SdkException.Response.class,()->client.getGeoProfile("BR")));
    }

    @Test void identityAndLength() {
        fixed=true;
        encoding="IdEnTiTy";
        data=(new String(data,UTF_8)+" ".repeat(2097152-data.length)).getBytes(UTF_8);
        assertEquals("BR",client.getGeoProfile("BR").country_code());
        data=(new String(data,UTF_8)+" ").getBytes(UTF_8);
        assertThrows(SdkException.Response.class,()->client.getGeoProfile("BR"));
        status=500;
        assertEquals(500,assertThrows(SdkException.Http.class,()->client.getGeoProfile("BR")).status());
    }

    @Test void oversizedBeforeBody() {
        declared=5000000;
        slow=true;
        assertTimeoutPreemptively(Duration.ofSeconds(1),()->
            assertThrows(SdkException.Response.class,()->client.getGeoProfile("BR")));
    }

    @Test void interrupt() throws Exception {
        slow=true;
        var interrupted=new java.util.concurrent.CompletableFuture<Boolean>();
        var thread=new Thread(()->{
            try { client.getGeoProfile("BR"); }
            catch (SdkException.Network e) { interrupted.complete(Thread.currentThread().isInterrupted()); }
        });
        thread.start();
        assertTrue(started.await(2,java.util.concurrent.TimeUnit.SECONDS));
        thread.interrupt();
        assertTrue(interrupted.get(2,java.util.concurrent.TimeUnit.SECONDS));
    }

    @Test void deadline() {
        slow=true;
        var shortClient=new IgamingClient(origin,Duration.ofMillis(300));
        assertTimeoutPreemptively(Duration.ofSeconds(4),()->{
            var request=java.util.concurrent.CompletableFuture.runAsync(()->assertThrows(SdkException.Timeout.class,()->shortClient.getGeoProfile("BR")));
            assertTrue(started.await(2,java.util.concurrent.TimeUnit.SECONDS));
            request.get(1100,java.util.concurrent.TimeUnit.MILLISECONDS);
        });
        assertEquals(1,count.get());
        slow=false;
        assertEquals("BR",shortClient.getGeoProfile("BR").country_code());
    }

    @Test void concurrent() {
        IntStream.range(0,16).parallel().forEach(i->assertEquals("BR",client.getGeoProfile("BR").country_code()));
        assertEquals(16,count.get());
    }

    @ParameterizedTest @ValueSource(ints={201,301,307,400,404,422,429,500})
    void statuses(int code) {
        status=code;
        data="secret".getBytes(UTF_8);
        var e=assertThrows(SdkException.Http.class,()->client.getGeoProfile("BR"));
        assertEquals(code,e.status());
        assertFalse(e.toString().contains("secret"));
        assertEquals(1,count.get());
    }

    @Test void size() {
        String value=new String(data,UTF_8)+" ".repeat(2097152-data.length);
        data=value.getBytes(UTF_8);
        client.getGeoProfile("BR");
        data=(value+" ").getBytes(UTF_8);
        assertThrows(SdkException.Response.class,()->client.getGeoProfile("BR"));
    }

    @ParameterizedTest @ValueSource(strings={"text/json","application/jsonx","application/json;charset=latin1"})
    void contentType(String value) {
        mime=value;
        assertThrows(SdkException.Response.class,()->client.getGeoProfile("BR"));
    }

    @ParameterizedTest @ValueSource(strings={"http://localhost","http://127.1","http://127.0.0.1.evil","https://a@b","https://x?","https://x#","https://x/%2F","https://x:65536","ftp://x","http://192.168.0.1","https://host:0","https://host:","https://","http://127.0.0.1./"})
    void unsafeOrigin(String value) {
        assertThrows(SdkException.Input.class,()->new IgamingClient(value,Duration.ofSeconds(1)));
    }

    @Test void badInputs() {
        new IgamingClient();
        new IgamingClient("http://[::1]",Duration.ofMillis(1));
        assertThrows(SdkException.Input.class,()->new IgamingClient(origin,Duration.ZERO));
        assertThrows(SdkException.Input.class,()->client.searchGames("\ud800"));
        assertThrows(SdkException.Input.class,()->client.getComplianceReport("A\n"));
        assertThrows(SdkException.Input.class,()->client.getGeoProfile("ABC"));
        assertEquals(0,count.get());
    }
}
