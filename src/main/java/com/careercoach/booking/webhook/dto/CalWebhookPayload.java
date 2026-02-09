package com.careercoach.booking.webhook.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * Cal.com Webhook 顶层结构
 * 文档: https://cal.com/docs/developing/guides/automation/webhooks
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class CalWebhookPayload {
    @JsonProperty("triggerEvent")
    private String triggerEvent;

    @JsonProperty("createdAt")
    private String createdAt;

    @JsonProperty("payload")
    private CalBookingPayload payload;
}
