package com.careercoach.booking.service;

import com.careercoach.booking.domain.entity.Coach;
import com.careercoach.booking.mapper.CoachMapper;
import com.careercoach.booking.webhook.dto.CalPerson;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 导师服务
 */
@Service
@RequiredArgsConstructor
public class CoachService {

    private final CoachMapper coachMapper;

    /**
     * 根据 Cal.com organizer 查找或创建导师
     */
    public Coach findOrCreateByOrganizer(CalPerson organizer) {
        if (organizer == null) return null;
        String externalId = organizer.getId() != null ? String.valueOf(organizer.getId()) : organizer.getEmail();
        if (externalId == null || externalId.isBlank()) return null;

        Coach existing = coachMapper.selectByExternalId(externalId);
        if (existing != null) {
            boolean updated = false;
            if (organizer.getName() != null && !organizer.getName().equals(existing.getName())) {
                existing.setName(organizer.getName());
                updated = true;
            }
            if (organizer.getEmail() != null && !organizer.getEmail().equals(existing.getEmail())) {
                existing.setEmail(organizer.getEmail());
                updated = true;
            }
            if (updated) {
                coachMapper.updateById(existing);
            }
            return existing;
        }

        Coach coach = Coach.builder()
                .externalId(externalId)
                .name(organizer.getName() != null ? organizer.getName() : "")
                .email(organizer.getEmail() != null ? organizer.getEmail() : "")
                .build();
        coachMapper.insert(coach);
        return coach;
    }
}
