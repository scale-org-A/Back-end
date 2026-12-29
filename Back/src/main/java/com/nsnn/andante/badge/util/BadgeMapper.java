package com.nsnn.andante.badge.util;

import com.nsnn.andante.badge.dto.BadgeDetailResponseDTO;
import com.nsnn.andante.badge.entity.Badge;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class BadgeMapper {

    public List<BadgeDetailResponseDTO> toDtoList(List<Badge> badges) {
        List<BadgeDetailResponseDTO> dtos = new ArrayList<>();
        for (Badge badge : badges) {
            dtos.add(toDto(badge));
        }

        return dtos;
    }

    public BadgeDetailResponseDTO toDto(Badge badge) {
        BadgeDetailResponseDTO dto = new BadgeDetailResponseDTO();
        dto.setBadgeId(badge.getId());
        dto.setTitle(badge.getTitle());
        dto.setDescription(badge.getDescription());
        dto.setExp(badge.getExp());
        dto.setCreatedAt(badge.getCreatedAt());

        return dto;
    }
}
