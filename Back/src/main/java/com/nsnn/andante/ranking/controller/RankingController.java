package com.nsnn.andante.ranking.controller;

import com.nsnn.andante.ranking.dto.ResponseDTO.SimilarityRankingsResponseDTO;
import com.nsnn.andante.ranking.dto.ResponseDTO.ExpRankingsResponseDTO;
import com.nsnn.andante.ranking.dto.ResponseDTO.UserExpRankingResponseDTO;
import com.nsnn.andante.ranking.dto.ResponseDTO.UserSimilarityResponseDTO;
import com.nsnn.andante.ranking.service.RankingService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Validated
@RestController
@RequestMapping("/api/rankings")
public class RankingController {

    private final RankingService rankingService;

    public RankingController(RankingService rankingService) {
        this.rankingService = rankingService;
    }

    @GetMapping("/exp/me")
    public ResponseEntity<UserExpRankingResponseDTO> getMyExpRankings(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return ResponseEntity.ok(rankingService.getExpRankings(userId));
    }

    //TODO : 인덱스 초과시 오류 해결
    @GetMapping("/exp/{userId}")
    public ResponseEntity<UserExpRankingResponseDTO> getUserExpRankings(@PathVariable @Min(1) Long userId) {
        return ResponseEntity.ok(rankingService.getExpRankings(userId));
    }

    @GetMapping("/exp")
    public ResponseEntity<ExpRankingsResponseDTO> getTotalRankings(@RequestParam(defaultValue = "0")  @Min(0) Integer page,
                                                                   @RequestParam(defaultValue = "10") @Min(1) @Max(100) Integer size) {
        return ResponseEntity.ok(rankingService.getTotalRankings(page, size));
    }

    @GetMapping("/similarity/me")
    public ResponseEntity<UserSimilarityResponseDTO> getMySimilarityRankings(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return ResponseEntity.ok(rankingService.getMySimilarityRankings(userId));
    }

    //TODO : 해야함
    //인덱스 초과시 오류 해결
    @GetMapping("/similarity/{userId}")
    public ResponseEntity<UserSimilarityResponseDTO> getUserSimilarityRankings(@PathVariable Long userId) {
        return ResponseEntity.ok(rankingService.getMySimilarityRankings(userId));
    }

    @GetMapping("/similarity")
    public ResponseEntity<SimilarityRankingsResponseDTO> getSimilarityRankings(@RequestParam(defaultValue = "0")  @Min(0) Integer page,
                                                                               @RequestParam(defaultValue = "10")  @Min(1) @Max(100) Integer size) {
        return ResponseEntity.ok(rankingService.getSimilarityRankings(page, size));
    }

    @GetMapping("/{challengeId}/similarity/me")
    public ResponseEntity<UserSimilarityResponseDTO> getMyTopChallengeSimilarityRankings(@PathVariable @Min(1) Long challengeId,
                                                                                         HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return ResponseEntity.ok(rankingService.getTopChallengeSimilarityRankings(userId, challengeId));
    }

    @GetMapping("/{challengeId}/similarity/{userId}")
    public ResponseEntity<UserSimilarityResponseDTO> getUserTopChallengeSimilarityRankings(@PathVariable @Min(1) Long challengeId,
                                                                                           @PathVariable @Min(1) Long userId) {
        return ResponseEntity.ok(rankingService.getTopChallengeSimilarityRankings(userId, challengeId));
    }

    @GetMapping("/{challengeId}/similarity")
    public ResponseEntity<SimilarityRankingsResponseDTO> getChallengeSimilarityRankings(@PathVariable @Min(1) Long challengeId,
                                                                                        @RequestParam(defaultValue = "0") @Min(0) Integer page,
                                                                                        @RequestParam(defaultValue = "10") @Min(1) @Max(100) Integer size) {
        return ResponseEntity.ok(rankingService.getChallengeSimilarityRankings(challengeId, page, size));
    }

    // TODO Smilarity -> pitch & tempo
//    @GetMapping("/similarity/me")
//    public ResponseEntity<?> getMyExpRankings(@RequestParam(defaultValue = "0") int page,
//                                              @RequestParam(defaultValue = "5") int size) {
//        return ResponseEntity.ok(rankingService.getMyExpRankings(page, size));
//    }

//    @GetMapping("/similarity/pitch")
//    public ResponseEntity<RecordRankingsResponseDTO> getPitchSimilarityRankings(@RequestParam(defaultValue = "0") int page,
//                                                                              @RequestParam(defaultValue = "10") int size) {
//        return ResponseEntity.ok(rankingService.getPitchSimilarityRankings(page, size));
//    }
//
//    @GetMapping("/similarity/tempo")
//    public ResponseEntity<RecordRankingsResponseDTO> getTempoSimilarityRankings(@RequestParam(defaultValue = "0") int page,
//                                                                              @RequestParam(defaultValue = "10") int size) {
//        return ResponseEntity.ok(rankingService.getTempoSimilarityRankings(page, size));
//    }
}