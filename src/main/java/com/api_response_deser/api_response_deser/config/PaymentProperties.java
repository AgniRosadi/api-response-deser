package com.api_response_deser.api_response_deser.config;// PaymentProperties.java

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "payment")
public record PaymentProperties(String url) {}
