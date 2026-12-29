package com.nsnn.andante.badge.controller;

import com.nsnn.andante.badge.dto.BadgeDetailResponseDTO;
import com.nsnn.andante.badge.service.BadgeService;
import com.nsnn.andante.badge.dto.BadgesResponseDTO;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Validated
@RestController
@RequestMapping("/api/badges")
@RequiredArgsConstructor
public class BadgeController {
    private final BadgeService badgeService;

    @GetMapping
    public ResponseEntity<BadgesResponseDTO> getBadges(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        BadgesResponseDTO badgesResponseDTO = badgeService.getBadges(userId);
        return ResponseEntity.ok(badgesResponseDTO);
    }

    @GetMapping("/{badgeId}")
    public ResponseEntity<BadgeDetailResponseDTO> getBadgeDetail(@PathVariable @Min(1) @Max(50) Integer badgeId) {
        return ResponseEntity.ok(
                badgeService.getBadgeDetail(badgeId)
        );
    }

    @GetMapping("/{challengeId}/available-badges")
    public ResponseEntity<List<BadgeDetailResponseDTO>> getAvailableBadges(@PathVariable @Min(1) @Max(50) Integer challengeId, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return ResponseEntity.ok(
                badgeService.getAvailableBadges(challengeId, userId)
        );
    }
}
