package com.careercoach.booking.webhook.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * Cal.com BOOKING_CREATED 事件 payload
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class CalBookingPayload {
    @JsonProperty("uid")
    private String uid;

    @JsonProperty("bookingId")
    private Long bookingId;

    @JsonProperty("startTime")
    private String startTime;

    @JsonProperty("endTime")
    private String endTime;

    @JsonProperty("status")
    private String status;

    @JsonProperty("organizer")
    private CalPerson organizer;

    @JsonProperty("attendees")
    private List<CalPerson> attendees;

    @JsonProperty("responses")
    private Map<String, CalResponseValue> responses;

    @JsonProperty("metadata")
    private Map<String, Object> metadata;
}
