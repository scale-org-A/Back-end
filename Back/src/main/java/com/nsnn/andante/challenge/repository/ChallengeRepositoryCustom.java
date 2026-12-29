package com.nsnn.andante.challenge.repository;

import com.nsnn.andante.challenge.dto.FilterDTO;
import com.nsnn.andante.challenge.entity.Challenge;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;

public interface ChallengeRepositoryCustom {
    Slice<Challenge> findByFilter(FilterDTO filterDTO, Integer cursor, Pageable pageable);
}
