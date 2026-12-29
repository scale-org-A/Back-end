package com.nsnn.andante.post.controller;

import com.nsnn.andante.post.dto.FeedResponseDTO;
import com.nsnn.andante.post.service.FeedService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/feed")
public class FeedController {

    private final FeedService feedService;

    @GetMapping
    public ResponseEntity<FeedResponseDTO> getMainFeed(
            HttpServletRequest request,
            @RequestParam(value = "cursor", required = false) Long followCursor
    ) {
        Long userId = (Long) request.getAttribute("userId");
        FeedResponseDTO feedResponseDTO = feedService.getMainFeed(userId, followCursor);
        return ResponseEntity.ok(feedResponseDTO);
    }

}
