package com.careercoach.booking;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.careercoach.booking.mapper")
public class CareerCoachBookingApplication {

    public static void main(String[] args) {
        SpringApplication.run(CareerCoachBookingApplication.class, args);
    }
}

