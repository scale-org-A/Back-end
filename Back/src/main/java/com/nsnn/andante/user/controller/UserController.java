package com.nsnn.andante.user.controller;

import com.nsnn.andante.badge.dto.BadgesResponseDTO;
import com.nsnn.andante.post.dto.PaginatedPostsResponseDTO;
import com.nsnn.andante.post.service.PostService;
import com.nsnn.andante.user.dto.ProfileUpdateRequest;
import com.nsnn.andante.user.dto.request.PreferencesRequestDTO;
import com.nsnn.andante.user.dto.response.*;
import com.nsnn.andante.user.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import java.util.Optional;

@Validated
@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;
    private final PostService postService;

    public UserController(UserService userService, PostService postService) {
        this.userService = userService;
        this.postService = postService;
    }

    @GetMapping("/me")
    public ResponseEntity<HeaderInfoResponseDTO> getHeaderInfo(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        HeaderInfoResponseDTO userHeaderInfo = userService.getHeaderInfo(userId);
        return ResponseEntity.ok(userHeaderInfo);
    }

    @GetMapping("/me/profile")
    public ResponseEntity<UserProfileResponseDTO> getMyProfile(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        UserProfileResponseDTO userProfile = userService.getUserProfile(userId, userId);
        return ResponseEntity.ok(userProfile);
    }

    @GetMapping("/me/main")
    public ResponseEntity<UserProfileResponseDTO> getMyMainProfile(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        UserProfileResponseDTO userProfile = userService.getUserMainProfile(userId);
        return ResponseEntity.ok(userProfile);
    }

    @GetMapping("/{userId}/profile")
    public ResponseEntity<UserProfileResponseDTO> getProfile(HttpServletRequest request,
                                                             @PathVariable @Min(1) Long userId) {
        Long currentUserId = (Long) request.getAttribute("userId");
        UserProfileResponseDTO userProfile = userService.getUserProfile(currentUserId, userId);
        return ResponseEntity.ok(userProfile);
    }

    @Deprecated
    @GetMapping("/me/badges")
    public ResponseEntity<BadgesResponseDTO> getBadges(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        BadgesResponseDTO badgesResponseDTO = userService.getBadges(userId);
        return ResponseEntity.ok(badgesResponseDTO);
    }

    @GetMapping("/me/rewards/badges")
    public ResponseEntity<UserRewardsBadgeResponseDTO> getRewardsBadges(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        UserRewardsBadgeResponseDTO userBadgeDTO = userService.getRewardBadge(userId);
        return ResponseEntity.ok(userBadgeDTO);
    }

    @GetMapping("/me/rewards/exps")
    public ResponseEntity<UserExpResponseDTO> getRewardsExps(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        UserExpResponseDTO userExpResponseDTO = userService.getExp(userId);
        return ResponseEntity.ok(userExpResponseDTO);
    }

    //TODO: PATCH Profile
    @PatchMapping("/me/profile")
    public ResponseEntity<?> updateProfile(@RequestBody ProfileUpdateRequest profileRequest,
                                           HttpServletRequest servletRequest) {
        Optional<String> nickname = Optional.ofNullable(profileRequest.getNickname());
        Optional<String> imagePath = Optional.ofNullable(profileRequest.getImage_path());
        Long userId = (Long) servletRequest.getAttribute("userId");

        return userService.patchProfileUpdate(userId, nickname, imagePath);
    }


    @PostMapping("/me/preferences")
    public ResponseEntity<SuccessResponseDTO> savePreferences(@RequestBody PreferencesRequestDTO request,
                                                              HttpServletRequest servletRequest) {
        Long userId = (Long) servletRequest.getAttribute("userId");
        return ResponseEntity.ok(userService.savePreferences(userId, request));
    }

    @PostMapping("/{targetUserId}/follow")
    public ResponseEntity<Void> follow(@PathVariable @Min(1) Long targetUserId, HttpServletRequest servletRequest) {
        Long follower = (Long) servletRequest.getAttribute("userId");
        Long followee = targetUserId;

        userService.follow(follower, followee);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{targetUserId}/unfollow")
    public ResponseEntity<Void> unfollow(@PathVariable @Min(1) Long targetUserId, HttpServletRequest servletRequest) {
        Long follower = (Long) servletRequest.getAttribute("userId");
        Long followee = targetUserId;

        userService.unfollow(follower, followee);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/me/followings")
    public ResponseEntity<PaginatedUserInfoResponseDTO> getMyFollowings
            (@RequestParam(required = false) Long cursor,
             @RequestParam(required = false) @Max(100) Integer page,
             HttpServletRequest servletRequest) {

        Long userId = (Long) servletRequest.getAttribute("userId");
        return ResponseEntity.ok(userService.findMyFollowings(userId, cursor, page));
    }

    @GetMapping("/me/followers")
    public ResponseEntity<PaginatedUserInfoResponseDTO> getMyFollowers(
            @RequestParam(required = false) Long cursor,
            @RequestParam(required = false) @Max(100) Integer page,
            HttpServletRequest servletRequest) {

        Long userId = (Long) servletRequest.getAttribute("userId");
        return ResponseEntity.ok(userService.findMyFollowers(userId, cursor, page));
    }

    @GetMapping("/me/posts")
    public ResponseEntity<PaginatedPostsResponseDTO> getMyPosts (
            @RequestParam(required = false) Long cursor,
            @RequestParam(required = false) @Max(100) Integer page,
            HttpServletRequest request) {

        Long userId = (Long) request.getAttribute("userId");
        return ResponseEntity.ok(postService.findMyPosts(userId, cursor, page));
    }

    @GetMapping("/me/liked-posts")
    public ResponseEntity<PaginatedPostsResponseDTO> getLikedPosts(
            @RequestParam(required = false) Long cursor,
            @RequestParam(required = false) @Max(100) Integer pageSize,
            HttpServletRequest request) {

        Long userId = (Long) request.getAttribute("userId");
        PaginatedPostsResponseDTO paginatedPostsResponseDTO = postService.findLikedPosts(userId, cursor, pageSize);
        return ResponseEntity.ok(paginatedPostsResponseDTO);
    }

    @GetMapping("/{userId}/posts")
    public ResponseEntity<PaginatedPostsResponseDTO> getUserPosts (
            @PathVariable Long userId,
            @RequestParam(required = false) Long cursor,
            @RequestParam(required = false) @Max(100) Integer page) {

        PaginatedPostsResponseDTO paginatedPostsResponseDTO = postService.findUserPosts(userId, cursor, page);
        return ResponseEntity.ok(paginatedPostsResponseDTO);
    }

}