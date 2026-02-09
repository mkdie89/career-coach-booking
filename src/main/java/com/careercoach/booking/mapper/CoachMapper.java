package com.careercoach.booking.mapper;

import com.careercoach.booking.domain.entity.Coach;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface CoachMapper {
    int insert(Coach coach);
    int updateById(Coach coach);
    Coach selectByExternalId(@Param("externalId") String externalId);
    Coach selectById(@Param("id") Long id);
}
