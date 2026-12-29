package com.nsnn.andante.badge.event;

import com.nsnn.andante.badge.dto.BadgeDetailResponseDTO;
import com.nsnn.andante.badge.entity.Badge;
import com.nsnn.andante.badge.exception.BadgeErrorCode;
import com.nsnn.andante.badge.repository.BadgeRepository;
import com.nsnn.andante.badge.type.BadgeType;
import com.nsnn.andante.badge.util.BadgeMapper;
import com.nsnn.andante.challenge.repository.RecordRepository;
import com.nsnn.andante.common.exception.CustomException;
import com.nsnn.andante.notification.dto.NotificationDTO;
import com.nsnn.andante.notification.service.NotificationService;
import com.nsnn.andante.user.entity.User;
import com.nsnn.andante.user.entity.UserBadge;
import com.nsnn.andante.user.repository.UserBadgeRepository;
import com.nsnn.andante.user.repository.UserRepository;
import com.nsnn.andante.user.service.LevelService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static com.nsnn.andante.badge.type.BadgeType.*;

@Component
@RequiredArgsConstructor
@Slf4j
public class BadgeEventListener {
    private final BadgeRepository badgeRepository;
    private final UserRepository userRepository;
    private final RecordRepository recordRepository;
    private final LevelService levelService;
    private final UserBadgeRepository userBadgeRepository;
    private final BadgeMapper badgeMapper;
    private final NotificationService notificationService;

    // 챌린지 업로드 이벤트 처리
    @EventListener
    @Transactional
    public void handleChallengeUpload(ChallengeUploadEvent event) {
        List<Badge> acquiredBadges = new ArrayList<>();
        
        // 모든 뱃지 체크를 한번에 처리
        acquiredBadges.addAll(checkFirstUpload(event));
        acquiredBadges.addAll(checkSimilarityBadges(event));
        acquiredBadges.addAll(checkComposerBadge(event));
        acquiredBadges.addAll(checkDifficultyBadge(event));
        acquiredBadges.addAll(checkChallengeCountBadges(event));
        
        if (!acquiredBadges.isEmpty()) {
            List<BadgeDetailResponseDTO> badgeDtos = acquiredBadges.stream()
                .map(badgeMapper::toDto)
                .toList();
                
            // 뱃지 정보를 이벤트에 추가
            badgeDtos.forEach(event::addAcquiredBadge);
            
            // 한 번에 모든 뱃지를 포함한 알림 전송
            NotificationDTO notification = NotificationDTO.ofCombined(null, badgeDtos);
            notificationService.queueNotification(event.getUserId(), notification);
        }
    }

    // 일일 챌린지 랭크 이벤트 처리
    @EventListener
    @Transactional
    public void handleChallengeRank(ChallengeRankEvent event) {
        BadgeType badgeType = switch (event.getRank()) {
            case 1 -> BadgeType.DAILY_FIRST;
            case 2 -> BadgeType.DAILY_SECOND;
            case 3 -> BadgeType.DAILY_THIRD;
            default -> null;
        };

        if (badgeType != null) {
            Badge badge = badgeRepository.findByBadgeType(badgeType)
                    .orElseThrow(() -> new CustomException(BadgeErrorCode.BADGE_NOT_FOUND));
            awardBadge(event.getUserId(), badgeType);
            var badgeDto = badgeMapper.toDto(badge);
            event.addAcquiredBadge(badgeDto);
            notificationService.sendBadgeNotification(event.getUserId(), badgeDto);
        }
    }

    // 유저 가입 이벤트 처리
    @EventListener
    public void handleUserJoin(UserEvent event) {
        BadgeType type = FIRST_JOIN;

        if (!hasBadge(event.getUserId(), type) && UserEvent.JOIN.equals(event.getEventType())) {
            Badge badge = badgeRepository.findByBadgeType(type)
                    .orElseThrow(() -> new CustomException(BadgeErrorCode.BADGE_NOT_FOUND));
            awardBadge(event.getUserId(), type);
            var badgeDto = badgeMapper.toDto(badge);
            event.addAcquiredBadge(badgeDto);
        }
    }

