package com.nsnn.andante.jindo.controller;

import com.nsnn.andante.jindo.dto.JindoResponse;
import com.nsnn.andante.jindo.dto.JindoStatisticsResponse;
import com.nsnn.andante.jindo.service.JindoService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.PastOrPresent;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Validated
@RestController
@RequestMapping("/api/streaks")
@RequiredArgsConstructor
public class JindoController {
    private final JindoService jindoService;

    @GetMapping("/{userId}")
    public ResponseEntity<List<JindoResponse>> getStreakList(
            @PathVariable Long userId,
            @RequestParam @PastOrPresent LocalDateTime startDate,
            @RequestParam LocalDateTime endDate) {

        List<JindoResponse> streakList = jindoService.getStreaksByDateRange(userId, startDate, endDate);
        return ResponseEntity.ok(streakList);
    }

    @GetMapping("/{userId}/statistics")
    public ResponseEntity<List<JindoStatisticsResponse>> getJindoStatistics(
            @PathVariable Long userId,
            @RequestParam @PastOrPresent LocalDateTime startDate,
            @RequestParam  LocalDateTime endDate) {

        List<JindoStatisticsResponse> statistics = jindoService.getJindoStatistics(userId, startDate, endDate);
        return ResponseEntity.ok(statistics);
    }
}

