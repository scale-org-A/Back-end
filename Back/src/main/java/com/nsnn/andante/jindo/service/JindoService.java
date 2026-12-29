package com.nsnn.andante.jindo.service;

import com.nsnn.andante.common.exception.CustomException;
import com.nsnn.andante.jindo.dto.JindoResponse;
import com.nsnn.andante.jindo.dto.JindoStatisticsResponse;
import com.nsnn.andante.jindo.exception.JindoErrorCode;
import com.nsnn.andante.jindo.repository.JindoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class JindoService {

    private final JindoRepository jindoRepository;
    private LocalDateTime now = LocalDateTime.now();

    public List<JindoResponse> getStreaksByDateRange(Long userId, LocalDateTime from, LocalDateTime to) {
        LocalDateTime minDate = now.minusYears(3);

        if (from.isAfter(to)) {
            throw new CustomException(JindoErrorCode.STREAK_INVALID_DATE);
        }

        if (ChronoUnit.YEARS.between(from, to) >= 3) {
            throw new CustomException(JindoErrorCode.STREAK_LARGE_RANGE_DATE);
        }

        if(to.isAfter(now.plusDays(1))) {
            throw new CustomException(JindoErrorCode.STREAK_LARGE_END_DATE);
        }

        List<JindoResponse> rawList = jindoRepository.getStreaksByDateRange(userId, from, to);

        // 중복 제거를 위해 Set 사용 (LocalDate 기준)
        Set<LocalDate> uniqueDates = new HashSet<>();
        List<JindoResponse> filteredList = new ArrayList<>();

        for (JindoResponse response : rawList) {
            LocalDate dateOnly = response.getCreatedAt().toLocalDate(); // 날짜만 추출
            if (uniqueDates.add(dateOnly)) {  // 중복되지 않는 경우에만 추가
                filteredList.add(new JindoResponse(response.getId(), dateOnly.atStartOfDay()));
            }
        }

        return filteredList;
    }

    public List<JindoStatisticsResponse> getJindoStatistics(Long userId, LocalDateTime from, LocalDateTime to) {
        if (from.isAfter(to)) {
            throw new CustomException(JindoErrorCode.STREAK_INVALID_DATE);
        }

        if (ChronoUnit.YEARS.between(from, to) >= 3) {
            throw new CustomException(JindoErrorCode.STREAK_LARGE_RANGE_DATE);
        }

        if (to.isAfter(now.plusDays(1))) {
            throw new CustomException(JindoErrorCode.STREAK_LARGE_END_DATE);
        }

        // 1. JPA에서 가져온 데이터 (LocalDateTime → LocalDate 변환 & 중복 제거)
        List<LocalDate> challengeDates = jindoRepository.getStreaksByDateRange(userId, from, to)
                .stream()
                .map(jindo -> jindo.getCreatedAt().toLocalDate())
                .distinct()
                .sorted()
                .toList();

        // 2. 도전한 일 합계
        int totalChallengeDays = challengeDates.size();

        // 3. 도전하지 않은 일 합계
        long totalDays = ChronoUnit.DAYS.between(from.toLocalDate(), to.toLocalDate()) + 1;
        int totalMissedDays = (int) (totalDays - totalChallengeDays);

        // 4. 최대 연속 도전 일 계산
        int maxStreakRange = getMaxStreak(challengeDates);

        return List.of(
                new JindoStatisticsResponse("1", "도전한 일 합계", totalChallengeDays),
                new JindoStatisticsResponse("2", "도전하지 않은 일 합계", totalMissedDays),
                new JindoStatisticsResponse("3", "최대 연속 도전 일", maxStreakRange)
        );
    }

    /**
     * 최대 연속 도전 일 계산
     */
    private int getMaxStreak(List<LocalDate> challengeDates) {

        if(challengeDates.size() == 0) {
            return 0;
        }


        int maxStreak = 0;
        int currentStreak = 1;

        for (int i = 1; i < challengeDates.size(); i++) {
            if (challengeDates.get(i).equals(challengeDates.get(i - 1).plusDays(1))) {
                currentStreak++;
            } else {
                maxStreak = Math.max(maxStreak, currentStreak);
                currentStreak = 1;
            }
        }

        return Math.max(maxStreak, currentStreak);
    }

}