    // 팔로우 이벤트 처리
    @EventListener
    public void handleFollow(FollowEvent event) {
        BadgeType type;

        if (FollowEvent.FOLLOWING.equals(event.getEventType())) {
            // 첫 팔로잉 뱃지
            type = FIRST_FOLLOWING;
            if (!hasBadge(event.getUserId(), type) && event.getFollowCount() == 1) {
                Badge badge = badgeRepository.findByBadgeType(type)
                        .orElseThrow(() -> new CustomException(BadgeErrorCode.BADGE_NOT_FOUND));
                awardBadge(event.getUserId(), type);
                var badgeDto = badgeMapper.toDto(badge);
                event.addAcquiredBadge(badgeDto);
                notificationService.sendBadgeNotification(event.getUserId(), badgeDto);
            }
        } else if (FollowEvent.FOLLOWER.equals(event.getEventType())) {
            // 첫 팔로워 뱃지
            type = FIRST_FOLLOWER;
            if (!hasBadge(event.getUserId(), type) && event.getFollowCount() == 1) {
                Badge badge = badgeRepository.findByBadgeType(type)
                        .orElseThrow(() -> new CustomException(BadgeErrorCode.BADGE_NOT_FOUND));
                awardBadge(event.getUserId(), type);
                var badgeDto = badgeMapper.toDto(badge);
                event.addAcquiredBadge(badgeDto);
                notificationService.sendBadgeNotification(event.getUserId(), badgeDto);
            }
            // 인기 연주자 뱃지 (100명 팔로워)
            type = POPULAR;
            if (!hasBadge(event.getUserId(), POPULAR) && event.getFollowCount() >= 100) {
                Badge badge = badgeRepository.findByBadgeType(type)
                        .orElseThrow(() -> new CustomException(BadgeErrorCode.BADGE_NOT_FOUND));
                awardBadge(event.getUserId(), type);
                var badgeDto = badgeMapper.toDto(badge);
                event.addAcquiredBadge(badgeDto);
                notificationService.sendBadgeNotification(event.getUserId(), badgeDto);
            }
        }
    }

    // 좋아요 이벤트 처리
    @EventListener
    public void handleLike(LikeEvent event) {
        BadgeType type;

        if (LikeEvent.GIVE.equals(event.getEventType())) {
            // 기부천사 뱃지 (100개 좋아요 누르기)
            type = LIKE_ANGEL;
            if (!hasBadge(event.getUserId(), LIKE_ANGEL) && event.getLikeCount() >= 100) {
                Badge badge = badgeRepository.findByBadgeType(type)
                        .orElseThrow(() -> new CustomException(BadgeErrorCode.BADGE_NOT_FOUND));
                awardBadge(event.getUserId(), type);
                var badgeDto = badgeMapper.toDto(badge);
                event.addAcquiredBadge(badgeDto);
                notificationService.sendBadgeNotification(event.getUserId(), badgeDto);
            }
        } else if (LikeEvent.RECEIVE.equals(event.getEventType())) {
            // 사랑둥이 뱃지 (100개 좋아요 받기)
            type = LIKED_POSTS;
            if (!hasBadge(event.getUserId(), LIKED_POSTS) && event.getLikeCount() >= 100) {
                Badge badge = badgeRepository.findByBadgeType(type)
                        .orElseThrow(() -> new CustomException(BadgeErrorCode.BADGE_NOT_FOUND));
                awardBadge(event.getUserId(), type);
                var badgeDto = badgeMapper.toDto(badge);
                event.addAcquiredBadge(badgeDto);
                notificationService.sendBadgeNotification(event.getUserId(), badgeDto);
            }
        }
    }

    // 연속 접속 뱃지 처리
    @EventListener
    public void handleLoginStreak(LoginStreakEvent event) {
        BadgeType type = WEEKLY_STREAK;

        if (!hasBadge(event.getUserId(), type) && event.getStreakDays() >= 7) {
            Badge badge = badgeRepository.findByBadgeType(type)
                    .orElseThrow(() -> new CustomException(BadgeErrorCode.BADGE_NOT_FOUND));
            awardBadge(event.getUserId(), type);
            var badgeDto = badgeMapper.toDto(badge);
            event.addAcquiredBadge(badgeDto);
            notificationService.sendBadgeNotification(event.getUserId(), badgeDto);
        }
    }

    private List<Badge> checkFirstUpload(ChallengeUploadEvent event) {
        List<Badge> acquiredBadges = new ArrayList<>();
        BadgeType type = FIRST_UPLOAD;

        if (!hasBadge(event.getUserId(), type)) {
            Badge badge = badgeRepository.findByBadgeType(type)
                    .orElseThrow(() -> new CustomException(BadgeErrorCode.BADGE_NOT_FOUND));
            awardBadge(event.getUserId(), type);
            acquiredBadges.add(badge);
        }
        return acquiredBadges;
    }

