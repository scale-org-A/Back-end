package com.nsnn.andante.notification.service;

import com.nsnn.andante.badge.dto.BadgeDetailResponseDTO;
import com.nsnn.andante.challenge.exception.ChallengeErrorCode;
import com.nsnn.andante.common.exception.CustomException;
import com.nsnn.andante.notification.dto.NotificationDTO;
import com.nsnn.andante.user.dto.LevelProgressDTO;
import com.nsnn.andante.user.exception.UserErrorCode;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicLong;

@Slf4j
@Service
public class NotificationService {
    private final Map<Long, SseEmitter> emitters = new ConcurrentHashMap<>();
    private final Map<Long, Queue<NotificationDTO>> notificationQueues = new ConcurrentHashMap<>();

    private final Map<String, NotificationDTO> eventStore = new ConcurrentHashMap<>();
    private final AtomicLong eventId = new AtomicLong();

    public SseEmitter subscribe(Long userId, Long tokenUserId, String lastEventId) {
        // 토큰 검증
        if (!userId.equals(tokenUserId)) {
            throw new CustomException(UserErrorCode.USER_UNAUTHORIZED);
        }

        // 새로운 SSE Emitter 생성
        SseEmitter emitter = new SseEmitter(60000000L); // 1000분 타임아웃
        emitters.put(userId, emitter);

        // Last-Event-ID 처리
        if (lastEventId != null && !lastEventId.isEmpty()) {
            resendLostEvents(emitter, lastEventId);
        }

        // 연결 성공 이벤트 전송
        sendConnectEvent(emitter);

        // 에러 핸들러 등록
        emitter.onCompletion(() -> {
            log.info("SSE 연결 완료: userId={}", userId);
            emitters.remove(userId);
        });
        emitter.onTimeout(() -> {
            log.info("SSE 연결 타임아웃: userId={}", userId);
            emitter.complete();
            emitters.remove(userId);
        });
        emitter.onError((e) -> {
            log.error("SSE 연결 에러: userId={}, error={}", userId, e.getMessage());
            emitter.complete();
            emitters.remove(userId);
        });

        return emitter;
    }

    private void resendLostEvents(SseEmitter emitter, String lastEventId) {
        try {
            long lastId = Long.parseLong(lastEventId);
            eventStore.entrySet().stream()
                    .filter(entry -> Long.parseLong(entry.getKey()) > lastId)
                    .forEach(entry -> {
                        try {
                            SseEmitter.SseEventBuilder eventBuilder = SseEmitter.event()
                                    .id(entry.getKey())
                                    .name(entry.getValue().getType())
                                    .data(entry.getValue(), MediaType.APPLICATION_JSON);
                            emitter.send(eventBuilder);
                            log.info("재전송된 이벤트: id={}, type={}", entry.getKey(), entry.getValue().getType());
                        } catch (IOException e) {
                            log.error("이벤트 재전송 실패: {}", e.getMessage());
                        }
                    });
        } catch (NumberFormatException e) {
            log.error("잘못된 Last-Event-ID 형식: {}", lastEventId);
        }
    }

    private void sendConnectEvent(SseEmitter emitter) {
        try {
            emitter.send(SseEmitter.event()
                    .id(String.valueOf(eventId.incrementAndGet()))
                    .name("connect")
                    .data("Connected successfully"));
        } catch (IOException e) {
            log.error("연결 이벤트 전송 실패", e);
            throw new CustomException(ChallengeErrorCode.SSE_CONNECTION_ERROR);
        }
    }

    public void sendLevelUpNotification(Long userId, LevelProgressDTO levelProgress) {
        NotificationDTO notification = NotificationDTO.ofLevelUp(levelProgress);
        queueNotification(userId, notification);
    }

    public void sendBadgeNotification(Long userId, BadgeDetailResponseDTO badge) {
        NotificationDTO notification = NotificationDTO.ofBadge(badge);
        queueNotification(userId, notification);
    }

    public void queueNotification(Long userId, NotificationDTO notification) {
        Queue<NotificationDTO> queue = notificationQueues.computeIfAbsent(userId, k -> new ConcurrentLinkedQueue<>());
        queue.offer(notification);
        processNotificationQueue(userId);
    }

    private void processNotificationQueue(Long userId) {
        Queue<NotificationDTO> queue = notificationQueues.get(userId);
        if (queue == null || queue.isEmpty()) {
            return;
        }

        LevelProgressDTO levelProgress = null;
        List<BadgeDetailResponseDTO> badges = new ArrayList<>();

        // 큐에 있는 모든 알림을 처리
        while (!queue.isEmpty()) {
            NotificationDTO notification = queue.poll();
            if (notification.getLevelProgress() != null) {
                levelProgress = notification.getLevelProgress();
            }
            if (notification.getBadges() != null) {
                badges.addAll(notification.getBadges());
            }
        }

        // 통합된 알림 생성 및 전송
        if (levelProgress != null || !badges.isEmpty()) {
            NotificationDTO combinedNotification = NotificationDTO.ofCombined(levelProgress, badges);
            sendNotification(userId, combinedNotification);
        }
    }

    private void sendNotification(Long userId, NotificationDTO notification) {
        SseEmitter emitter = emitters.get(userId);
        if (emitter != null) {
            try {
                // 이벤트 ID 생성 및 저장
                String eventId = String.valueOf(this.eventId.incrementAndGet());
                eventStore.put(eventId, notification);

                // 이벤트 전송
                emitter.send(SseEmitter.event()
                        .id(eventId)
                        .name(notification.getType())
                        .data(notification, MediaType.APPLICATION_JSON));

                log.info("알림 전송 성공: userId={}, eventId={}, type={}",
                        userId, eventId, notification.getType());
            } catch (IOException e) {
                log.error("알림 전송 실패: userId={}, error={}", userId, e.getMessage());
                emitters.remove(userId);
                emitter.complete();
            }
        }
    }

    private void removeExistingEmitter(Long userId) {
        SseEmitter existingEmitter = emitters.get(userId);
        if (existingEmitter != null) {
            existingEmitter.complete();
            emitters.remove(userId);
        }
    }
} 