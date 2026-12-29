package com.nsnn.andante.challenge.controller;

import com.nsnn.andante.challenge.dto.*;
import com.nsnn.andante.challenge.service.ChallengeChartService;
import com.nsnn.andante.challenge.service.ChallengeService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.List;

@RestController
@RequestMapping("/api/challenges")
public class ChallengeController {

    private final ChallengeService challengeService;
    private final ChallengeChartService challengeChartService;

    public ChallengeController(ChallengeService challengeService, ChallengeChartService challengeChartService) {
        this.challengeService = challengeService;
        this.challengeChartService = challengeChartService;
    }

    @GetMapping
    public ResponseEntity<PaginatedChallengeResponseDTO> getChallengeList (
            @RequestParam(required = false) List<Integer> level,
            @RequestParam(required = false) List<Integer> composer,
            @RequestParam(required = false) List<Integer> mood,
            @RequestParam(required = false) Integer cursor,
            @RequestParam(required = false) Integer page,
            HttpServletRequest request) {

        Long userId = (Long) request.getAttribute("userId");
        FilterDTO filterDTO = new FilterDTO();
        filterDTO.setLevel(level);
        filterDTO.setComposer(composer);
        filterDTO.setMood(mood);

        return ResponseEntity.ok(challengeService.findChallengesByFilter(userId, filterDTO, cursor, page));
    }

    @GetMapping("/me/challenging")
    public ResponseEntity<PaginatedChallengeResponseDTO> getMyChallenges (
            @RequestParam(required = false) Integer cursor,
            @RequestParam(required = false) Integer page,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return ResponseEntity.ok(challengeService.findMyChallenges(userId, cursor, page));
    }

    @GetMapping("/me/likes")
    public ResponseEntity<PaginatedChallengeResponseDTO> getMyLikes (
            @RequestParam(required = false) Integer cursor,
            @RequestParam(required = false) Integer page,
            HttpServletRequest request) {

        Long userId = (Long) request.getAttribute("userId");
        return ResponseEntity.ok(challengeService.findMyLikes(userId, cursor, page));
    }

    @GetMapping("/recommendations")
    public ResponseEntity<RecommendChallengeResponseDTO> getChallengeRecommendations (HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return ResponseEntity.ok(challengeService.findRecommendations(userId));
    }

    @GetMapping("/popular")
    public PopularChallengeResponseDTO getPopularChallenges (HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return challengeService.findTwoHoursPopularChallenges(userId);
    }

    @GetMapping("/{challengeId}")
    public ResponseEntity<ChallengeDetailResponseDTO> getChallengeById (@PathVariable @Min(1) @Max(100) Integer challengeId, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return ResponseEntity.ok(challengeService.findChallengeById(challengeId, userId));
    }

    @PostMapping("/{challengeId}/like")
    public ResponseEntity<ChallengeLikeDTO> likesChallenge(@PathVariable @Min(1) @Max(100) Integer challengeId, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        System.out.println("userId = " + userId);
        return ResponseEntity.ok().body(challengeService.likeChallenge(challengeId, userId));
    }

    @GetMapping("/search/title")
    public ResponseEntity<PaginatedChallengeResponseDTO> getChallengeSearchResultsByTitle (
            HttpServletRequest request,
            @RequestParam @Size(min = 1, max = 20) String keyword,
            @RequestParam(required = false) Integer cursor,
            @RequestParam(required = false) Integer page) {

        Long userId = (Long) request.getAttribute("userId");
        return ResponseEntity.ok(challengeService.searchChallengesByTitle(userId, keyword, cursor, page));
    }

    @GetMapping("/search/composer")
    public ResponseEntity<PaginatedChallengeResponseDTO> getChallengeSearchResultsByComposer (
            HttpServletRequest request,
            @RequestParam @Size(min = 1, max = 20) String keyword,
            @RequestParam(required = false) Integer cursor,
            @RequestParam(required = false) Integer page) {

        Long userId = (Long) request.getAttribute("userId");
        return ResponseEntity.ok(challengeService.searchChallengesByComposer(userId, keyword, cursor, page));
    }