    private List<Badge> checkSimilarityBadges(ChallengeUploadEvent event) {
        List<Badge> acquiredBadges = new ArrayList<>();
        BadgeType type;
        Float similarity = event.getSimilarity();

        if (similarity >= 90 && !hasBadge(event.getUserId(), SIMILARITY_90)) {
            type = SIMILARITY_90;
            Badge badge = badgeRepository.findByBadgeType(type)
                    .orElseThrow(() -> new CustomException(BadgeErrorCode.BADGE_NOT_FOUND));
            awardBadge(event.getUserId(), type);
            acquiredBadges.add(badge);
        } else if (similarity >= 80 && !hasBadge(event.getUserId(), SIMILARITY_80)) {
            type = SIMILARITY_80;
            Badge badge = badgeRepository.findByBadgeType(type)
                    .orElseThrow(() -> new CustomException(BadgeErrorCode.BADGE_NOT_FOUND));
            awardBadge(event.getUserId(), type);
            acquiredBadges.add(badge);
        } else if (similarity >= 70 && !hasBadge(event.getUserId(), SIMILARITY_70)) {
            type = SIMILARITY_70;
            Badge badge = badgeRepository.findByBadgeType(type)
                    .orElseThrow(() -> new CustomException(BadgeErrorCode.BADGE_NOT_FOUND));
            awardBadge(event.getUserId(), type);
            acquiredBadges.add(badge);
        }
        return acquiredBadges;
    }

    private List<Badge> checkComposerBadge(ChallengeUploadEvent event) {
        List<Badge> acquiredBadges = new ArrayList<>();
        BadgeType badgeType = switch (event.getComposerId()) {
            case 1 -> FIRST_SCHUBERT;
            case 2 -> FIRST_MOZART;
            case 3 -> FIRST_CHOPIN;
            case 4 -> FIRST_BACH;
            case 5 -> FIRST_BEETHOVEN;
            default -> null;
        };

        if (badgeType == null) {
            return acquiredBadges;
        }

        if (!hasBadge(event.getUserId(), badgeType)) {
            Badge badge = badgeRepository.findByBadgeType(badgeType)
                    .orElseThrow(() -> new CustomException(BadgeErrorCode.BADGE_NOT_FOUND));
            awardBadge(event.getUserId(), badgeType);
            acquiredBadges.add(badge);
        }
        return acquiredBadges;
    }

    private List<Badge> checkDifficultyBadge(ChallengeUploadEvent event) {
        List<Badge> acquiredBadges = new ArrayList<>();
        BadgeType badgeType = switch (event.getLevel()) {
            case 1 -> FIRST_EASY;
            case 2 -> FIRST_MEDIUM;
            case 3 -> FIRST_HARD;
            default -> null;
        };

        if (badgeType != null && !hasBadge(event.getUserId(), badgeType)) {
            Badge badge = badgeRepository.findByBadgeType(badgeType)
                    .orElseThrow(() -> new CustomException(BadgeErrorCode.BADGE_NOT_FOUND));
            awardBadge(event.getUserId(), badgeType);
            acquiredBadges.add(badge);
        }
        return acquiredBadges;
    }

    private List<Badge> checkChallengeCountBadges(ChallengeUploadEvent event) {
        List<Badge> acquiredBadges = new ArrayList<>();
        int count = recordRepository.findByChallengeIdAndUserId(event.getChallengeId(), event.getUserId()).size();
        BadgeType badgeType = CHALLENGE_ENTHUSIAST;

        if (count >= 5 && !hasBadge(event.getUserId(), badgeType)) {
            Badge badge = badgeRepository.findByBadgeType(badgeType)
                    .orElseThrow(() -> new CustomException(BadgeErrorCode.BADGE_NOT_FOUND));
            awardBadge(event.getUserId(), badgeType);
            acquiredBadges.add(badge);
        }
        return acquiredBadges;
    }

    @Transactional
    public void awardBadge(Long userId, BadgeType badgeType) {
        if (hasBadge(userId, badgeType)) {
            return;
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        UserBadge userBadge = UserBadge.builder()
                .user(user)
                .badgeType(badgeType)
                .build();

        userBadgeRepository.save(userBadge);
        if (badgeType.getExp() > 0) {
            levelService.addExperience(userId, badgeType.getExp(), "뱃지 획득: " + badgeType.getTitle());
        }
    }

    private boolean hasBadge(Long userId, BadgeType badgeType) {
        return userBadgeRepository.existsByUserIdAndBadgeType(userId, badgeType);
    }

}
