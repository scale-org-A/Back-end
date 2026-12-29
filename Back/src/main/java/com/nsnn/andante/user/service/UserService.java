package com.nsnn.andante.user.service;

import com.nsnn.andante.badge.dto.BadgeDTO;
import com.nsnn.andante.badge.dto.BadgeDetailResponseDTO;
import com.nsnn.andante.badge.dto.BadgesResponseDTO;
import com.nsnn.andante.badge.event.FollowEvent;
import com.nsnn.andante.badge.repository.BadgeRepository;
import com.nsnn.andante.badge.type.BadgeType;
import com.nsnn.andante.common.exception.CustomException;
import com.nsnn.andante.post.entity.Streak;
import com.nsnn.andante.user.dto.*;
import com.nsnn.andante.user.dto.request.PreferencesRequestDTO;
import com.nsnn.andante.user.dto.response.*;
import com.nsnn.andante.user.entity.*;
import com.nsnn.andante.user.exception.UserErrorCode;
import com.nsnn.andante.user.repository.*;
import jakarta.transaction.Transactional;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final FollowersRepository followersRepository;
    private final PostRepository postRepository;
    private final StreakRepository streakRepository;
    private final UserBadgeRepository userBadgeRepository;
    private final UserExpRepository userExpRepository;
    private final BadgeRepository badgeRepository;
    private final PreferencesRepository preferencesRepository;
    private final LevelInfoRepository levelInfoRepository;
    private ApplicationEventPublisher eventPublisher;
    private final String AWS_BADGE_URL = "https://andante.s3.ap-southeast-2.amazonaws.com/system/badge/";

    public UserService(UserRepository userRepository,
                       FollowersRepository followersRepository,
                       PostRepository postRepository,
                       StreakRepository streakRepository,
                       UserBadgeRepository userBadgeRepository,
                       UserExpRepository userExpRepository,
                       BadgeRepository badgeRepository,
                       PreferencesRepository preferencesRepository, LevelInfoRepository levelInfoRepository,
                       ApplicationEventPublisher eventPublisher) {
        this.userRepository = userRepository;
        this.followersRepository = followersRepository;
        this.postRepository = postRepository;
        this.streakRepository = streakRepository;
        this.userBadgeRepository = userBadgeRepository;
        this.userExpRepository = userExpRepository;
        this.badgeRepository = badgeRepository;
        this.preferencesRepository = preferencesRepository;
        this.levelInfoRepository = levelInfoRepository;
        this.eventPublisher = eventPublisher;
    }

    public HeaderInfoResponseDTO getHeaderInfo(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new CustomException(UserErrorCode.USER_NOT_FOUND));

        return HeaderInfoResponseDTO.builder()
                .id(user.getId())
                .nickname(user.getNickname())
                .imgURL(user.getImgUrl())
                .build();
    }

    public UserExpResponseDTO getExp(Long userId) {

        List<ExpDTO> exps = userExpRepository.findByUser_Id(userId).stream()
                .map(userExp -> new ExpDTO(
                        userExp.getId(),
                        userExp.getUser().getId(),
                        userExp.getExp(),
                        userExp.getDescription(),
                        userExp.getCreatedAt() != null
                                ? userExp.getCreatedAt().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))
                                : null // createdAt이 null이면 null 반환
                ))
                .collect(Collectors.toList());

        return UserExpResponseDTO.builder()
                .userExps(exps)
                .build();
    }

    public UserRewardsBadgeResponseDTO getRewardBadge(Long userId) {

        List<UserBadgeDTO> badges = userBadgeRepository.findByUser_Id(userId).stream()
                .map(userBadge -> new UserBadgeDTO(
                        userBadge.getId(),
                        userBadge.getUser().getId(),
                        userBadge.getBadgeType().getTitle(),
                        userBadge.getCreatedAt() != null
                                ? userBadge.getCreatedAt().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))
                                : null
                ))
                .collect(Collectors.toList());

        return UserRewardsBadgeResponseDTO.builder()
                .badges(badges)
                .build();
    }

    @Deprecated
    public BadgesResponseDTO getBadges(Long userId) {
        List<BadgeType> userBadgeTypes = userBadgeRepository.findBadgeTypesByUserId(userId);

        List<BadgeDTO> badgeDTOS = badgeRepository.findAll().stream()
                .map(badge -> new BadgeDTO(
                        badge.getId(),
                        userBadgeTypes.contains(badge.getBadgeType())
                ))
                .collect(Collectors.toList());

        return BadgesResponseDTO.builder()
                .badges(badgeDTOS)
                .build();
    }

    public UserProfileResponseDTO getUserProfile(Long currentUserId, Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new CustomException(UserErrorCode.USER_NOT_FOUND));

        LevelInfo levelInfo = levelInfoRepository.findNowLevel(user.getExp())
                .orElseThrow(() -> new CustomException(UserErrorCode.LEVEL_INFO_NOT_FOUND));
        int nowLevelExp = user.getExp() - levelInfo.getAccumulatedExp();
        int nowLevelMaxExp = levelInfo.getRequiredExp();

        boolean isFollowing = false;
        if (currentUserId != null) {
            isFollowing = followersRepository.existsByFollowerIdAndFolloweeIdAndIsActiveTrue(currentUserId, userId);
        }

        // ✅ followers, followings 가져오기
        int followings = followersRepository.countFollowingsByUserId(userId);
        int followers = followersRepository.countFollowersByUserId(userId);

        // ✅ totalLikes 가져오기
        int totalLikes = postRepository.getTotalLikesByUserId(userId);

        // ✅ 이번 달 streak 가져오기
        List<Streak> streaks = streakRepository.findThisMonthStreaksByUserId(userId);

        // ✅ 이번 달의 첫째 날과 마지막 날 구하기
        LocalDate today = LocalDate.now();
        YearMonth currentMonth = YearMonth.of(today.getYear(), today.getMonthValue());
        int daysInMonth = currentMonth.lengthOfMonth(); // 이번 달의 총 일 수
        LocalDate firstDayOfMonth = currentMonth.atDay(1);

        // ✅ 날짜별 개수 정제
        Map<String, Long> streakMap = streaks.stream()
                .collect(Collectors.groupingBy(
                        s -> s.getCreatedAt().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")),
                        Collectors.counting()
                ));

        // ✅ 이번 달 모든 날짜를 포함하여 리스트 생성
        List<StreakSummaryDTO> streakSummaryList = new ArrayList<>();
        for (int i = 0; i < daysInMonth; i++) {
            String date = firstDayOfMonth.plusDays(i).format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
            long count = streakMap.getOrDefault(date, 0L);
            streakSummaryList.add(new StreakSummaryDTO(date, count));
        }

        // ✅ 사용자의 뱃지 목록 가져오기
        List<BadgeDetailResponseDTO> myBadgeList = userBadgeRepository.findBadgeDataByUserId(userId).stream()
                .map(badgeType -> {
                    return BadgeDetailResponseDTO.builder()
                            .badgeId(badgeType.ordinal() + 1)
                            .title(badgeType.getTitle())
                            .description(badgeType.getDescription())
                            .exp(badgeType.getExp())
                            .build();
                })
                .collect(Collectors.toList());

        return UserProfileResponseDTO.builder()
                .userId(user.getId())
                .email(user.getEmail())
                .nickname(user.getNickname())
                .img_Url(user.getImgUrl())
                .level(user.getLevel())
                .nowLevelExp(nowLevelExp)
                .nowLevelMaxExp(nowLevelMaxExp)
                .isFollowing(isFollowing)
                .followings(followings)
                .followees(followers)
                .total_Likes(totalLikes)
                .streaksSummaryDTO(streakSummaryList)
                .myBadgeDTO(myBadgeList)
                .build();
    }

    public UserProfileResponseDTO getUserMainProfile(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new CustomException(UserErrorCode.USER_NOT_FOUND));

        LevelInfo levelInfo = levelInfoRepository.findNowLevel(user.getExp())
                .orElseThrow(() -> new CustomException(UserErrorCode.LEVEL_INFO_NOT_FOUND));
        int nowLevelExp = user.getExp() - levelInfo.getAccumulatedExp();
        int nowLevelMaxExp = levelInfo.getRequiredExp();

        // ✅ followers, followings 가져오기
        int followings = followersRepository.countFollowingsByUserId(userId);
        int followers = followersRepository.countFollowersByUserId(userId);

        // ✅ totalLikes 가져오기
        int totalLikes = postRepository.getTotalLikesByUserId(userId);

        // ✅ 14일 streak 가져오기
        LocalDate today = LocalDate.now();
        LocalDate startDate = today.minusDays(13); // 14일간 조회 (오늘 포함)
        LocalDateTime startDateTime = startDate.atStartOfDay(); // 00:00:00
        LocalDateTime endDateTime = today.atTime(LocalTime.MAX); // 23:59:59

        List<Streak> streaks = streakRepository.findRecentStreaksByUserId(userId, startDateTime, endDateTime);

        // ✅ 날짜별 개수 정제
        Map<String, Long> streakMap = streaks.stream()
                .collect(Collectors.groupingBy(
                        s -> s.getCreatedAt().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")),
                        Collectors.counting()
                ));

        // ✅ 14일 동안의 모든 날짜를 포함하여 리스트 생성
        List<StreakSummaryDTO> streakSummaryList = new ArrayList<>();
        for (int i = 0; i < 14; i++) {
            String date = startDate.plusDays(i).format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
            long count = streakMap.getOrDefault(date, 0L); // 데이터가 없으면 0을 넣음
            streakSummaryList.add(new StreakSummaryDTO(date, count));
        }
        // ✅ 사용자의 뱃지 목록 가져오기
        List<BadgeDetailResponseDTO> myBadgeList = userBadgeRepository.findBadgeDataByUserId(userId).stream()
                .map(badgeType -> {
                    return BadgeDetailResponseDTO.builder()
                            .badgeId(badgeType.ordinal() + 1)
                            .title(badgeType.getTitle())
                            .description(badgeType.getDescription())
                            .exp(badgeType.getExp())
                            .build();
                })
                .collect(Collectors.toList());

        return UserProfileResponseDTO.builder()
                .userId(user.getId())
                .email(user.getEmail())
                .nickname(user.getNickname())
                .img_Url(user.getImgUrl())
                .level(user.getLevel())
                .nowLevelExp(nowLevelExp)
                .nowLevelMaxExp(nowLevelMaxExp)
                .followings(followings)
                .followees(followers)
                .total_Likes(totalLikes)
                .streaksSummaryDTO(streakSummaryList)
                .myBadgeDTO(myBadgeList)
                .build();
    }

    @Transactional
    public SuccessResponseDTO savePreferences(Long userId, PreferencesRequestDTO request) {
        SuccessResponseDTO response = new SuccessResponseDTO();

        if (preferencesRepository.existsByUserId(userId)) {
            throw new CustomException(UserErrorCode.DUPLICATE_USER_ID);
        }

        List<Preferences> preferencesList = new ArrayList<>();

        request.getMoods().forEach(item -> preferencesList.add(new Preferences(userId, 1, item)));
        request.getInstruments().forEach(item -> preferencesList.add(new Preferences(userId, 2, item)));
        request.getComposers().forEach(item -> preferencesList.add(new Preferences(userId, 3, item)));

        preferencesRepository.saveAll(preferencesList);

        response.setMessage("Data 입력에 성공했습니다.");

        return response;
    }

    public void follow(Long from, Long to) {
        if (from == null || from <= 0 || to == null || to <= 0 || from.equals(to)) {
            throw new CustomException(UserErrorCode.INVALID_USER_ID);
        }

        User followerUser = userRepository.findById(from)
                .orElseThrow(() -> new CustomException(UserErrorCode.INVALID_USER_ID));
        User followeeUser = userRepository.findById(to)
                .orElseThrow(() -> new CustomException(UserErrorCode.INVALID_USER_ID));

        FollowersId followersId = new FollowersId(followerUser.getId(), followeeUser.getId());

        Followers followers = Followers.builder()
                .id(followersId)
                .follower(followerUser)
                .followee(followeeUser)
                .build();

        followersRepository.save(followers);

        // 팔로잉/팔로워 수 조회
        int followingCount = followersRepository.countByFollowerIdAndIsActiveTrue(from);
        int followerCount = followersRepository.countByFolloweeIdAndIsActiveTrue(to);

        // 팔로잉하는 사람(from)에 대한 이벤트 발행
        eventPublisher.publishEvent(new FollowEvent(
                from,
                FollowEvent.FOLLOWING,
                followingCount
        ));

        // 팔로우 받는 사람(to)에 대한 이벤트 발행
        eventPublisher.publishEvent(new FollowEvent(
                to,
                FollowEvent.FOLLOWER,
                followerCount
        ));

    }

    public void unfollow(Long from, Long to) {
        if (from == null || from <= 0 || to == null || to <= 0 || from.equals(to)) {
            throw new CustomException(UserErrorCode.INVALID_USER_ID);
        }

        User followerUser = userRepository.findById(from)
                .orElseThrow(() -> new CustomException(UserErrorCode.INVALID_USER_ID));
        User followeeUser = userRepository.findById(to)
                .orElseThrow(() -> new CustomException(UserErrorCode.INVALID_USER_ID));

        FollowersId followersId = new FollowersId(followerUser.getId(), followeeUser.getId());

        Optional<Followers> optionalFollowers = followersRepository.findById(followersId);
        if (optionalFollowers.isEmpty()) {
            return;
        }

        Followers followers = optionalFollowers.get();
        followers.setIsActive(false);
        followersRepository.save(followers);
    }

    public PaginatedUserInfoResponseDTO findMyFollowings(Long userId, Long cursor, Integer page) {
        if (userId == null || userId <= 0) {
            throw new CustomException(UserErrorCode.INVALID_USER_ID);
        }

        if (cursor == null) {
            cursor = 0L;
        }

        if (page == null) {
            page = 10;
        }

        Pageable pageable = PageRequest.of(0, page, Sort.by("u.id").ascending());
        Page<HeaderInfoResponseDTO> followings = followersRepository.findByFollowerIdAndIsActiveTrue(userId, cursor, pageable);
        List<HeaderInfoResponseDTO> followingList = followings.getContent();
        PaginatedUserInfoResponseDTO paginatedUserInfoResponseDTO = new PaginatedUserInfoResponseDTO();

        paginatedUserInfoResponseDTO.setUsers(followingList);
        paginatedUserInfoResponseDTO.setTotalCount(followings.getTotalElements());

        if (followings.isEmpty()) {
            paginatedUserInfoResponseDTO.setMaxId(null);
        } else {
            paginatedUserInfoResponseDTO.setMaxId(followingList.get(followingList.size() - 1).getId());
        }

        return paginatedUserInfoResponseDTO;
    }

    public PaginatedUserInfoResponseDTO findMyFollowers(Long userId, Long cursor, Integer page) {
        if (userId == null || userId <= 0) {
            throw new CustomException(UserErrorCode.INVALID_USER_ID);
        }

        if (cursor == null) {
            cursor = 0L;
        }

        if (page == null) {
            page = 10;
        }

        Pageable pageable = PageRequest.of(0, page, Sort.by("u.id").ascending());
        Page<HeaderInfoResponseDTO> followers = followersRepository.findByFolloweeIdAndIsActiveTrue(userId, cursor, pageable);
        List<HeaderInfoResponseDTO> followerList = followers.getContent();
        PaginatedUserInfoResponseDTO paginatedUserInfoResponseDTO = new PaginatedUserInfoResponseDTO();
        paginatedUserInfoResponseDTO.setUsers(followerList);
        paginatedUserInfoResponseDTO.setTotalCount(followers.getTotalElements());

        if (followerList.isEmpty()) {
            paginatedUserInfoResponseDTO.setMaxId(null);
        } else {
            paginatedUserInfoResponseDTO.setMaxId(followerList.get(followerList.size() - 1).getId());
        }
        return paginatedUserInfoResponseDTO;
    }

    @Transactional
    public ResponseEntity<?> patchProfileUpdate(Long userId, Optional<String> nickname, Optional<String> imagePath) {
        Optional<User> optionalUser = userRepository.findById(userId);

        if (optionalUser.isEmpty()) {
            throw new CustomException(UserErrorCode.INVALID_USER_ID);
        }
        User user = optionalUser.get();

        nickname.ifPresent(user::setNickname);
        imagePath.ifPresent(user::setImgUrl);

        userRepository.save(user);

        return ResponseEntity.ok(Collections.singletonMap("message", "Profile updated successfully"));
    }
}