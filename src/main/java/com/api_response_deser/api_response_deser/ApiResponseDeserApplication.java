package com.api_response_deser.api_response_deser;

import com.api_response_deser.api_response_deser.config.PaymentProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
// ApiResponseDeserApplication.java
@EnableConfigurationProperties(PaymentProperties.class)
public class ApiResponseDeserApplication {

	public static void main(String[] args) {
		SpringApplication.run(ApiResponseDeserApplication.class, args);
	}

}
