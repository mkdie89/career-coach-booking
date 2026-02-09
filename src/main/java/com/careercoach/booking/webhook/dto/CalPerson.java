package com.careercoach.booking.webhook.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

/**
 * Cal.com 人员结构 (organizer / attendee)
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class CalPerson {
    @JsonProperty("id")
    private Long id;

    @JsonProperty("name")
    private String name;

    @JsonProperty("email")
    private String email;

    @JsonProperty("username")
    private String username;
}
