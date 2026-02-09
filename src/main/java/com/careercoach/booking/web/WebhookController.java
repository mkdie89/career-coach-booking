package com.careercoach.booking.web;

import com.careercoach.booking.service.CalWebhookService;
import com.careercoach.booking.webhook.dto.CalWebhookPayload;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Cal.com Webhook 接收
 */
@Slf4j
@RestController
@RequestMapping("/api/webhook")
@RequiredArgsConstructor
public class WebhookController {

    private final CalWebhookService calWebhookService;

    /**
     * 功能 D: 接收 Cal.com 预约回调
     * POST /api/webhook/cal
     */
    @PostMapping("/cal")
    public ResponseEntity<Void> handleCalWebhook(@RequestBody CalWebhookPayload payload) {
        log.info("Received Cal.com webhook: triggerEvent={}", payload != null ? payload.getTriggerEvent() : "null");
        if (payload != null && payload.getTriggerEvent() != null) {
            calWebhookService.handleWebhook(payload);
        }
        return ResponseEntity.ok().build();
    }
}
