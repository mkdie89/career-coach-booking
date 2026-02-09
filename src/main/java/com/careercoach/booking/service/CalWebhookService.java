package com.careercoach.booking.service;

import com.careercoach.booking.config.CalConfig;
import com.careercoach.booking.domain.entity.Booking;
import com.careercoach.booking.domain.entity.Coach;
import com.careercoach.booking.domain.entity.User;
import com.careercoach.booking.domain.enumeration.BookingStatus;
import com.careercoach.booking.mapper.BookingMapper;
import com.careercoach.booking.webhook.dto.CalBookingPayload;
import com.careercoach.booking.webhook.dto.CalPerson;
import com.careercoach.booking.webhook.dto.CalResponseValue;
import com.careercoach.booking.webhook.dto.CalWebhookPayload;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.Objects;

/**
 * Cal.com Webhook 处理服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CalWebhookService {

    private static final String BOOKING_CREATED = "BOOKING_CREATED";
    private static final String BOOKING_CANCELLED = "BOOKING_CANCELLED";
    private static final String BOOKING_PAID = "BOOKING_PAID";
    private static final String MEETING_ENDED = "MEETING_ENDED";
    private static final String BOOKING_NO_SHOW_UPDATED = "BOOKING_NO_SHOW_UPDATED";
    private static final String AFTER_HOSTS_CAL_VIDEO_NO_SHOW = "AFTER_HOSTS_CAL_VIDEO_NO_SHOW";
    private static final String AFTER_GUESTS_CAL_VIDEO_NO_SHOW = "AFTER_GUESTS_CAL_VIDEO_NO_SHOW";

    private final UserService userService;
    private final CoachService coachService;
    private final BookingMapper bookingMapper;
    private final CalConfig calConfig;

    @Transactional
    public void handleWebhook(CalWebhookPayload payload) {
        String triggerEvent = payload.getTriggerEvent();
        CalBookingPayload calPayload = payload.getPayload();
        if (calPayload == null) {
            log.warn("Webhook payload is null, triggerEvent={}", triggerEvent);
            return;
        }

        switch (Objects.requireNonNullElse(triggerEvent, "")) {
            case BOOKING_CREATED, BOOKING_PAID -> handleBookingCreated(calPayload);
            case BOOKING_CANCELLED -> handleBookingCancelled(calPayload);
            case MEETING_ENDED -> handleMeetingEnded(calPayload);
            case BOOKING_NO_SHOW_UPDATED, AFTER_HOSTS_CAL_VIDEO_NO_SHOW, AFTER_GUESTS_CAL_VIDEO_NO_SHOW ->
                    handleNoShow(calPayload);
            default -> log.debug("Unhandled webhook trigger: {}", triggerEvent);
        }
    }

    private void handleBookingCreated(CalBookingPayload p) {
        String externalId = String.valueOf(p.getBookingId());
        Booking existing = bookingMapper.selectByExternalBookingId(externalId);
        if (existing != null) {
            log.info("Booking already exists, id={}, skipping", existing.getId());
            return;
        }

        // 仅处理 ACCEPTED 状态（支付成功且确认）
        if (!"ACCEPTED".equalsIgnoreCase(p.getStatus())) {
            log.debug("Ignore booking status: {}", p.getStatus());
            return;
        }

        // 获取 userId：优先从 metadata，其次从 responses
        String userId = extractUserId(p);
        if (userId == null || userId.isBlank()) {
            log.warn("Cannot determine userId for booking {}, use attendee email as fallback", externalId);
        }

        // 创建或更新用户（从 attendees 取主预约人）
        CalPerson attendee = getPrimaryAttendee(p);
        User user = userService.findOrCreateByUserIdAndAttendee(userId, attendee);

        // 创建或更新导师
        Coach coach = coachService.findOrCreateByOrganizer(p.getOrganizer());

        LocalDateTime startTime = parseDateTime(p.getStartTime());
        LocalDateTime endTime = parseDateTime(p.getEndTime());
        String cancelUrl = buildCancelUrl(p.getUid());

        Booking booking = Booking.builder()
                .externalBookingId(externalId)
                .externalBookingUid(p.getUid())
                .userId(user.getId())
                .coachId(coach != null ? coach.getId() : null)
                .status(BookingStatus.BOOKING_CREATED)
                .startTime(startTime)
                .endTime(endTime)
                .cancelUrl(cancelUrl)
                .build();
        bookingMapper.insert(booking);
        log.info("Booking created: id={}, externalId={}, userId={}", booking.getId(), externalId, user.getUserId());
    }

    private void handleBookingCancelled(CalBookingPayload p) {
        String externalId = String.valueOf(p.getBookingId());
        Booking booking = bookingMapper.selectByExternalBookingId(externalId);
        if (booking == null) {
            log.warn("Booking not found for cancellation: {}", externalId);
            return;
        }
        bookingMapper.updateStatus(booking.getId(), BookingStatus.BOOKING_CANCELLED);
        log.info("Booking cancelled: id={}", booking.getId());
    }

    private void handleMeetingEnded(CalBookingPayload p) {
        String externalId = p.getBookingId() != null ? String.valueOf(p.getBookingId()) : null;
        if (externalId == null && p.getUid() != null) {
            // MEETING_ENDED payload 可能使用 uid
            Booking byUid = findBookingByUid(p.getUid());
            if (byUid != null) {
                bookingMapper.updateStatus(byUid.getId(), BookingStatus.MEETING_ENDED);
            }
            return;
        }
        if (externalId == null) return;
        Booking booking = bookingMapper.selectByExternalBookingId(externalId);
        if (booking == null) return;
        bookingMapper.updateStatus(booking.getId(), BookingStatus.MEETING_ENDED);
    }

    private void handleNoShow(CalBookingPayload p) {
        String externalId = p.getBookingId() != null ? String.valueOf(p.getBookingId()) : null;
        String uid = p.getUid();
        if (uid != null) {
            Booking byUid = findBookingByUid(uid);
            if (byUid != null) {
                bookingMapper.updateStatus(byUid.getId(), BookingStatus.NO_SHOW);
                return;
            }
        }
        if (externalId != null) {
            Booking booking = bookingMapper.selectByExternalBookingId(externalId);
            if (booking != null) {
                bookingMapper.updateStatus(booking.getId(), BookingStatus.NO_SHOW);
            }
        }
    }

    private Booking findBookingByUid(String uid) {
        return bookingMapper.selectByExternalBookingUid(uid);
    }

    private String extractUserId(CalBookingPayload p) {
        Map<String, Object> metadata = p.getMetadata();
        if (metadata != null && metadata.containsKey("userId")) {
            Object v = metadata.get("userId");
            return v != null ? v.toString() : null;
        }
        Map<String, CalResponseValue> responses = p.getResponses();
        if (responses != null) {
            CalResponseValue userIdResp = responses.get("userId");
            if (userIdResp != null && userIdResp.getValue() != null) {
                return userIdResp.getValue().toString();
            }
        }
        return null;
    }

    private CalPerson getPrimaryAttendee(CalBookingPayload p) {
        if (p.getAttendees() != null && !p.getAttendees().isEmpty()) {
            return p.getAttendees().get(0);
        }
        if (p.getResponses() != null) {
            CalResponseValue nameResp = p.getResponses().get("name");
            CalResponseValue emailResp = p.getResponses().get("email");
            if (nameResp != null || emailResp != null) {
                CalPerson person = new CalPerson();
                person.setName(nameResp != null && nameResp.getValue() != null ? nameResp.getValue().toString() : "");
                person.setEmail(emailResp != null && emailResp.getValue() != null ? emailResp.getValue().toString() : "");
                return person;
            }
        }
        return null;
    }

    private LocalDateTime parseDateTime(String dateStr) {
        if (dateStr == null || dateStr.isBlank()) return null;
        try {
            return LocalDateTime.parse(dateStr.replace("Z", "").replace("+00:00", ""),
                    DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        } catch (Exception e) {
            try {
                Instant instant = Instant.parse(dateStr);
                return LocalDateTime.ofInstant(instant, ZoneId.of("UTC"));
            } catch (Exception ex) {
                log.warn("Parse datetime failed: {}", dateStr);
                return null;
            }
        }
    }

    /**
     * 拼接 Cal.com 取消链接
     * 格式: https://cal.com/booking/{uid}?cancel=true&allRemainingBookings=false
     */
    private String buildCancelUrl(String uid) {
        if (uid == null || uid.isBlank()) return null;
        String base = calConfig.getCancelBaseUrl().replaceAll("/$", "");
        return base + "/" + uid + "?cancel=true&allRemainingBookings=false";
    }
}
