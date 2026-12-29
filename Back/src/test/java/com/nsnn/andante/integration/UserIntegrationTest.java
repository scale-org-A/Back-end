package com.nsnn.andante.integration;

import com.nsnn.andante.util.BaseIntegrationTest;
import com.nsnn.andante.util.IntegrationTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;

//TODO: 유저 관련 통합 테스트 작성
@IntegrationTest
class UserIntegrationTest extends BaseIntegrationTest {
    @Nested
    @DisplayName("본인 프로필 조회")
    class GetMyProfile{
        @Nested
        @DisplayName("성공")
        class Success{

        }

        @Nested
        @DisplayName("실패")
        class Failure{

        }
    }

    @Nested
    @DisplayName("타 유저 프로필 조회")
    class GetProfile{
        @Nested
        @DisplayName("성공")
        class Success{

        }

        @Nested
        @DisplayName("실패")
        class Failure{

        }
    }

    @Nested
    @DisplayName("좋아요한 게시글 목록 조회")
    class GetLikedPosts{
        @Nested
        @DisplayName("성공")
        class Success{

        }

        @Nested
        @DisplayName("실패")
        class Failure{

        }
    }

    @Nested
    @DisplayName("보유 중인 뱃지 목록 조회")
    class GetBadges{
        @Nested
        @DisplayName("성공")
        class Success{

        }

        @Nested
        @DisplayName("실패")
        class Failure{

        }
    }

    @Nested
    @DisplayName("뱃지 획득 내역 조회")
    class GetRewardsBadges{
        @Nested
        @DisplayName("성공")
        class Success{

        }

        @Nested
        @DisplayName("실패")
        class Failure{

        }
    }

    @Nested
    @DisplayName("경험치 획득 내역 조회")
    class GetRewardsExps{
        @Nested
        @DisplayName("성공")
        class Success{

        }

        @Nested
        @DisplayName("실패")
        class Failure{

        }
    }

    @Nested
    @DisplayName("프로필 변경")
    class GpdateProfile{
        @Nested
        @DisplayName("성공")
        class Success{

        }

        @Nested
        @DisplayName("실패")
        class Failure{

        }
    }

}
