package com.careercoach.booking.api.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 获取预约链接请求
 */
@Data
public class BookingUrlRequest {
    @NotBlank(message = "userId 不能为空")
    private String userId;
}
