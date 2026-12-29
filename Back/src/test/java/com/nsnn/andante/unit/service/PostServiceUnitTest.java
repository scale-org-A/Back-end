package com.nsnn.andante.unit.service;

import com.nsnn.andante.challenge.entity.Instrument;
import com.nsnn.andante.challenge.entity.Record;
import com.nsnn.andante.challenge.entity.Song;
import com.nsnn.andante.challenge.repository.InstrumentRepository;
import com.nsnn.andante.challenge.repository.RecordRepository;
import com.nsnn.andante.challenge.repository.SongRepository;
import com.nsnn.andante.common.exception.CustomException;
import com.nsnn.andante.post.dto.PostCreateRequestDTO;
import com.nsnn.andante.post.dto.PostCreateResponseDTO;
import com.nsnn.andante.post.dto.PostUpdateRequestDTO;
import com.nsnn.andante.post.entity.Post;
import com.nsnn.andante.post.entity.PostUser;
import com.nsnn.andante.post.exception.PostErrorCode;
import com.nsnn.andante.post.repository.PostRepository;
import com.nsnn.andante.post.repository.PostUserRepository;
import com.nsnn.andante.post.service.PostService;
import com.nsnn.andante.post.service.moduleService.PostBadgeService;
import com.nsnn.andante.post.service.moduleService.PostExpService;
import com.nsnn.andante.post.service.moduleService.StreakService;
import com.nsnn.andante.post.util.PostMapper;
import com.nsnn.andante.user.exception.UserErrorCode;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class PostServiceUnitTest {
    @Mock
    private PostRepository postRepository;
    @Mock
    private PostUserRepository postUserRepository;
    @Mock
    private RecordRepository recordRepository;
    @Mock
    private SongRepository songRepository;
    @Mock
    private InstrumentRepository instrumentRepository;
    @Mock
    private PostMapper postMapper;
    @Mock
    private PostExpService postExpService;
    @Mock
    private PostBadgeService postBadgeService;
    @Mock
    private StreakService streakService;

    @InjectMocks
    PostService postService;

    @Nested
    @DisplayName("게시글 작성")
    class CreatePost {
        @Nested
        @DisplayName("성공")
        class Success {
            @Test
            @DisplayName("일반 게시글 작성 성공")
            void createNormalPost() {
                // given
                Long userId = 1L;
                PostCreateRequestDTO requestDTO = new PostCreateRequestDTO();
                requestDTO.setVideoUrl("video.url");
                requestDTO.setPosterUrl("test");
                requestDTO.setContent("test");
                requestDTO.setVisibility(false);

                PostUser user = new PostUser();
                Post post = new Post();
                post.setId(1L);

                when(postUserRepository.findById(userId)).thenReturn(Optional.of(user));
                when(recordRepository.findById(any())).thenReturn(Optional.empty());
                when(songRepository.findById(any())).thenReturn(Optional.empty());
                when(instrumentRepository.findById(any())).thenReturn(Optional.empty());

                when(postMapper.toChallengePostEntity(eq(requestDTO), eq(user), any(), any(), any())).thenReturn(post);
                when(postRepository.save(any(Post.class))).thenReturn(post);
                when(postExpService.calculatePostExp(anyLong(), any(Post.class))).thenReturn(100);
                when(postBadgeService.calculatePostBadges(any(Post.class))).thenReturn(List.of(1, 2));

                // when
                PostCreateResponseDTO response = postService.createPost(userId, requestDTO);

                // then
                assertAll(
                        () -> assertThat(response.getPostId()).isEqualTo(1L),
                        () -> assertThat(response.getExp()).isEqualTo(100),
                        () -> assertThat(response.getBadges()).containsExactly(1, 2),
                        () -> verify(postRepository).save(any(Post.class)),
                        () -> verify(streakService).createStreak(userId, "upload"),
                        () -> verify(postExpService).calculatePostExp(userId, post),
                        () -> verify(postBadgeService).calculatePostBadges(post)
                );
            }

            @Test
            @DisplayName("챌린지 게시글 작성 성공")
            void createChallengePost() {
                // given
                Long userId = 1L;
                PostCreateRequestDTO requestDTO = new PostCreateRequestDTO();
                requestDTO.setVideoUrl("video.url");
                requestDTO.setPosterUrl("test");
                requestDTO.setContent("test");
                requestDTO.setVisibility(false);

                requestDTO.setInstrumentId(1);
                requestDTO.setRecordId(1L);
                requestDTO.setSimilarity(1f);
                requestDTO.setSongId(1);

                PostUser user = new PostUser();
                Post post = new Post();
                post.setId(1L);
                Record record = new Record();
                Song song = new Song();
                Instrument instrument = new Instrument();

                when(postUserRepository.findById(userId)).thenReturn(Optional.of(user));
                when(recordRepository.findById(any())).thenReturn(Optional.of(record));
                when(songRepository.findById(any())).thenReturn(Optional.of(song));
                when(instrumentRepository.findById(any())).thenReturn(Optional.of(instrument));

                when(postMapper.toChallengePostEntity(eq(requestDTO), eq(user), any(), any(), any())).thenReturn(post);
                when(postRepository.save(any(Post.class))).thenReturn(post);
                when(postExpService.calculatePostExp(anyLong(), any(Post.class))).thenReturn(100);
                when(postBadgeService.calculatePostBadges(any(Post.class))).thenReturn(List.of(1, 2));

                // when
                PostCreateResponseDTO response = postService.createPost(userId, requestDTO);

                // then
                assertAll(
                        () -> assertThat(response.getPostId()).isEqualTo(1L),
                        () -> assertThat(response.getExp()).isEqualTo(100),
                        () -> assertThat(response.getBadges()).containsExactly(1, 2),
                        () -> verify(postRepository).save(any(Post.class)),
                        () -> verify(streakService).createStreak(userId, "challenge"),
                        () -> verify(postExpService).calculatePostExp(userId, post),
                        () -> verify(postBadgeService).calculatePostBadges(post)
                );
            }
        }

        @Nested
        @DisplayName("실패")
        class Failure {
            @Test
            @DisplayName("비디오 URL이 없는 경우")
            void noVideoUrl() {
                // given
                Long userId = 1L;
                PostCreateRequestDTO requestDTO = new PostCreateRequestDTO();
                requestDTO.setVideoUrl(null);
                requestDTO.setPosterUrl("test");
                requestDTO.setContent("test");

                // when & then
                CustomException exception = assertThrows(CustomException.class,
                        () -> postService.createPost(userId, requestDTO));
                assertThat(exception.getErrorCode()).isEqualTo(PostErrorCode.INVALID_POST_DATA);
            }

            @Test
            @DisplayName("썸네일 URL이 없는 경우")
            void noPosterUrl() {
                // given
                Long userId = 1L;
                PostCreateRequestDTO requestDTO = new PostCreateRequestDTO();
                requestDTO.setVideoUrl("test");
                requestDTO.setPosterUrl(null);
                requestDTO.setContent("test");

                // when & then
                CustomException exception = assertThrows(CustomException.class,
                        () -> postService.createPost(userId, requestDTO));
                assertThat(exception.getErrorCode()).isEqualTo(PostErrorCode.INVALID_POST_DATA);
            }

            @Test
            @DisplayName("내용이 없는 경우")
            void noContent() {
                // given
                Long userId = 1L;
                PostCreateRequestDTO requestDTO = new PostCreateRequestDTO();
                requestDTO.setVideoUrl("test");
                requestDTO.setPosterUrl("test");
                requestDTO.setContent(null);

                // when & then
                CustomException exception = assertThrows(CustomException.class,
                        () -> postService.createPost(userId, requestDTO));
                assertThat(exception.getErrorCode()).isEqualTo(PostErrorCode.INVALID_POST_DATA);
            }

            @Test
            @DisplayName("존재하지 않는 사용자")
            void invalidUser() {
                // given
                Long userId = 1L;
                PostCreateRequestDTO requestDTO = new PostCreateRequestDTO();
                requestDTO.setVideoUrl("test");
                requestDTO.setPosterUrl("test");
                requestDTO.setContent("test");
                requestDTO.setSongId(1);
                requestDTO.setRecordId(1L);
                requestDTO.setInstrumentId(1);
                requestDTO.setSimilarity(1f);

                when(postUserRepository.findById(userId)).thenReturn(Optional.empty());

                // when & then
                CustomException exception = assertThrows(CustomException.class,
                        () -> postService.createPost(userId, requestDTO));

                assertThat(exception.getErrorCode()).isEqualTo(UserErrorCode.USER_NOT_FOUND);
            }

            @Test
            @DisplayName("잘못된 챌린지 데이터 조합")
            void invalidChallengeData() {
                // given
                Long userId = 1L;
                PostCreateRequestDTO requestDTO = new PostCreateRequestDTO();
                requestDTO.setVideoUrl("video.url");
                requestDTO.setPosterUrl("video.url");
                requestDTO.setContent("test");
                requestDTO.setRecordId(1L);

                PostUser user = new PostUser();
                Record record = new Record();

                // when & then
                CustomException exception = assertThrows(CustomException.class,
                        () -> postService.createPost(userId, requestDTO));

                assertThat(exception.getErrorCode()).isEqualTo(PostErrorCode.INVALID_POST_COMBINATION);
            }
        }
    }

    @Nested
    @DisplayName("게시글 수정")
    class UpdatePost {
        @Nested
        @DisplayName("성공")
        class Success {
            @Test
            @DisplayName("게시글 수정 성공")
            void updatePostSuccess() {
                // given
                Long postId = 1L;
                Long userId = 1L;
                PostUpdateRequestDTO requestDTO = PostUpdateRequestDTO
                        .builder()
                        .content("updated content")
                        .build();

                Post post = new Post();
                post.setId(postId);
                PostUser user = new PostUser();
                user.setId(userId);
                post.setUser(user);

                when(postRepository.findById(postId)).thenReturn(Optional.of(post));

                // when
                postService.updatePost(postId, userId, requestDTO);

                // then
                assertThat(post.getContent()).isEqualTo("updated content");
            }
        }

        @Nested
        @DisplayName("실패")
        class Failure {
            @Test
            @DisplayName("내용이 없는 경우")
            void noContent() {
                Long postId = 1L;
                Long userId = 1L;
                PostUpdateRequestDTO requestDTO = PostUpdateRequestDTO
                        .builder()
                        .build();

                CustomException customException = assertThrows(CustomException.class, () -> postService
                        .updatePost(postId, userId, requestDTO));
                assertThat(customException.getErrorCode())
                        .isEqualTo(PostErrorCode.INVALID_POST_DATA);
            }

            @Test
            @DisplayName("존재하지 않는 게시글")
            void postNotFound() {
                // given
                Long postId = 999L;
                Long userId = 1L;
                PostUpdateRequestDTO requestDTO = PostUpdateRequestDTO
                        .builder()
                        .content("ㅇㅇ")
                        .build();

                when(postRepository.findById(postId)).thenReturn(Optional.empty());

                // when & then
                CustomException exception = assertThrows(CustomException.class,
                        () -> postService.updatePost(postId, userId, requestDTO));

                assertThat(exception.getErrorCode())
                        .isEqualTo(PostErrorCode.POST_NOT_FOUND);
            }

            @Test
            @DisplayName("권한 없는 사용자")
            void unauthorizedUser() {
                // given
                Long postId = 1L;
                Long userId = 2L;
                PostUpdateRequestDTO requestDTO = PostUpdateRequestDTO
                        .builder()
                        .content("ㅇㅇ")
                        .build();

                Post post = new Post();
                PostUser user = new PostUser();
                user.setId(1L);
                post.setUser(user);

                when(postRepository.findById(postId)).thenReturn(Optional.of(post));

                // when & then
                CustomException exception = assertThrows(CustomException.class,
                        () -> postService.updatePost(postId, userId, requestDTO));

                assertThat(exception.getErrorCode())
                        .isEqualTo(UserErrorCode.USER_UNAUTHORIZED);
            }
        }
    }

    @Nested
    @DisplayName("게시글 삭제")
    class DeletePost {
        @Nested
        @DisplayName("성공")
        class Success {
            @Test
            @DisplayName("게시글 삭제 성공")
            void deletePostSuccess() {
                // given
                Long postId = 1L;
                Long userId = 1L;

                Post post = new Post();
                PostUser user = new PostUser();
                user.setId(userId);
                post.setUser(user);

                when(postRepository.findById(postId)).thenReturn(Optional.of(post));

                // when
                postService.deletePost(postId, userId);

                // then
                verify(postRepository).delete(post);
            }
        }

        @Nested
        @DisplayName("실패")
        class Failure {
            @Test
            @DisplayName("존재하지 않는 게시글")
            void postNotFound() {
                // given
                Long postId = 999L;
                Long userId = 1L;

                when(postRepository.findById(postId)).thenReturn(Optional.empty());

                // when & then
                CustomException exception = assertThrows(CustomException.class,
                        () -> postService.deletePost(postId, userId));

                assertThat(exception.getErrorCode()).isEqualTo(PostErrorCode.POST_NOT_FOUND);
            }

            @Test
            @DisplayName("권한 없는 사용자")
            void unauthorizedUser() {
                // given
                Long postId = 1L;
                Long userId = 2L;

                Post post = new Post();
                PostUser user = new PostUser();
                user.setId(1L);
                post.setUser(user);

                when(postRepository.findById(postId)).thenReturn(Optional.of(post));

                // when & then
                CustomException exception = assertThrows(CustomException.class,
                        () -> postService.deletePost(postId, userId));

                assertThat(exception.getErrorCode()).isEqualTo(UserErrorCode.USER_UNAUTHORIZED);
            }
        }
    }
}
