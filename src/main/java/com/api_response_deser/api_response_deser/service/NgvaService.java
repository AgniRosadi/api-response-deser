package com.api_response_deser.api_response_deser.service;

import com.api_response_deser.api_response_deser.config.PaymentProperties;
import com.api_response_deser.api_response_deser.dto.NgvaPaymentBodyRsDto;
import com.api_response_deser.api_response_deser.dto.NgvaPaymentRs;
import com.api_response_deser.api_response_deser.mock.ResponseMock;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestTemplate;

@Service
public class NgvaService {

    private static final Logger log = LoggerFactory.getLogger(NgvaService.class);

    private final RestTemplate restTemplate;
    private final ObjectMapper mapper;
    private final PaymentProperties props;

    public NgvaService(RestTemplate restTemplate, ObjectMapper mapper, PaymentProperties props) {
        this.restTemplate = restTemplate;
        this.mapper = mapper;
        this.props = props;
    }

    /** Versi lama: tetap ada, delegate ke versi dengan mockMode=null */
    public NgvaPaymentRs payment(Object request) {
        return payment(request, null);
    }

    /** Versi dengan override mockMode per-call (dikirim ke interceptor via header X-Mock-Mode) */
    public NgvaPaymentRs payment(Object request, String mockMode) {
        try {
            HttpHeaders headers = defaultHeaders();
            if (mockMode != null && !mockMode.isBlank()) {
                headers.add("X-Mock-Mode", mockMode); // <-- interceptor baca header ini
            }

            ResponseEntity<NgvaPaymentRs> respEntity = restTemplate.exchange(
                    props.url(),
                    HttpMethod.POST,
                    new HttpEntity<>(request, headers),
                    NgvaPaymentRs.class
            );

            NgvaPaymentRs resp = respEntity.getBody();
            if (resp == null) {
                return ResponseMock.payFailedMock();
            }

            // Gunakan resCode sebagai indikator sukses/gagal
            boolean ok = "00".equals(resp.getResCode());
            if (ok) {
                NgvaPaymentBodyRsDto obj = resp.getDataAsObject(mapper, NgvaPaymentBodyRsDto.class);
                if (obj != null) {
                    log.info("Payment OK. name={}", obj.getName());
                } else {
                    log.warn("Payment resCode=00 tapi data bukan object; data={}", safeRaw(resp));
                }
            } else {
                log.warn("Payment FAILED. resCode={}, resMessage={}, raw={}",
                        resp.getResCode(), resp.getResMessage(), safeRaw(resp));
            }
            return resp;

        } catch (HttpClientErrorException | HttpServerErrorException ex) {
            // HTTP 4xx/5xx
            log.error("HTTP error calling payment: status={}, body={}",
                    ex.getStatusCode(), ex.getResponseBodyAsString());
            return new NgvaPaymentRs("98", "HTTP_ERROR", ex.getResponseBodyAsString());
        } catch (Exception ex) {
            // error lain (timeout, serialization, dsb)
            log.error("Unexpected error calling payment", ex);
            return new NgvaPaymentRs("97", "UNEXPECTED_ERROR", ex.getMessage());
        }
    }

    private static HttpHeaders defaultHeaders() {
        HttpHeaders h = new HttpHeaders();
        h.setContentType(MediaType.APPLICATION_JSON);
        h.setAccept(java.util.List.of(MediaType.APPLICATION_JSON, MediaType.TEXT_PLAIN));
        return h;
    }

    private static String safeRaw(NgvaPaymentRs resp) {
        String s = resp.getDataAsString();
        return (s != null ? s : String.valueOf(resp.getData())); // bisa Map -> toString()
    }


}
