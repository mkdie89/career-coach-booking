package com.careercoach.booking.web;

import com.careercoach.booking.api.dto.request.BookingUrlRequest;
import com.careercoach.booking.api.dto.request.CancelBookingRequest;
import com.careercoach.booking.api.dto.response.BookingListResponse;
import com.careercoach.booking.api.dto.response.BookingUrlResponse;
import com.careercoach.booking.api.dto.response.CancelUrlResponse;
import com.careercoach.booking.exception.BusinessException;
import com.careercoach.booking.service.BookingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 预约相关 API
 */
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class BookingController {

    private final BookingService bookingService;

    /**
     * 功能 A: 获取预约链接
     * POST /api/booking-url?userId=xxx 或 RequestBody { "userId": "xxx" }
     */
    @PostMapping("/booking-url")
    public BookingUrlResponse getBookingUrl(@RequestParam(required = false) String userId,
                                            @RequestBody(required = false) @Valid BookingUrlRequest body) {
        String uid = userId != null && !userId.isBlank() ? userId :
                (body != null && body.getUserId() != null ? body.getUserId() : null);
        if (uid == null || uid.isBlank()) {
            throw new BusinessException("USER_ID_REQUIRED", "userId 不能为空");
        }
        return bookingService.getBookingUrl(uid);
    }

    /**
     * 功能 B: 我的预约列表
     * GET /api/bookings?userId=xxx
     */
    @GetMapping("/bookings")
    public BookingListResponse listBookings(@RequestParam String userId) {
        return bookingService.listBookings(userId);
    }

    /**
     * 功能 C: 获取取消预约链接
     * POST /api/bookings/cancel
     * 请求体: { "userId": "xxx", "bookingId": "xxx" }
     */
    @PostMapping("/bookings/cancel")
    public CancelUrlResponse getCancelUrl(@RequestBody @Valid CancelBookingRequest request) {
        return bookingService.getCancelUrl(request.getUserId(), request.getBookingId());
    }
}
