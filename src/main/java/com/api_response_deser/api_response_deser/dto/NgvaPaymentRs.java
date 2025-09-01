package com.api_response_deser.api_response_deser.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL) // optional: sembunyikan field null
public class NgvaPaymentRs implements Serializable {
    @Serial
    private static final long serialVersionUID = -2711390759328317161L;

    private String resCode;
    private String resMessage;
    private Object data;

    @JsonIgnore // optional: jangan dianggap property oleh Jackson
    public <T> T getDataAsObject(ObjectMapper mapper, Class<T> type) {
        if (data instanceof java.util.Map<?, ?>) {
            return mapper.convertValue(data, type);
        }
        return null;
    }


    // ✅ helper baru: parse data sebagai List<T>
    @JsonIgnore
    public <T> List<T> getDataAsList(ObjectMapper mapper, Class<T> elementType) {
        if (data == null) return null;
        try {
            JavaType listType = mapper.getTypeFactory()
                    .constructCollectionType(List.class, elementType);
            return mapper.convertValue(data, listType);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    @JsonIgnore // optional: jangan dianggap property oleh Jackson
    public String getDataAsString() {
        if (data instanceof String s) {
            return s;
        }
        return null;
    }

}
