package com.api_response_deser.api_response_deser.config;

import com.api_response_deser.api_response_deser.dto.NgvaPaymentRs;
import com.api_response_deser.api_response_deser.mock.ResponseMock;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.http.*;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.List;

@Configuration
@Profile("mock") // aktifkan dgn --spring.profiles.active=mock
public class RestTemplateMockConfig {

    @Bean
    @Primary // pastikan bean ini yg dipakai di NgvaService
    public RestTemplate restTemplateMock(
            @Value("${payment.url}") String paymentUrl,
            @Value("${mock.mode:success}") String mockMode, // success | app-error | http4xx | http5xx | text | empty | malformed | timeout | connection
            ObjectMapper objectMapper
    ) {
        final URI target = URI.create(paymentUrl);

        RestTemplate rt = new RestTemplate();
        rt.setInterceptors(List.of((request, body, execution) -> {
            URI uri = request.getURI();
            boolean isTarget = request.getMethod() == HttpMethod.POST && equalsRoute(uri, target);
            if (!isTarget) return execution.execute(request, body);

            // override per-call via header (opsional)
            String headerOverride = request.getHeaders().getFirst("X-Mock-Mode");
            String mode = (headerOverride != null && !headerOverride.isBlank() ? headerOverride : mockMode).toLowerCase();

            try {
                return switch (mode) {
                    case "success" -> okJson(objectMapper.writeValueAsBytes(ResponseMock.payMock())); // data = object
                    case "app-error", "error" -> okJson(objectMapper.writeValueAsBytes(ResponseMock.payFailedMock())); // 200 + resCode=99 (data = string)
                    case "error-list" -> okJson(objectMapper.writeValueAsBytes(ResponseMock.payErrorEmptyList()));
                    case "text" -> ok(MediaType.TEXT_PLAIN, "Payment not found".getBytes(StandardCharsets.UTF_8)); // text/plain
                    case "empty" -> ok(MediaType.APPLICATION_JSON, new byte[0]); // body kosong
                    case "malformed" -> ok(MediaType.APPLICATION_JSON,
                            // JSON rusak untuk trigger deserialization error
                            "{ \"resCode\":\"00\",\"resMessage\":\"SUCCESS\",\"data\":{\"name\":\"Agni\" ".getBytes(StandardCharsets.UTF_8));
                    case "http4xx" -> throw new HttpClientErrorException(
                            HttpStatus.BAD_REQUEST, "Bad Request",
                            "bad request".getBytes(StandardCharsets.UTF_8), StandardCharsets.UTF_8);
                    case "http5xx" -> throw new HttpServerErrorException(
                            HttpStatus.INTERNAL_SERVER_ERROR, "Server Error",
                            "server error".getBytes(StandardCharsets.UTF_8), StandardCharsets.UTF_8);
                    case "timeout" -> throw new ResourceAccessException("Read timed out",
                            new java.net.SocketTimeoutException("Read timed out"));
                    case "connection" -> throw new ResourceAccessException("Connection refused",
                            new java.net.ConnectException("Connection refused"));
                    default -> okJson(objectMapper.writeValueAsBytes(ResponseMock.payMock()));
                };
            } catch (RuntimeException e) {
                throw e; // biar ketangkep di NgvaService catch(Exception) -> resCode=97
            } catch (Exception e) {
                throw new RuntimeException("Failed to build mock response", e);
            }
        }));
        return rt;
    }

    /* Helpers */
    private static ClientHttpResponse okJson(byte[] bytes) {
        return ok(MediaType.APPLICATION_JSON, bytes);
    }

    private static ClientHttpResponse ok(MediaType ct, byte[] bytes) {
        return new ClientHttpResponse() {
            @Override public HttpStatus getStatusCode() { return HttpStatus.OK; }
            @Override public String getStatusText() { return "OK"; }
            @Override public void close() { /* no-op */ }
            @Override public InputStream getBody() { return new ByteArrayInputStream(bytes); }
            @Override public HttpHeaders getHeaders() {
                HttpHeaders headers = new HttpHeaders();
                headers.setContentType(ct);
                headers.setContentLength(bytes.length);
                headers.set(HttpHeaders.CONTENT_ENCODING, StandardCharsets.UTF_8.name());
                return headers;
            }
        };
    }

    /** Match scheme/host/port/path supaya gak gagal cuma gara-gara query param */
    private static boolean equalsRoute(URI a, URI b) {
        if (a == null || b == null) return false;
        int aPort = a.getPort() == -1 ? defaultPort(a.getScheme()) : a.getPort();
        int bPort = b.getPort() == -1 ? defaultPort(b.getScheme()) : b.getPort();
        return safeEq(a.getScheme(), b.getScheme())
                && safeEq(a.getHost(), b.getHost())
                && aPort == bPort
                && safeEq(a.getPath(), b.getPath());
    }
    private static int defaultPort(String scheme) { return "https".equalsIgnoreCase(scheme) ? 443 : 80; }
    private static boolean safeEq(String x, String y) { return (x == null && y == null) || (x != null && x.equals(y)); }
}
