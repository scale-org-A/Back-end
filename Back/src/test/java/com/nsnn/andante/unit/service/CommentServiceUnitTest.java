package com.nsnn.andante.unit.service;

import com.nsnn.andante.common.exception.CustomException;
import com.nsnn.andante.post.dto.CommentCreateRequestDTO;
import com.nsnn.andante.post.dto.CommentDTO;
import com.nsnn.andante.post.dto.CommentDetailDTO;
import com.nsnn.andante.post.dto.CommentResponseDTO;
import com.nsnn.andante.post.entity.Comment;
import com.nsnn.andante.post.entity.Post;
import com.nsnn.andante.post.entity.PostUser;
import com.nsnn.andante.post.exception.PostErrorCode;
import com.nsnn.andante.post.repository.CommentRepository;
import com.nsnn.andante.post.repository.PostRepository;
import com.nsnn.andante.post.repository.PostUserRepository;
import com.nsnn.andante.post.repository.UserCommentLikeRepository;
import com.nsnn.andante.post.service.CommentService;
import com.nsnn.andante.post.util.CommentMapper;
import com.nsnn.andante.user.exception.UserErrorCode;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

// TODO CommentService 단위 테스트 작성
@ExtendWith(MockitoExtension.class)
class CommentServiceUnitTest {

    @Mock
    private CommentRepository commentRepository;
    @Mock
    private PostRepository postRepository;
    @Mock
    private PostUserRepository postUserRepository;
    @Mock
    private UserCommentLikeRepository userCommentLikeRepository;
    @Mock
    private CommentMapper commentMapper;

    @InjectMocks
    private CommentService commentService;

    @Nested
    @DisplayName("댓글 작성")
    class CreateComment {
        @Nested
        @DisplayName("성공")
        class Success {
            @Test
            @DisplayName("유효한 요청으로 댓글 작성 성공")
            void createCommentSuccess() {
                // given
                Long postId = 1L;
                Long userId = 1L;
                String content = "test comment";

                Post post = mock(Post.class);
                PostUser user = mock(PostUser.class);
                Comment comment = mock(Comment.class);
                CommentCreateRequestDTO requestDTO = new CommentCreateRequestDTO(content, null);
                CommentResponseDTO responseDTO = mock(CommentResponseDTO.class);

                when(postRepository.findById(postId)).thenReturn(Optional.of(post));
                when(postUserRepository.findById(userId)).thenReturn(Optional.of(user));
                when(commentMapper.toCommentEntity(user, post, content)).thenReturn(comment);
                when(commentRepository.save(comment)).thenReturn(comment);
                when(commentMapper.toCommentResponseDTO(comment)).thenReturn(responseDTO);

                // when
                CommentResponseDTO result = commentService.createComment(postId, userId, requestDTO);

                // then
                assertAll(
                        () -> assertThat(result).isNotNull(),
                        () -> verify(postRepository).findById(postId),
                        () -> verify(postUserRepository).findById(userId),
                        () -> verify(commentRepository).save(comment)
                );
            }
        }

        @Nested
        @DisplayName("실패")
        class Failure {
            @Test
            @DisplayName("존재하지 않는 게시글에 댓글 작성 시 예외 발생")
            void throwExceptionWhenPostNotFound() {
                // given
                Long postId = 1L;
                Long userId = 1L;
                CommentCreateRequestDTO requestDTO = new CommentCreateRequestDTO("test", null);

                when(postRepository.findById(postId)).thenReturn(Optional.empty());

                // when & then
                CustomException exception = assertThrows(CustomException.class, () ->
                        commentService.createComment(postId, userId, requestDTO));
                assertThat(exception.getErrorCode())
                        .isEqualTo(PostErrorCode.POST_NOT_FOUND);
            }

            @Test
            @DisplayName("존재하지 않는 사용자가 댓글 작성 시 예외 발생")
            void throwExceptionWhenUserNotFound() {
                // given
                Long postId = 1L;
                Long userId = 1L;
                CommentCreateRequestDTO requestDTO = new CommentCreateRequestDTO("test", null);
                Post post = mock(Post.class);

                when(postRepository.findById(postId)).thenReturn(Optional.of(post));
                when(postUserRepository.findById(userId)).thenReturn(Optional.empty());

                // when & then
                CustomException exception = assertThrows(CustomException.class, () ->
                        commentService.createComment(postId, userId, requestDTO));
                assertThat(exception.getErrorCode())
                        .isEqualTo(UserErrorCode.USER_NOT_FOUND);
            }

