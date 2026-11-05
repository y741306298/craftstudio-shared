package com.piliofpala.craftstudio.shared.infra.http;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Enumeration;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

@Component
public class HttpProxy {
    private static final Set<String> RESTRICTED_REQUEST_HEADERS = Set.of(
            HttpHeaders.HOST.toLowerCase(),
            HttpHeaders.CONTENT_LENGTH.toLowerCase(),
            HttpHeaders.CONNECTION.toLowerCase(),
            HttpHeaders.UPGRADE.toLowerCase(),
            HttpHeaders.EXPECT.toLowerCase(),
            HttpHeaders.TRANSFER_ENCODING.toLowerCase()
    );

    private static final Set<String> FILTERED_RESPONSE_HEADERS = Set.of(
            HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN.toLowerCase(),
            HttpHeaders.ACCESS_CONTROL_ALLOW_HEADERS.toLowerCase(),
            HttpHeaders.ACCESS_CONTROL_ALLOW_METHODS.toLowerCase(),
            HttpHeaders.ACCESS_CONTROL_ALLOW_CREDENTIALS.toLowerCase(),
            HttpHeaders.ACCESS_CONTROL_EXPOSE_HEADERS.toLowerCase(),
            HttpHeaders.ACCESS_CONTROL_MAX_AGE.toLowerCase(),
            "transfer-encoding",
            "content-length",
            "connection",
            "keep-alive",
            "proxy-authenticate",
            "proxy-authorization",
            "te",
            "trailer",
            "upgrade"
    );

    private final HttpClient httpClient;

    public HttpProxy() {
        this(HttpClient.newBuilder().followRedirects(HttpClient.Redirect.NEVER).build());
    }

    HttpProxy(HttpClient httpClient) {
        this.httpClient = httpClient;
    }

    public ResponseEntity<byte[]> forwardRequest(HttpServletRequest request,
                                                 byte[] requestBody,
                                                 String forwardUrl,
                                                 Map<String, Object> extraHeaders) {
        try {
            HttpRequest.Builder builder = HttpRequest.newBuilder(buildForwardUri(request, forwardUrl));

            copyRequestHeaders(request, builder);
            applyExtraHeaders(extraHeaders, builder);

            byte[] body = requestBody == null ? new byte[0] : requestBody;
            builder.method(request.getMethod(), body.length == 0
                    ? HttpRequest.BodyPublishers.noBody()
                    : HttpRequest.BodyPublishers.ofByteArray(body));

            HttpResponse<byte[]> response = httpClient.send(builder.build(), HttpResponse.BodyHandlers.ofByteArray());

            HttpHeaders responseHeaders = new HttpHeaders();
            response.headers().map().forEach((name, values) -> {
                if (isFilteredResponseHeader(name)) {
                    return;
                }
                responseHeaders.put(name, values);
            });

            return ResponseEntity.status(response.statusCode())
                    .headers(responseHeaders)
                    .body(response.body());
        } catch (IOException | InterruptedException | URISyntaxException e) {
            if (e instanceof InterruptedException) {
                Thread.currentThread().interrupt();
            }
            throw new IllegalStateException("Forward request failed", e);
        }
    }

    private URI buildForwardUri(HttpServletRequest request, String forwardUrl) throws URISyntaxException {
        String queryString = request.getQueryString();
        if (queryString == null || queryString.isBlank()) {
            return new URI(forwardUrl);
        }

        String separator = forwardUrl.contains("?") ? "&" : "?";
        return new URI(forwardUrl + separator + queryString);
    }

    private void copyRequestHeaders(HttpServletRequest request, HttpRequest.Builder builder) {
        Enumeration<String> headerNames = request.getHeaderNames();
        while (headerNames != null && headerNames.hasMoreElements()) {
            String headerName = headerNames.nextElement();
            if (isRestrictedRequestHeader(headerName)) {
                continue;
            }

            List<String> headerValues = java.util.Collections.list(request.getHeaders(headerName));
            for (String headerValue : headerValues) {
                builder.header(headerName, headerValue);
            }
        }
    }

    private void applyExtraHeaders(Map<String, Object> extraHeaders, HttpRequest.Builder builder) {
        if (extraHeaders == null || extraHeaders.isEmpty()) {
            return;
        }

        extraHeaders.forEach((name, value) -> {
            if (value == null || isRestrictedRequestHeader(name)) {
                return;
            }
            builder.setHeader(name, stringifyHeaderValue(value));
        });
    }

    private boolean isRestrictedRequestHeader(String headerName) {
        return headerName != null && RESTRICTED_REQUEST_HEADERS.contains(headerName.toLowerCase(Locale.ROOT));
    }

    private boolean isFilteredResponseHeader(String headerName) {
        return headerName != null && FILTERED_RESPONSE_HEADERS.contains(headerName.toLowerCase(Locale.ROOT));
    }

    private String stringifyHeaderValue(Object value) {
        if (value instanceof String) {
            return (String) value;
        }
        if (value instanceof byte[]) {
            return new String((byte[]) value, StandardCharsets.UTF_8);
        }
        return String.valueOf(value);
    }
}
