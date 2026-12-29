package com.nsnn.andante.integration;

import com.nsnn.andante.util.BaseIntegrationTest;
import com.nsnn.andante.util.IntegrationTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;

//TODO: 게시글 관련 통합 테스트 작성
@IntegrationTest
class PostIntegrationTest extends BaseIntegrationTest {
    @Nested
    @DisplayName("게시글 작성")
    class CreatePost{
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
    @DisplayName("게시글 수정")
    class UpdatePost{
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
    @DisplayName("게시글 삭제")
    class DeletePost{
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
    @DisplayName("게시글 상세 조회")
    class GetPostDetail{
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
    @DisplayName("게시글 좋아요")
    class LikePost{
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
    @DisplayName("댓글 작성")
    class CreateComment{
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
    @DisplayName("댓글 삭제")
    class DeleteComment{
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
