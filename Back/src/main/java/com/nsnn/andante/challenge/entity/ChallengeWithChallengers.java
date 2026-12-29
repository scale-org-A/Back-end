package com.nsnn.andante.challenge.entity;

// interface for JPA projection (Object로 받아오는게 싫어서 찾아보니까 이런게 있더라구요)
public interface ChallengeWithChallengers {
    Challenge getChallenge();
    Long getChallengers(); // COUNT(DISTINCT r.user.id)
}