package com.piliofpala.craftstudio.shared.infra.http;

import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatchers;
import org.springframework.http.ResponseEntity;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import javax.net.ssl.SSLSession;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class HttpProxyTest {
    @LocalServerPort
    private int port;

    @Test
    void testHttpProxy() throws Exception {
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:" + port + "/http-proxy?q=1&name=test"))
                .header("Content-Type", "application/json")
                .header("X-Test-Header", "header-from-client")
                .header("X-Override-Header", "original-value")
                .POST(HttpRequest.BodyPublishers.ofString("{\"hello\":\"world\"}"))
                .build();

        HttpResponse<byte[]> response = client.send(request, HttpResponse.BodyHandlers.ofByteArray());

        Assertions.assertEquals(202, response.statusCode());
        Assertions.assertEquals("POST", response.headers().firstValue("X-Received-Method").orElse(null));
        Assertions.assertEquals("q=1&name=test", response.headers().firstValue("X-Received-Query").orElse(null));
        Assertions.assertEquals("header-from-client", response.headers().firstValue("X-Received-Test-Header").orElse(null));
        Assertions.assertEquals("added-by-proxy", response.headers().firstValue("X-Received-Added-Header").orElse(null));
        Assertions.assertEquals("overridden-by-proxy", response.headers().firstValue("X-Received-Override-Header").orElse(null));
        Assertions.assertEquals("{\"hello\":\"world\"}", new String(response.body(), StandardCharsets.UTF_8));
    }

    @Test
    void testHopByHopResponseHeadersAreFiltered() throws Exception {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(request.getQueryString()).thenReturn(null);
        when(request.getHeaderNames()).thenReturn(Collections.emptyEnumeration());
        when(request.getMethod()).thenReturn("GET");

        HttpClient httpClient = mock(HttpClient.class);
        byte[] responseBody = "{\"ok\":true}".getBytes(StandardCharsets.UTF_8);
        HttpResponse<byte[]> upstreamResponse = new ByteArrayHttpResponse(
                200,
                responseBody,
                java.net.http.HttpHeaders.of(Map.of(
                        "Transfer-Encoding", List.of("chunked"),
                        "Content-Length", List.of("11"),
                        "Connection", List.of("keep-alive"),
                        "Keep-Alive", List.of("timeout=5"),
                        "Proxy-Authenticate", List.of("Basic realm=\"internal\""),
                        "Proxy-Authorization", List.of("Basic token"),
                        "TE", List.of("trailers"),
                        "Trailer", List.of("Expires"),
                        "Upgrade", List.of("websocket"),
                        "X-Upstream-Header", List.of("kept")
                ), (name, value) -> true)
        );
        when(httpClient.send(any(HttpRequest.class), ArgumentMatchers.<HttpResponse.BodyHandler<byte[]>>any()))
                .thenReturn(upstreamResponse);

        ResponseEntity<byte[]> response = new HttpProxy(httpClient)
                .forwardRequest(request, null, "http://internal.example/api", null);

        Assertions.assertEquals(200, response.getStatusCode().value());
        Assertions.assertArrayEquals(responseBody, response.getBody());
        Assertions.assertEquals("kept", response.getHeaders().getFirst("X-Upstream-Header"));
        List.of(
                "Transfer-Encoding",
                "Content-Length",
                "Connection",
                "Keep-Alive",
                "Proxy-Authenticate",
                "Proxy-Authorization",
                "TE",
                "Trailer",
                "Upgrade"
        ).forEach(headerName -> Assertions.assertNull(response.getHeaders().getFirst(headerName), headerName));
    }

    private record ByteArrayHttpResponse(int statusCode,
                                         byte[] body,
                                         java.net.http.HttpHeaders headers) implements HttpResponse<byte[]> {
        @Override
        public HttpRequest request() {
            return null;
        }

        @Override
        public Optional<HttpResponse<byte[]>> previousResponse() {
            return Optional.empty();
        }

        @Override
        public URI uri() {
            return URI.create("http://internal.example/api");
        }

        @Override
        public HttpClient.Version version() {
            return HttpClient.Version.HTTP_1_1;
        }

        @Override
        public Optional<SSLSession> sslSession() {
            return Optional.empty();
        }
    }
}
