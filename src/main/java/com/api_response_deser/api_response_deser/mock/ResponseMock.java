package com.api_response_deser.api_response_deser.mock;

import com.api_response_deser.api_response_deser.dto.NgvaPaymentRs;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.json.JsonMapper;

public class ResponseMock {
    public static NgvaPaymentRs payMock() {
        JsonMapper mapper = new JsonMapper();
        NgvaPaymentRs result;
        try {
            result = mapper.readValue("{\n" +
                    "  \"resCode\": \"00\",\n" +
                    "  \"resMessage\": \"SUCCESS\",\n" +
                    "  \"data\": {\n" +
                    "    \"name\": \"Agni Rosadi\"\n" +
                    "  }\n" +
                    "}\n", NgvaPaymentRs.class);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
        return result;
    }

    public static NgvaPaymentRs payError() {
        JsonMapper mapper = new JsonMapper();
        NgvaPaymentRs result;
        try {
            result = mapper.readValue("{\n" +
                    "  \"resCode\": \"99\",\n" +
                    "  \"resMessage\": \"FAILED\",\n" +
                    "  \"data\": \"Payment not found\"\n" +
                    "}\n", NgvaPaymentRs.class);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
        return result;
    }

    // error: data = []  (yang kamu mau)
    public static NgvaPaymentRs payErrorEmptyList() {
        JsonMapper mapper = new JsonMapper();
        NgvaPaymentRs result;
        try {
            result = mapper.readValue("{\n" +
                    "    \"resCode\": \"99\",\n" +
                    "    \"resMessage\": \"FAILED\",\n" +
                    "    \"data\": []\n" +
                    "}", NgvaPaymentRs.class);

            return result;
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }


    // alias kalau kamu masih referensi lama
    public static NgvaPaymentRs payFailedMock() {
        return payError();
    }

    public static NgvaPaymentRs payMockSuccess() {
        return payMock();
    }

    public static NgvaPaymentRs payListFailed() {
        return payErrorEmptyList();
    }
}
