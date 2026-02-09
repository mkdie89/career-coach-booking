package com.careercoach.booking.domain.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 导师实体 - 职业导师 (在 Cal.com 平台 Onboarding，通过 Webhook 同步)
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Coach {
    private Long id;
    private String externalId;  // Cal.com 平台的 organizer id
    private String name;
    private String email;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
