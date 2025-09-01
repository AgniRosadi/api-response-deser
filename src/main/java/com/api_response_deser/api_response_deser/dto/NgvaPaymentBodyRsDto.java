package com.api_response_deser.api_response_deser.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NgvaPaymentBodyRsDto implements Serializable {
    @Serial
    private static final long serialVersionUID = -2006349359418704553L;

    private String name;
}
