package com.nsnn.andante.challenge.service;

import com.nsnn.andante.challenge.dto.*;
import com.nsnn.andante.challenge.exception.ChallengeErrorCode;
import com.nsnn.andante.challenge.repository.ChallengeRepository;
import com.nsnn.andante.challenge.repository.RecordRepository;
import com.nsnn.andante.common.exception.CustomException;
import com.nsnn.andante.user.exception.UserErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ChallengeChartService {
    private final RecordRepository challengeRecordRepository;
    private final ChallengeRepository challengeRepository;

    public ChallengeRecordsResponseDTO getChallengeRecords(Long challengeId, Long userId) {

        if(userId <= 0){
            throw new CustomException(UserErrorCode.INVALID_USER_ID);
        }

        List<ChallengeRecordChartDTO> chartData = challengeRecordRepository.findRecordsByUserAndChallenge(challengeId, userId);

        String challengeTitle = challengeRepository.findChallengeTitle(challengeId);

        if(challengeTitle == null) {
            throw new CustomException(ChallengeErrorCode.CHALLENGE_NOT_FOUND);
        }
        String userNickName = challengeRepository.findUserNickName(userId);

        if(userNickName == null) {
            throw new CustomException(UserErrorCode.USER_NOT_FOUND);
        }

        ChallengeUserAndSongInfoDTO userInfoData = new ChallengeUserAndSongInfoDTO(userNickName, challengeTitle);

        if(userInfoData.getSongName() == null){
            throw new CustomException(ChallengeErrorCode.CHALLENGE_NOT_FOUND);
        }
        return new ChallengeRecordsResponseDTO(userInfoData.getNickname(), userInfoData.getSongName(), chartData);

    }

    public List<ChallengeRecordStatisticDTO> getChallengeRecordStatistic(Long challengeId, Long userId ) {
        ChallengeRecordStatCaluateDTO cals = challengeRecordRepository.calChallengeStats(challengeId, userId);

        if(userId != null && userId <= 0){
            throw new CustomException(UserErrorCode.INVALID_USER_ID);
        }

        if(cals.getFirstChallengeDate() == null){
           return List.of();
        }
        return List.of(
                new ChallengeRecordStatisticDTO(1, "챌린지에 처음 도전한 날짜", cals.getFirstChallengeDate().toString()),
                new ChallengeRecordStatisticDTO(2, "챌린지 총 참여일", String.valueOf(cals.getTotalParticipationDays()) + "일"),
                new ChallengeRecordStatisticDTO(3, "챌린지 총 참여횟수", String.valueOf(cals.getTotalAttempts()) +"일"),
                new ChallengeRecordStatisticDTO(4, "평균 유사도", String.format("%.1f%%", cals.getAverageSimilarity()) ),
                new ChallengeRecordStatisticDTO(5, "최고 유사도", String.format("%.1f%%", cals.getMaxSimilarity()) )
        );
    }

    // userId 별 최댓값 similarity를 찾는 쿼리 실행
    public List<ChallengeRecordHistogramDTO> getMaxSimilarityPerUser(Long challengeId) {
        List<ChallengeRecordHistogramDTO> result = challengeRecordRepository.findMaxSimilarityByChallengeId(challengeId);

        if(result == null || result.isEmpty()){
            return List.of();
        }
        return result;
    }
}
