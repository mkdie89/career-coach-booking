package com.careercoach.booking.service;

import com.careercoach.booking.api.dto.response.BookingItemResponse;
import com.careercoach.booking.api.dto.response.BookingListResponse;
import com.careercoach.booking.api.dto.response.BookingUrlResponse;
import com.careercoach.booking.api.dto.response.CancelUrlResponse;
import com.careercoach.booking.config.CalConfig;
import com.careercoach.booking.domain.entity.Booking;
import com.careercoach.booking.domain.enumeration.BookingStatus;
import com.careercoach.booking.exception.BusinessException;
import com.careercoach.booking.mapper.BookingMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 预约业务服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class BookingService {

    private final CalConfig calConfig;
    private final BookingMapper bookingMapper;

    /**
     * 获取预约链接
     * 通过 metadata 传递 userId，以便 Webhook 回调时关联业务用户
     */
    public BookingUrlResponse getBookingUrl(String userId) {
        String baseUrl = calConfig.getBookingBaseUrl();
        // Cal.com 支持 metadata 参数: ?metadata[userId]=xxx
        String bookingUrl = baseUrl.contains("?")
                ? baseUrl + "&metadata[userId]=" + userId
                : baseUrl + "?metadata[userId]=" + userId;
        return BookingUrlResponse.builder()
                .bookingUrl(bookingUrl)
                .build();
    }

    /**
     * 获取用户的预约列表
     */
    public BookingListResponse listBookings(String userId) {
        List<Booking> bookings = bookingMapper.selectByUserId(userId);
        List<BookingItemResponse> items = bookings.stream()
                .map(this::toBookingItemResponse)
                .collect(Collectors.toList());
        return BookingListResponse.builder()
                .bookings(items)
                .build();
    }

    /**
     * 获取取消预约链接
     * 仅对可取消状态的预约返回链接
     */
    public CancelUrlResponse getCancelUrl(String userId, String bookingId) {
        Booking booking = bookingMapper.selectByIdAndUserId(bookingId, userId);
        if (booking == null) {
            throw new BusinessException("BOOKING_NOT_FOUND", "预约不存在或不属于当前用户");
        }
        if (booking.getStatus() != BookingStatus.BOOKING_CREATED) {
            throw new BusinessException("BOOKING_NOT_CANCELLABLE", "当前预约状态不可取消");
        }
        // 始终根据 uid 拼接 Cal.com 取消链接（正确格式），不依赖 DB 中可能过期的 cancel_url
        String uid = booking.getExternalBookingUid();
        String cancelUrl;
        if (uid != null && !uid.isBlank()) {
            cancelUrl = buildCancelUrl(uid);
        } else {
            cancelUrl = booking.getCancelUrl();
            if (cancelUrl == null || cancelUrl.isBlank()) {
                throw new BusinessException("CANCEL_URL_UNAVAILABLE", "取消链接不可用，缺少 external_booking_uid");
            }
        }
        return CancelUrlResponse.builder()
                .cancelUrl(cancelUrl)
                .build();
    }

    /**
     * 拼接 Cal.com 取消链接
     * 格式: https://cal.com/booking/{uid}?cancel=true&allRemainingBookings=false
     */
    private String buildCancelUrl(String uid) {
        String base = calConfig.getCancelBaseUrl().replaceAll("/$", "");
        return base + "/" + uid + "?cancel=true&allRemainingBookings=false";
    }

    private BookingItemResponse toBookingItemResponse(Booking b) {
        return BookingItemResponse.builder()
                .bookingId(String.valueOf(b.getId()))
                .status(b.getStatus().name())
                .coachName(b.getCoachName() != null ? b.getCoachName() : "待分配")
                .startTime(b.getStartTime())
                .endTime(b.getEndTime())
                .build();
    }
}
