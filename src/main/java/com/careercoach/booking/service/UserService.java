package com.careercoach.booking.service;

import com.careercoach.booking.domain.entity.User;
import com.careercoach.booking.mapper.UserMapper;
import com.careercoach.booking.webhook.dto.CalPerson;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 用户服务
 */
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserMapper userMapper;

    /**
     * 根据业务 userId 和 Cal.com 预约人信息，查找或创建用户
     */
    public User findOrCreateByUserIdAndAttendee(String userId, CalPerson attendee) {
        String name = attendee != null && attendee.getName() != null ? attendee.getName() : "";
        String email = attendee != null && attendee.getEmail() != null ? attendee.getEmail() : "";

        if (userId != null && !userId.isBlank()) {
            User existing = userMapper.selectByUserId(userId);
            if (existing != null) {
                if ((name != null && !name.equals(existing.getName()))
                        || (email != null && !email.equals(existing.getEmail()))) {
                    existing.setName(name);
                    existing.setEmail(email);
                    userMapper.updateById(existing);
                }
                return existing;
            }
        }

        // 尝试用 email 匹配
        if (email != null && !email.isBlank()) {
            User byEmail = userMapper.selectByEmail(email);
            if (byEmail != null) {
                return byEmail;
            }
        }

        String finalUserId = (userId != null && !userId.isBlank()) ? userId : "user_" + System.currentTimeMillis();
        User user = User.builder()
                .userId(finalUserId)
                .name(name)
                .email(email)
                .build();
        userMapper.insert(user);
        return user;
    }
}
