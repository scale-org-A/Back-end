package com.nsnn.andante.user.event;

import com.nsnn.andante.badge.service.BadgeService;
import com.nsnn.andante.notification.service.NotificationService;
import com.nsnn.andante.user.dto.LevelProgressDTO;
import com.nsnn.andante.user.event.LevelUpEvent;
import com.nsnn.andante.user.service.LevelService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class LevelUpEventListener {
    private final BadgeService badgeService;
    private final NotificationService notificationService;
    private final LevelService levelService;

    @EventListener
    @Transactional
    public void handleLevelUpEvent(LevelUpEvent event) {
        int previousLevel = event.getPreviousLevel();
        int nextLevel = event.getNextLevel();
        Long userId = event.getUserId();

        // 여러 레벨을 한 번에 올랐을 경우 각각의 레벨업에 대해 알림 전송
        for (int level = previousLevel + 1; level <= nextLevel; level++) {
            log.info("🎉 Level Up! - User ID: {}, Level {} → {}",
                    userId, level - 1, level);

            // 각 레벨에 대한 진행 상황 조회
            var levelProgress = levelService.getLevelProgress(userId);

            // NotificationService를 통한 실시간 알림 전송
            notificationService.sendLevelUpNotification(userId, levelProgress);

            // 레벨별 뱃지 부여 로직 (주석 해제 시)
            // checkAndAwardLevelBadges(userId, level);
        }
    }

//    private void checkAndAwardLevelBadges(Long userId, int newLevel) {
//        // 레벨별 뱃지 부여 로직
//        switch (newLevel) {
//            case 10 -> badgeService.awardBadge(userId, BadgeType.LEVEL_10);
//            case 20 -> badgeService.awardBadge(userId, BadgeType.LEVEL_20);
//            case 30 -> badgeService.awardBadge(userId, BadgeType.LEVEL_30);
//            case 40 -> badgeService.awardBadge(userId, BadgeType.LEVEL_40);
//            case 50 -> badgeService.awardBadge(userId, BadgeType.LEVEL_50);
//        }
//    }
}