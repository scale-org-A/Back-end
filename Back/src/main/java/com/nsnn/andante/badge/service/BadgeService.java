package com.nsnn.andante.badge.service;

import com.nsnn.andante.badge.dto.BadgeDTO;
import com.nsnn.andante.badge.entity.Badge;
import com.nsnn.andante.badge.event.*;
import com.nsnn.andante.badge.exception.BadgeErrorCode;
import com.nsnn.andante.badge.repository.BadgeRepository;
import com.nsnn.andante.badge.type.BadgeType;
import com.nsnn.andante.badge.util.BadgeMapper;
import com.nsnn.andante.challenge.entity.Challenge;
import com.nsnn.andante.challenge.exception.ChallengeErrorCode;
import com.nsnn.andante.challenge.repository.ChallengeRepository;
import com.nsnn.andante.challenge.repository.RecordRepository;
import com.nsnn.andante.common.exception.CustomException;
import com.nsnn.andante.badge.dto.BadgeDetailResponseDTO;
import com.nsnn.andante.badge.dto.BadgesResponseDTO;
import com.nsnn.andante.user.entity.User;
import com.nsnn.andante.user.entity.UserBadge;
import com.nsnn.andante.user.repository.UserBadgeRepository;
import com.nsnn.andante.user.repository.UserRepository;
import com.nsnn.andante.user.service.LevelService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.ArrayList;
import java.util.stream.Collectors;

import static com.nsnn.andante.badge.type.BadgeType.*;

@Service
@RequiredArgsConstructor
public class BadgeService {
    private final BadgeRepository badgeRepository;
    private final ChallengeRepository challengeRepository;
    private final UserBadgeRepository userBadgeRepository;
    private final BadgeMapper badgeMapper;
    private final RecordRepository recordRepository;

    // 모든 뱃지 조회(내가 획득하지 않은 건 잠금 처리)
    public BadgesResponseDTO getBadges(Long userId) {
        List<BadgeType> userBadgeTypes = userBadgeRepository.findBadgeTypesByUserId(userId);

        List<BadgeDTO> badgeDTOs = badgeRepository.findAll().stream()
                .map(badge -> new BadgeDTO(
                        badge.getId(),
                        userBadgeTypes.contains(badge.getBadgeType())
                ))
                .toList();

        return BadgesResponseDTO.builder()
                .badges(badgeDTOs)
                .build();
    }

    // 특정 뱃지 상세 정보 조회
    public BadgeDetailResponseDTO getBadgeDetail(Integer badgeId) {
        Badge badge = badgeRepository.findById(badgeId)
                .orElseThrow(() -> new CustomException(BadgeErrorCode.BADGE_NOT_FOUND));

        return badgeMapper.toDto(badge);
    }

    public List<BadgeDetailResponseDTO> getAvailableBadges(Integer challengeId, Long userId) {
        Challenge challenge = challengeRepository.findById(challengeId)
                .orElseThrow(() -> new CustomException(ChallengeErrorCode.CHALLENGE_NOT_FOUND));

        List<BadgeType> availableBadgeTypes = new ArrayList<>();

        // 1. 첫 업로드 뱃지 체크
        if (!userBadgeRepository.existsByUserIdAndBadgeType(userId, BadgeType.FIRST_UPLOAD)) {
            availableBadgeTypes.add(BadgeType.FIRST_UPLOAD);
        }

        // 2. 유사도 관련 뱃지들 체크 (항상 획득 가능)
        if(!userBadgeRepository.existsByUserIdAndBadgeType(userId,BadgeType.SIMILARITY_70)){
            availableBadgeTypes.add(BadgeType.SIMILARITY_70);
        }
        if(!userBadgeRepository.existsByUserIdAndBadgeType(userId,BadgeType.SIMILARITY_80)){
            availableBadgeTypes.add(BadgeType.SIMILARITY_80);
        }
        if(!userBadgeRepository.existsByUserIdAndBadgeType(userId,BadgeType.SIMILARITY_90)){
            availableBadgeTypes.add(BadgeType.SIMILARITY_90);
        }

        // 3. 작곡가 관련 뱃지 체크
        String composerName = challenge.getSong().getComposer().getName().toUpperCase();
        BadgeType composerBadge;
        if (composerName.contains("BEETHOVEN")) {
            composerBadge = FIRST_BEETHOVEN;
        } else if (composerName.contains("CHOPIN")) {
            composerBadge = FIRST_CHOPIN;
        } else if (composerName.contains("BACH")) {
            composerBadge = FIRST_BACH;
        } else if (composerName.contains("SCHUBERT")) {
            composerBadge = FIRST_SCHUBERT;
        } else if (composerName.contains("MOZART")) {
            composerBadge = FIRST_MOZART;
        } else {
            composerBadge = null;
        }
        if (composerBadge != null && !userBadgeRepository.existsByUserIdAndBadgeType(userId, composerBadge)) {
            availableBadgeTypes.add(composerBadge);
        }

        // 4. 난이도 관련 뱃지 체크
        int level = challenge.getSong().getLevel();
        BadgeType difficultyBadge;
        if (level == 1) {
            difficultyBadge = BadgeType.FIRST_EASY;
        } else if (level == 2) {
            difficultyBadge = BadgeType.FIRST_MEDIUM;
        } else {
            difficultyBadge = BadgeType.FIRST_HARD;
        }

        if (!userBadgeRepository.existsByUserIdAndBadgeType(userId, difficultyBadge)) {
            availableBadgeTypes.add(difficultyBadge);
        }

        // 5. 챌린지 횟수 뱃지 체크
        if (!userBadgeRepository.existsByUserIdAndBadgeType(userId, BadgeType.CHALLENGE_ENTHUSIAST)) {
            availableBadgeTypes.add(BadgeType.CHALLENGE_ENTHUSIAST);
        }

        // 6. 모든 챌린지 참여 뱃지 체크
        if (!userBadgeRepository.existsByUserIdAndBadgeType(userId, BadgeType.ALL_CHALLENGES)) {
            long totalChallenges = challengeRepository.count();
            long userParticipatedChallenges = recordRepository.countDistinctChallengeTitleByUserId(userId);

            if (userParticipatedChallenges + 1 == totalChallenges) {
                availableBadgeTypes.add(BadgeType.ALL_CHALLENGES);
            }
        }

        return badgeRepository.findByBadgeTypeIn(availableBadgeTypes)
                .stream()
                .map(badgeMapper::toDto)
                .collect(Collectors.toList());
    }
}
