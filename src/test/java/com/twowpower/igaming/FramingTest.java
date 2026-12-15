package com.twowpower.igaming;

import java.io.*;
import java.net.*;
import java.time.Duration;
import java.util.concurrent.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import static java.nio.charset.StandardCharsets.US_ASCII;
import static org.junit.jupiter.api.Assertions.*;

class FramingTest {
    @ParameterizedTest
    @ValueSource(strings={"invalid","-1","8\r\nContent-Length: 9","2","8192","5000000"})
    void framing(String length) throws Exception {
        try (var server = new ServerSocket(0,1,InetAddress.getByName("127.0.0.1"))) {
            var exchange=CompletableFuture.runAsync(()->{
                try (var socket=server.accept()) {
                    socket.setSoTimeout(3000);
                    var reader=new BufferedReader(new InputStreamReader(socket.getInputStream(),US_ASCII));
                    boolean identity=false;
                    for (String line; !(line=reader.readLine()).isEmpty();)
                        identity |= line.equalsIgnoreCase("Accept-Encoding: identity");
                    assertTrue(identity);
                    var output=socket.getOutputStream();
                    output.write(("HTTP/1.1 200 OK\r\nContent-Type: application/json\r\nContent-Length: "
                            +length+"\r\nConnection: close\r\n\r\n").getBytes(US_ASCII));
                    if (length.equals("5000000")) {
                        output.flush();
                        assertEquals(-1,socket.getInputStream().read());
                    } else {
                        output.write("{\"query\":\"\",\"total_results\":0,\"items\":[]}".getBytes(US_ASCII));
                    }
                } catch (IOException e) { throw new UncheckedIOException(e); }
            });
            var api=new IgamingClient("http://127.0.0.1:"+server.getLocalPort(), Duration.ofSeconds(2));
            var failure=assertThrows(SdkException.class,()->api.searchGames(""));
            if (length.equals("5000000") || length.equals("2")) assertInstanceOf(SdkException.Response.class,failure);
            else assertTrue(failure instanceof SdkException.Network || failure instanceof SdkException.Response);
            exchange.get(4,TimeUnit.SECONDS);
        }
    }
}
