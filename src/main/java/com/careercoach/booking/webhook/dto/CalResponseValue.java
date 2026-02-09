package com.careercoach.booking.webhook.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

/**
 * Cal.com 表单 responses 中的值
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class CalResponseValue {
    @JsonProperty("label")
    private String label;

    @JsonProperty("value")
    private Object value;
}