            @Test
            @DisplayName("빈 내용의 댓글 작성 시 예외 발생")
            void throwExceptionWhenContentEmpty() {
                // given
                Long postId = 1L;
                Long userId = 1L;
                CommentCreateRequestDTO requestDTO = new CommentCreateRequestDTO("", null);

                when(postRepository.findById(anyLong()))
                        .thenReturn(Optional.of(new Post()));
                when(postUserRepository.findById(anyLong()))
                        .thenReturn(Optional.of(new PostUser()));

                // when & then
                CustomException exception = assertThrows(CustomException.class, () ->
                        commentService.createComment(postId, userId, requestDTO));
                assertThat(exception.getErrorCode())
                        .isEqualTo(PostErrorCode.INVALID_COMMENT_DATA);
            }

            @Test
            @DisplayName("null 내용의 댓글 작성 시 예외 발생")
            void throwExceptionWhenContentNull() {
                // given
                Long postId = 1L;
                Long userId = 1L;
                CommentCreateRequestDTO requestDTO = new CommentCreateRequestDTO(null, null);

                when(postRepository.findById(anyLong()))
                        .thenReturn(Optional.of(new Post()));
                when(postUserRepository.findById(anyLong()))
                        .thenReturn(Optional.of(new PostUser()));

                // when & then
                CustomException customException = assertThrows(CustomException.class, () ->
                        commentService.createComment(postId, userId, requestDTO));
                assertThat(customException.getErrorCode())
                        .isEqualTo(PostErrorCode.INVALID_COMMENT_DATA);
            }
        }
    }

    @Nested
    @DisplayName("댓글 삭제")
    class DeleteComment {
        @Nested
        @DisplayName("성공")
        class Success {
            @Test
            @DisplayName("자신의 댓글 삭제 성공")
            void deleteCommentSuccess() {
                // given
                Long commentId = 1L;
                Long userId = 1L;

                Comment comment = mock(Comment.class);
                PostUser user = mock(PostUser.class);
                when(user.getId()).thenReturn(userId);
                when(comment.getUser()).thenReturn(user);
                when(commentRepository.findById(commentId)).thenReturn(Optional.of(comment));

                // when
                commentService.deleteComment(commentId, userId);

                // then
                verify(commentRepository).delete(comment);
            }
        }

        @Nested
        @DisplayName("실패")
        class Failure {
            @Test
            @DisplayName("존재하지 않는 댓글 삭제 시 예외 발생")
            void throwExceptionWhenCommentNotFound() {
                // given
                Long commentId = 1L;
                Long userId = 1L;

                when(commentRepository.findById(commentId)).thenReturn(Optional.empty());

                // when & then
                CustomException customException = assertThrows(CustomException.class, () ->
                        commentService.deleteComment(commentId, userId));
                assertThat(customException.getErrorCode())
                        .isEqualTo(PostErrorCode.COMMENT_NOT_FOUND);
            }

            @Test
            @DisplayName("타인의 댓글 삭제 시 예외 발생")
            void throwExceptionWhenUnauthorized() {
                // given
                Long commentId = 1L;
                Long userId = 1L;

                Comment comment = mock(Comment.class);
                PostUser user = mock(PostUser.class);
                when(commentRepository.findById(commentId)).thenReturn(Optional.of(comment));
                when(comment.getUser()).thenReturn(user);

                // when & then
                CustomException customException = assertThrows(CustomException.class, () ->
                        commentService.deleteComment(commentId, userId));
                assertThat(customException.getErrorCode())
                        .isEqualTo(UserErrorCode.USER_UNAUTHORIZED);
            }
        }
    }

    @Nested
    @DisplayName("댓글 목록 조회")
    class GetAllComments {
        @Test
        @DisplayName("게시글의 모든 댓글 조회 성공")
        void getAllCommentsSuccess() {
            // given
            Long postId = 1L;
            Long userId = 1L;

            Post post = mock(Post.class);
            PostUser user = mock(PostUser.class);
            List<Comment> comments = List.of(mock(Comment.class));
            List<CommentDTO> commentDTOs = List.of(mock(CommentDTO.class));
            CommentDetailDTO detailDTO = mock(CommentDetailDTO.class);

            when(postRepository.findById(postId)).thenReturn(Optional.of(post));
            when(postUserRepository.findById(userId)).thenReturn(Optional.of(user));
            when(commentRepository.findByPostId(postId)).thenReturn(comments);
            when(userCommentLikeRepository.countByCommentIdAndIsLikedTrue(any())).thenReturn(0);
            when(userCommentLikeRepository.existsById(any())).thenReturn(false);
            when(commentMapper.toCommentDTO(any(), anyInt(), anyBoolean())).thenReturn(commentDTOs.get(0));
            when(commentMapper.toCommentDetailDTO(post, commentDTOs, user)).thenReturn(detailDTO);

            // when
            CommentDetailDTO result = commentService.getAllComments(postId, userId);

            // then
            assertAll(
                    () -> assertThat(result).isNotNull(),
                    () -> verify(postRepository).findById(postId),
                    () -> verify(postUserRepository).findById(userId),
                    () -> verify(commentRepository).findByPostId(postId)
            );
        }