    // MediaType.TEXT_EVENT_STREAM_VALUE 로 명시해줘야 브라우저에서 해당 URL을 SSE 스트림으로 인식하여 연결을 맺게 됨.
    @GetMapping(value = "/similarity-result/subscribe", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter subscribeToSimilarityResult(
            @RequestParam("correlationId")
            @Pattern(regexp = "^[0-9a-f]{8}-[0-9a-f]{4}-4[0-9a-f]{3}-[89ab][0-9a-f]{3}-[0-9a-f]{12}$")
            String correlationId) {
        return challengeService.makeSseConnection(correlationId);
    }

    @PostMapping("/{challengeId}/similarity")
    public ResponseEntity<Void> requestCalculateSimilarity (
            @PathVariable @Min(1) @Max(100) Integer challengeId,
            @RequestBody CalculateSimilarityRequestDTO calculateSimilarityRequestDTO,
            HttpServletRequest request) {

        Long userId = (Long) request.getAttribute("userId");
        challengeService.sendCalculateSimilarityRequest(userId, challengeId, calculateSimilarityRequestDTO);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @PostMapping("/similarity-result")
    public ResponseEntity<Void> postSimilarityResult (@RequestBody CalculateSimilarityResponseDTO calculateSimilarityResponseDTO) {
        challengeService.handleCalculatedSimilarity(calculateSimilarityResponseDTO);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @GetMapping("/{challengeId}/records/{userId}")
    public ResponseEntity<ChallengeRecordsResponseDTO> getChallengeRecords(
            @PathVariable("challengeId") @Min(1) @Max(100) Long challengeId,
            HttpServletRequest request
    ) {
        Long userId = (Long) request.getAttribute("userId");

        return ResponseEntity.ok(challengeChartService.getChallengeRecords(challengeId, userId));
    }

    @GetMapping("/{challengeId}/records/{userId}/statistic")
    public ResponseEntity<List<ChallengeRecordStatisticDTO>> getChallengeRecordsStatistics (
            @PathVariable("challengeId") @Min(1) @Max(100) Long challengeId,
            HttpServletRequest request
    ) {
        Long userId = (Long) request.getAttribute("userId");

        return ResponseEntity.ok(challengeChartService.getChallengeRecordStatistic(challengeId,userId ));
    }

    // 유저별 최댓값 similarity 조회
    @GetMapping("/{challengeId}/user-max-similarity")
    public ResponseEntity<List<ChallengeRecordHistogramDTO>> getMaxSimilarityPerUser(
            @PathVariable @Min(1) @Max(100) Long challengeId) {

        List<ChallengeRecordHistogramDTO> maxSimilarityRecords = challengeChartService.getMaxSimilarityPerUser(challengeId);
        return ResponseEntity.ok(maxSimilarityRecords);
    }

    @GetMapping("/{challengeId}/me/records")
    public ResponseEntity<List<RecordDTO>> getMyRecords (@PathVariable(name = "challengeId") @Min(1) @Max(100) Integer challengeId, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return ResponseEntity.ok(challengeService.findMyRecords(challengeId, userId));
    }

    @GetMapping("/composer/{songId}")
    public ResponseEntity<List<ChallengeResponseDTO>> getChallengesByComposer(
            @PathVariable Integer songId,
            @RequestParam @Size(min = 1, max = 50) String composerName) {
        return ResponseEntity.ok(challengeService.findByComposerName(songId, composerName));
    }

    @GetMapping("/search")
    public ResponseEntity<ChallengeResponseDTO> getChallengeByTitle(
            @RequestParam @Size(min = 1, max = 50) String title,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return ResponseEntity.ok(challengeService.findChallengeByExactTitle(userId, title));
    }
}
