package com.careercoach.booking.mapper;

import com.careercoach.booking.domain.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface UserMapper {
    int insert(User user);
    int updateById(User user);
    User selectByUserId(@Param("userId") String userId);
    User selectByEmail(@Param("email") String email);
    User selectById(@Param("id") Long id);
}
