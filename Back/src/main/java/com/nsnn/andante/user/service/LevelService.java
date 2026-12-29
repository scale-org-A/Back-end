package com.nsnn.andante.user.service;

import com.nsnn.andante.common.exception.CustomException;
import com.nsnn.andante.user.dto.LevelProgressDTO;
import com.nsnn.andante.user.entity.LevelInfo;
import com.nsnn.andante.user.entity.User;
import com.nsnn.andante.user.entity.UserExp;
import com.nsnn.andante.user.event.LevelUpEvent;
import com.nsnn.andante.user.exception.UserErrorCode;
import com.nsnn.andante.user.repository.LevelInfoRepository;
import com.nsnn.andante.user.repository.UserExpRepository;
import com.nsnn.andante.user.repository.UserRepository;
import jakarta.persistence.Cacheable;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import java.util.stream.Collectors;

@Service
@Transactional
@RequiredArgsConstructor
public class LevelService {
    private final LevelInfoRepository levelInfoRepository;
    private final UserRepository userRepository;
    private final UserExpRepository userExpRepository;
    private final ApplicationEventPublisher eventPublisher;

    public void addExperience(Long userId, int gainedExp, String description) {
        // 1. 유저 조회
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new CustomException(UserErrorCode.USER_NOT_FOUND));

        // 2. 경험치 내역 저장
        UserExp userExp = UserExp.builder()
                .user(user)
                .exp((short) gainedExp)
                .description(description)
                .build();
        userExpRepository.save(userExp);

        // 3. 경험치 추가
        int previousLevel = user.getLevel();
        user.addExp(gainedExp);

        // 4. 경험치가 0이면 레벨 체크를 하지 않음
        if (user.getExp() == 0) {
            userRepository.save(user);
            return;
        }

        // 5. 현재 경험치로 레벨 정보 조회
        LevelInfo currentLevelInfo = levelInfoRepository.findCurrentLevelByExp(user.getExp())
                .orElseThrow(() -> new CustomException(UserErrorCode.LEVEL_INFO_NOT_FOUND));

        // 6. 레벨업 체크 및 이벤트 발행
        if (currentLevelInfo.getLevel() > user.getLevel()) {
            eventPublisher.publishEvent(new LevelUpEvent(
                    userId,
                    user.getLevel(),
                    currentLevelInfo.getLevel(),
                    user.getExp()
            ));
            user.setLevel(currentLevelInfo.getLevel());
        }

        userRepository.save(user);
    }

    // 레벨 진행 상황 조회
    public LevelProgressDTO getLevelProgress(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new CustomException(UserErrorCode.USER_NOT_FOUND));

        LevelInfo currentLevelInfo = levelInfoRepository.findCurrentLevelByExp(user.getExp())
                .orElseThrow(() -> new CustomException(UserErrorCode.LEVEL_INFO_NOT_FOUND));

        LevelInfo nextLevelInfo = levelInfoRepository.findNextLevel(currentLevelInfo.getLevel())
                .orElse(currentLevelInfo);

        return LevelProgressDTO.builder()
                .level(currentLevelInfo.getLevel())
                .currentExp(currentLevelInfo.getAccumulatedExp()-user.getExp())
                .maxExp(nextLevelInfo.getRequiredExp())
                .build();
    }

}