        @Test
        @DisplayName("댓글이 없는 게시글의 댓글 목록 조회 성공")
        void getAllCommentsWhenNoComments() {
            // given
            Long postId = 1L;
            Long userId = 1L;

            Post post = mock(Post.class);
            PostUser user = mock(PostUser.class);
            List<Comment> emptyComments = new ArrayList<>();
            CommentDetailDTO detailDTO = mock(CommentDetailDTO.class);

            when(postRepository.findById(postId)).thenReturn(Optional.of(post));
            when(postUserRepository.findById(userId)).thenReturn(Optional.of(user));
            when(commentRepository.findByPostId(postId)).thenReturn(emptyComments);
            when(commentMapper.toCommentDetailDTO(eq(post), anyList(), eq(user))).thenReturn(detailDTO);

            // when
            CommentDetailDTO result = commentService.getAllComments(postId, userId);

            // then
            assertAll(
                    () -> assertThat(result).isNotNull(),
                    () -> verify(commentRepository).findByPostId(postId),
                    () -> verify(commentMapper).toCommentDetailDTO(eq(post), argThat(List::isEmpty), eq(user))
            );
        }

        @Test
        @DisplayName("여러 개의 댓글이 있는 게시글의 댓글 목록 조회 성공")
        void getAllCommentsWithMultipleComments() {
            // given
            Long postId = 1L;
            Long userId = 1L;

            Post post = mock(Post.class);
            PostUser user = mock(PostUser.class);
            List<Comment> comments = List.of(
                    mock(Comment.class),
                    mock(Comment.class),
                    mock(Comment.class)
            );
            CommentDTO commentDTO = mock(CommentDTO.class);
            CommentDetailDTO detailDTO = mock(CommentDetailDTO.class);

            when(postRepository.findById(postId)).thenReturn(Optional.of(post));
            when(postUserRepository.findById(userId)).thenReturn(Optional.of(user));
            when(commentRepository.findByPostId(postId)).thenReturn(comments);
            when(userCommentLikeRepository.countByCommentIdAndIsLikedTrue(any())).thenReturn(1);
            when(userCommentLikeRepository.existsById(any())).thenReturn(true);
            when(commentMapper.toCommentDTO(any(), anyInt(), anyBoolean())).thenReturn(commentDTO);
            when(commentMapper.toCommentDetailDTO(any(), anyList(), any())).thenReturn(detailDTO);

            // when
            CommentDetailDTO result = commentService.getAllComments(postId, userId);

            // then
            assertAll(
                    () -> assertThat(result).isNotNull(),
                    () -> verify(commentRepository).findByPostId(postId),
                    () -> verify(commentMapper, times(3)).toCommentDTO(any(), anyInt(), anyBoolean()),
                    () -> verify(userCommentLikeRepository, times(3)).countByCommentIdAndIsLikedTrue(any()),
                    () -> verify(userCommentLikeRepository, times(3)).existsById(any())
            );
        }

        @Test
        @DisplayName("존재하지 않는 게시글의 댓글 조회 시 예외 발생")
        void throwExceptionWhenPostNotFoundForGetAll() {
            // given
            Long postId = 1L;
            Long userId = 1L;

            when(postRepository.findById(postId)).thenReturn(Optional.empty());

            // when & then
            CustomException customException = assertThrows(CustomException.class, () ->
                    commentService.getAllComments(postId, userId));
            assertThat(customException.getErrorCode())
                    .isEqualTo(PostErrorCode.POST_NOT_FOUND);
        }

        @Test
        @DisplayName("존재하지 않는 사용자의 댓글 목록 조회 시 예외 발생")
        void throwExceptionWhenUserNotFoundForGetAll() {
            // given
            Long postId = 1L;
            Long userId = 1L;

            Post post = mock(Post.class);
            when(postRepository.findById(postId)).thenReturn(Optional.of(post));
            when(postUserRepository.findById(userId)).thenReturn(Optional.empty());

            // when & then
            CustomException customException = assertThrows(CustomException.class, () ->
                    commentService.getAllComments(postId, userId));
            assertThat(customException.getErrorCode())
                    .isEqualTo(UserErrorCode.USER_NOT_FOUND);
        }
    }
}
