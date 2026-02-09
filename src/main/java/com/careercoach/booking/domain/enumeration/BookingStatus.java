package com.careercoach.booking.domain.enumeration;

/**
 * 预约状态枚举
 * 状态流转: PENDING -> BOOKING_CREATED -> (BOOKING_CANCELLED | MEETING_ENDED | NO_SHOW)
 */
public enum BookingStatus {
    /** 初始状态 */
    PENDING,
    /** 支付成功且预约确认(Active)，等待开课 */
    BOOKING_CREATED,
    /** 预约已取消 */
    BOOKING_CANCELLED,
    /** 课程正常结束 */
    MEETING_ENDED,
    /** 用户或导师未出席 */
    NO_SHOW
}
