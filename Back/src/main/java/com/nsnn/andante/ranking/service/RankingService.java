package com.nsnn.andante.ranking.service;

import com.nsnn.andante.common.exception.CustomException;
import com.nsnn.andante.ranking.dto.ExpRankingDTO;
import com.nsnn.andante.ranking.dto.ResponseDTO.SimilarityRankingsResponseDTO;
import com.nsnn.andante.ranking.dto.ResponseDTO.ExpRankingsResponseDTO;
import com.nsnn.andante.ranking.dto.ResponseDTO.UserExpRankingResponseDTO;
import com.nsnn.andante.ranking.dto.ResponseDTO.UserSimilarityResponseDTO;
import com.nsnn.andante.ranking.dto.SimilarityRankingDTO;
import com.nsnn.andante.ranking.dto.UserInfoDTO;
import com.nsnn.andante.ranking.entity.Record;
import com.nsnn.andante.ranking.entity.User;
import com.nsnn.andante.ranking.exception.RankingErrorCode;
import com.nsnn.andante.ranking.repository.RankingRecordRepository;
import com.nsnn.andante.ranking.repository.RankingUserRepository;
import com.nsnn.andante.ranking.util.ExpRankingMapper;
import com.nsnn.andante.ranking.util.RecordRankingMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class RankingService {

    private final RankingUserRepository rankingUserRepository;
    private final RankingRecordRepository rankingRecordRepository;

    public RankingService(RankingUserRepository rankingUserRepository,
                          RankingRecordRepository rankingRecordRepository) {
        this.rankingUserRepository = rankingUserRepository;
        this.rankingRecordRepository = rankingRecordRepository;
    }

    public UserExpRankingResponseDTO getExpRankings(Long userId) {
        Object[] result = rankingUserRepository.findUserWithRanking(userId)
                .orElseThrow(() -> new CustomException(RankingErrorCode.USER_NOT_FOUND));
        Object[] data = (Object[]) result[0];

        User user = (User) data[0];
        Long ranking = (Long) data[1];

        return UserExpRankingResponseDTO
                .builder()
                .userExpRanking(ExpRankingDTO
                        .builder()
                        .exp(user.getExp())
                        .level((int) user.getLevel())
                        .rank(ranking)
                        .user(UserInfoDTO.builder()
                                .imgUrl(user.getImgUrl())
                                .nickname(user.getNickname())
                                .userId(userId)
                                .build())
                        .build())
                .build();
    }

    public ExpRankingsResponseDTO getTotalRankings(Integer page, Integer size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "exp"));
        Page<User> pages = rankingUserRepository.findAllByOrderByExpDesc(pageable);
        return ExpRankingMapper.toDto(pages, page, size);
    }

    public UserSimilarityResponseDTO getMySimilarityRankings(Long userId) {
        Object[] result = rankingRecordRepository.findUserRankingBySimilarity(userId)
                .orElseThrow(() -> new CustomException(RankingErrorCode.USER_NOT_FOUND));
        Object[] data = (Object[]) result[0];

        return getUserSimilarityResponseDTO(userId, data);
    }

    public SimilarityRankingsResponseDTO getSimilarityRankings(Integer page, Integer size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "similarity"));
        Page<Record> pages = rankingRecordRepository.findAllByOrderBySimilarityDesc(pageable);
        return RecordRankingMapper.toDto(pages, page, size);
    }

    public UserSimilarityResponseDTO getTopChallengeSimilarityRankings(Long userId, Long challengeId /*int page, int size*/) {
        int page = 0;
        int size = 1;

        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "similarity"));
        Page<Object[]> result = rankingRecordRepository.findAllByUserAndChallengeOrderBySimilarityDesc(userId, challengeId, pageable);

        if (result.isEmpty()) {
            //TODO: 오류 던지기
            // 없는 인덱스들에 대해서 조회할 때 에러 주의
            System.out.println("heres");
        }

        Object[] firstData = result.getContent().get(0); // 첫 번째 요소 가져오기
        return getUserSimilarityResponseDTO(userId, firstData);
    }

    public SimilarityRankingsResponseDTO getChallengeSimilarityRankings(Long challengeId, Integer page, Integer size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "similarity"));
        Page<Object[]> result = rankingRecordRepository.findAllByChallengeOrderBySimilarityDesc(challengeId, pageable);

        List<SimilarityRankingDTO> rankings = result.getContent().stream().map(data -> {
            Record record = (Record) data[0];
            Long ranking = (Long) data[1];

            return SimilarityRankingDTO.builder()
                    .similarity(record.getSimilarity())
                    .rank(ranking)
                    .user(UserInfoDTO.builder()
                            .imgUrl(record.getUser().getImgUrl())
                            .nickname(record.getUser().getNickname())
                            .userId(record.getUser().getId())
                            .build())
                    .build();
        }).collect(Collectors.toList());

        return SimilarityRankingsResponseDTO.builder()
                .rankings(rankings)
                .totalPages(result.getTotalPages())
                .totalItems(result.getTotalElements())
                .currentPage(page)
                .build();
    }

    private UserSimilarityResponseDTO getUserSimilarityResponseDTO(Long userId, Object[] data) {
        Record record = (Record) data[0];
        Long ranking = (Long) data[1];

        return UserSimilarityResponseDTO.builder()
                .userSimilarityRanking(SimilarityRankingDTO.builder()
                        .similarity(record.getSimilarity())
                        .rank(ranking)
                        .user(UserInfoDTO.builder()
                                .imgUrl(record.getUser().getImgUrl())
                                .nickname(record.getUser().getNickname())
                                .userId(userId)
                                .build())
                        .build())
                .build();
    }
}

//TODO: pitch, tempo 구현 완료시 , 추가 구현 내용

//    public RecordRankingsResponseDTO getPitchSimilarityRankings(int page, int size) {
//        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "pitchSimilarity"));
//        Page<Record> pages = rankingRecordRepository.findAllByOrderByPitchSimilarityDesc(pageable);
//        return RecordRankingMapper.toDto(pages, page, size);
//    }
//
//    public RecordRankingsResponseDTO getTempoSimilarityRankings(int page, int size) {
//        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "tempoSimilarity"));
//        Page<Record> pages = rankingRecordRepository.findAllByOrderByTempoSimilarityDesc(pageable);
//        return RecordRankingMapper.toDto(pages, page, size);
//    }