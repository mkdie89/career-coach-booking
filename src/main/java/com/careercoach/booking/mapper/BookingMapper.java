package com.careercoach.booking.mapper;

import com.careercoach.booking.domain.entity.Booking;
import com.careercoach.booking.domain.enumeration.BookingStatus;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface BookingMapper {
    int insert(Booking booking);
    int updateStatus(@Param("id") Long id, @Param("status") BookingStatus status);
    Booking selectByExternalBookingId(@Param("externalBookingId") String externalBookingId);
    Booking selectByExternalBookingUid(@Param("uid") String uid);
    Booking selectById(@Param("id") Long id);
    List<Booking> selectByUserId(@Param("userId") String userId);
    Booking selectByIdAndUserId(@Param("bookingId") String bookingId, @Param("userId") String userId);
}
