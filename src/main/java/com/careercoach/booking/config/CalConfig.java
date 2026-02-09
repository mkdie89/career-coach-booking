package com.careercoach.booking.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * Cal.com 相关配置
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "cal")
public class CalConfig {
    /** 预约页面基础 URL，如 https://cal.com/your-org/career-coach */
    private String bookingBaseUrl = "https://cal.com/your-org/career-coach";
    /** 取消页面基础 URL，如 https://cal.com/cancellation，实际链接为 {base}/{uid} */
    private String cancelBaseUrl = "https://cal.com/cancellation";
}
