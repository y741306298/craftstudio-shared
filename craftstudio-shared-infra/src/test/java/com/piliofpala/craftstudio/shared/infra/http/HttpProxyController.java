package com.piliofpala.craftstudio.shared.infra.http;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;
import java.util.Map;

@RestController
public class HttpProxyController {
    @Autowired
    private HttpProxy httpProxy;

    @RequestMapping("/http-proxy")
    public ResponseEntity<byte[]> proxy(HttpServletRequest request,
                                        @RequestBody(required = false) byte[] body) {
        return httpProxy.forwardRequest(
                request,
                body,
                request.getScheme() + "://" + request.getServerName() + ":" + request.getServerPort() + "/proxy-target",
                Map.of("X-Added-Header", "added-by-proxy", "X-Override-Header", "overridden-by-proxy")
        );
    }

    @RequestMapping("/proxy-target")
    public ResponseEntity<byte[]> proxyTarget(HttpServletRequest request,
                                              @RequestBody(required = false) byte[] body) {
        HttpHeaders headers = new HttpHeaders();
        headers.add("X-Received-Method", request.getMethod());
        headers.add("X-Received-Query", request.getQueryString() == null ? "" : request.getQueryString());
        headers.add("X-Received-Test-Header", request.getHeader("X-Test-Header"));
        headers.add("X-Received-Added-Header", request.getHeader("X-Added-Header"));
        headers.add("X-Received-Override-Header", request.getHeader("X-Override-Header"));

        byte[] responseBody = body == null ? new byte[0] : body;
        if (responseBody.length == 0) {
            responseBody = "EMPTY".getBytes(StandardCharsets.UTF_8);
        }

        return ResponseEntity.accepted().headers(headers).body(responseBody);
    }
}
