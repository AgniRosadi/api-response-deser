package com.api_response_deser.api_response_deser.controller;

import com.api_response_deser.api_response_deser.dto.NgvaPaymentRs;
import com.api_response_deser.api_response_deser.service.NgvaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class NgvaController {

    @Autowired
    NgvaService ngvaService;

    @PostMapping("/payment")
    public NgvaPaymentRs callPayment(
            @RequestBody(required = false) Object request,
            @RequestHeader(value = "X-Mock-Mode", required = false) String mockMode
    ) {
        return ngvaService.payment(request, mockMode); // kirim header ke service
    }

}
