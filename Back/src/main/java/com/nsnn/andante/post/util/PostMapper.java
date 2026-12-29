package com.nsnn.andante.post.util;

import com.nsnn.andante.challenge.dto.MoodDTO;
import com.nsnn.andante.challenge.entity.Instrument;
import com.nsnn.andante.challenge.entity.Mood;
import com.nsnn.andante.challenge.entity.Record;
import com.nsnn.andante.challenge.entity.Song;
import com.nsnn.andante.post.dto.*;
import com.nsnn.andante.post.entity.Post;
import com.nsnn.andante.post.entity.UserPostLike;
import com.nsnn.andante.post.entity.UserPostLikeId;
import com.nsnn.andante.post.entity.PostUser;
import com.nsnn.andante.user.entity.Preference;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Component
public class PostMapper {

    public Post toChallengePostEntity(PostCreateRequestDTO requestDTO, PostUser user, Record record, Song song, Instrument instrument) {
        return Post.builder()
                .user(user)
                .record(record)
                .song(song)
                .instrument(instrument)
                .similarity(requestDTO.getSimilarity())
                .videoUrl(requestDTO.getVideoUrl())
                .content(requestDTO.getContent())
                .visibility(requestDTO.isVisibility())
                .build();
    }

    public Post toNormalPostEntity(PostCreateRequestDTO requestDTO, PostUser user) {
        return Post.builder()
                .user(user)
                .similarity(requestDTO.getSimilarity())
                .videoUrl(requestDTO.getVideoUrl())
                .content(requestDTO.getContent())
                .visibility(requestDTO.isVisibility())
                .build();
    }

    public UserPostLike toUserPostLike(UserPostLikeId id,  Post post, PostUser user) {
        UserPostLike userPostLike = new UserPostLike();
        userPostLike.setId(id);
        userPostLike.setPost(post);
        userPostLike.setUser(user);
        return userPostLike;
    }

    public PostDetailResponseDTO toPostDetailResponseDTO(Post post, boolean isLiked, boolean isFollowing, Float mySimilarity, Integer commentsCount, String title, String composer, String songImageUrl, PostUser currentUser) {
        String currentUserImgUrl = (currentUser != null) ? currentUser.getImgUrl() : null;
        String currentUserNickname = (currentUser != null) ? currentUser.getNickname() : null;

        return new PostDetailResponseDTO(
                post.getId(),
                post.isVisibility(),
                post.getUser().getId(),
                post.getUser().getNickname(),
                post.getUser().getImgUrl(),
                title,
                composer,
                post.getVideoUrl(),
                post.getPosterUrl(),
                post.getContent(),
                post.getSimilarity(),
                post.getLikes(),
                post.getCreatedAt(),
                commentsCount,
                isLiked,
                isFollowing,
                mySimilarity,
                currentUserImgUrl,
                currentUserNickname,
                toPostDetailSongDTO(post, songImageUrl)
        );
    }

    public PostDetailSongDTO toPostDetailSongDTO(Post post, String imageUrl) {
        if (post.getSong() == null) return null;

        List<MoodDTO> moodDTOs = new ArrayList<>();
        if (post.getSong().getMoods() != null) {
            for (Mood mood : post.getSong().getMoods()) {
                MoodDTO moodDTO = new MoodDTO();
                moodDTO.setMoodId(mood.getId());
                moodDTO.setType(mood.getType());
                moodDTOs.add(moodDTO);
            }
        }

        return PostDetailSongDTO.builder()
                .songId(post.getSong().getId())
                .composer(post.getSong().getComposer() != null ? post.getSong().getComposer().getName() : null)
                .title(post.getSong().getTitle())
                .runtime(post.getSong().getRuntime())
                .level(post.getSong().getLevel())
                .moods(moodDTOs)
                .imageUrl(imageUrl)
                .build();
    }

    public PostDTO toPostDTO(Post post, boolean isFollowing, boolean isLiked) {
        Set<Integer> moodIdSet = new HashSet<>();
        if (post.getSong() != null && post.getSong().getMoods() != null) {
            List<Mood> moods = post.getSong().getMoods();

            for (Mood mood : moods) {
                if (mood != null) {
                    moodIdSet.add(mood.getId());
                }
            }
        }

        return PostDTO.builder()
                .postId(post.getId())
                .postUserId(post.getUser().getId())
                .nickname(post.getUser().getNickname())
                .profileImage(post.getUser().getImgUrl())
                .title(post.getSong() != null ? post.getSong().getTitle() : null)
                .composerId(post.getSong() != null && post.getSong().getComposer() != null
                        ? post.getSong().getComposer().getId() : null)
                .composerName(post.getSong() != null && post.getSong().getComposer() != null
                        ? post.getSong().getComposer().getName() : null)
                .videoUrl(post.getVideoUrl())
                .posterUrl(post.getPosterUrl())
                .content(post.getContent())
                .similarity(post.getSimilarity())
                .likes(post.getLikes())
                .commentsCount(post.getComments() != null ? post.getComments().size() : 0)
                .moodIds(moodIdSet)
                .instrumentId(post.getInstrument() != null ? post.getInstrument().getId() : null)
                .instrumentName(post.getInstrument() != null ? post.getInstrument().getName() : null)
                .isLiked(isLiked)
                .isFollowing(isFollowing)
                .createdAt(post.getCreatedAt())
                .build();
    }

    public PostResponseDTO toPostResponseDTO(Post post) {
        return PostResponseDTO.builder()
                .postId(post.getId())
                .likes(post.getLikes())
                .commentsCount(post.getComments() != null ? (long) post.getComments().size() : 0L)
                .posterUrl(post.getPosterUrl())
                .build();
    }

    public static PreferenceDTO toPreferenceDTO(Preference preference) {
        return PreferenceDTO.builder()
                .preferenceTypeId(preference.getPreferenceType().getId())
                .itemId(preference.getItemId())
                .score(preference.getScore())
                .build();
    }
}
