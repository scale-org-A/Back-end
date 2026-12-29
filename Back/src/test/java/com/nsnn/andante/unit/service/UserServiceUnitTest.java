package com.nsnn.andante.unit.service;

import com.nsnn.andante.post.service.moduleService.StreakService;
import com.nsnn.andante.user.service.UserService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

// TODO: UserService 단위 테스트 작성
@ExtendWith(MockitoExtension.class)
public class UserServiceUnitTest {
    @InjectMocks
    UserService userService;

    @Nested
    @DisplayName("좋아요한 게시글 조회")
    class GetLikedPosts {
        @Nested
        @DisplayName("성공")
        class Success {

        }

        @Nested
        @DisplayName("실패")
        class Failure {

        }
    }

    @Nested
    @DisplayName("경험치 획득 내역 조회")
    class GetExp {
        @Nested
        @DisplayName("성공")
        class Success {

        }

        @Nested
        @DisplayName("실패")
        class Failure {

        }
    }

    @Nested
    @DisplayName("뱃지 획득 내역 조회")
    class GetRewardBadge {
        @Nested
        @DisplayName("성공")
        class Success {

        }

        @Nested
        @DisplayName("실패")
        class Failure {

        }
    }

    @Nested
    @DisplayName("유저의 보유 뱃지 조회")
    class GetBadges {
        @Nested
        @DisplayName("성공")
        class Success {

        }

        @Nested
        @DisplayName("실패")
        class Failure {

        }
    }

    @Nested
    @DisplayName("유저 프로필 조회")
    class GetUserProfile {
        @Nested
        @DisplayName("성공")
        class Success {

        }

        @Nested
        @DisplayName("실패")
        class Failure {

        }
    }
}
