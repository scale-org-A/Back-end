package com.nsnn.andante.challenge.util;

import com.nsnn.andante.badge.util.BadgeMapper;
import com.nsnn.andante.challenge.dto.ChallengeDetailResponseDTO;
import com.nsnn.andante.challenge.dto.ChallengeResponseDTO;
import com.nsnn.andante.challenge.dto.PopularChallengeDTO;
import com.nsnn.andante.challenge.entity.Challenge;
import com.nsnn.andante.challenge.entity.ChallengeWithChallengers;
import org.springframework.stereotype.Component;

@Component
public class ChallengeMapper {

    private final SongMapper songMapper;
    private final BadgeMapper badgeMapper;
    private final RecordMapper recordMapper;

    public ChallengeMapper(SongMapper songMapper, BadgeMapper badgeMapper, RecordMapper recordMapper) {
        this.songMapper = songMapper;
        this.badgeMapper = badgeMapper;
        this.recordMapper = recordMapper;
    }

    public ChallengeResponseDTO toDto(Challenge challenge) {
        ChallengeResponseDTO dto = new ChallengeResponseDTO();

        dto.setChallengeId(challenge.getId());
        dto.setChallengeTitle(challenge.getTitle());
        dto.setSong(songMapper.toDto(challenge.getSong()));
        dto.setLikes(challenge.getLikes());
        dto.setChallengeImgUrl(challenge.getImgUrl());

        return dto;
    }

    public PopularChallengeDTO toPopularDto(ChallengeWithChallengers challengeWithChallengers) {
        if (challengeWithChallengers == null || challengeWithChallengers.getChallenge() == null) {
            return null;
        }

        PopularChallengeDTO dto = new PopularChallengeDTO();

        dto.setChallengeId(challengeWithChallengers.getChallenge().getId());
        dto.setChallengeTitle(challengeWithChallengers.getChallenge().getTitle());
        dto.setSong(songMapper.toDto(challengeWithChallengers.getChallenge().getSong()));
        dto.setLikes(challengeWithChallengers.getChallenge().getLikes());
        dto.setChallengeImgUrl(challengeWithChallengers.getChallenge().getImgUrl());
        dto.setChallengers(challengeWithChallengers.getChallengers());

        return dto;
    }

    public ChallengeDetailResponseDTO toDetailDto(Challenge challenge) {
        ChallengeDetailResponseDTO dto = new ChallengeDetailResponseDTO();

        dto.setChallengeId(challenge.getId());
        dto.setChallengeTitle(challenge.getTitle());
        dto.setChallengeDescription(challenge.getDescription());
        dto.setChallengers(challenge.getChallengers());
        dto.setLikes(challenge.getLikes());
        dto.setChallengeImgUrl(challenge.getImgUrl());
        dto.setSong(songMapper.toDetailDto(challenge.getSong()));
        dto.setBadges(badgeMapper.toDtoList(challenge.getBadges()));
        dto.setWholeRecords(recordMapper.toDtoList(challenge.getRecords()));

        return dto;
    }
}
