package com.careercoach.booking.api.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 取消预约请求 - 需指定 bookingId 和 userId 以验证归属
 */
@Data
public class CancelBookingRequest {
    @NotBlank(message = "userId 不能为空")
    private String userId;

    @NotBlank(message = "bookingId 不能为空")
    private String bookingId;  // 系统内部 id 或 external_booking_id
}
