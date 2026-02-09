package com.careercoach.booking.api.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 取消预约链接响应
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CancelUrlResponse {
    private String cancelUrl;
}
