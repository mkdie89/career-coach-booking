package com.careercoach.booking.domain.entity;

import com.careercoach.booking.domain.enumeration.BookingStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 预约实体
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Booking {
    private Long id;
    private String externalBookingId;   // Cal.com bookingId
    private String externalBookingUid;  // Cal.com uid，用于取消链接
    private Long userId;                // 关联 users.id
    private Long coachId;               // 关联 coaches.id
    private BookingStatus status;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String bookingUrl;
    private String cancelUrl;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // 关联查询时的冗余字段
    private String coachName;
    private String userUserId;          // 业务系统 userId
}
