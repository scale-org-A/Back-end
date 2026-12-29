package com.nsnn.andante.challenge.repository;

import com.nsnn.andante.challenge.dto.FilterDTO;
import com.nsnn.andante.challenge.entity.*;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.jpa.impl.JPAQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.domain.SliceImpl;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class ChallengeRepositoryCustomImpl implements ChallengeRepositoryCustom {
    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public Slice<Challenge> findByFilter(FilterDTO filterDTO, Integer cursor, Pageable pageable) {
        // Querydsl용 JPAQueryFactory 생성
        JPAQueryFactory queryFactory = new JPAQueryFactory(entityManager);

        // Querydsl Q타입 인스턴스 생성
        QChallenge challenge = QChallenge.challenge;
        QSong song = QSong.song;
        QComposer composer = QComposer.composer;
        QMood mood = QMood.mood;

        // 동적 조건을 위한 BooleanBuilder
        BooleanBuilder builder = new BooleanBuilder();

        // Song.level 필터 (FilterDTO의 level)
        if (filterDTO.getLevel() != null && !filterDTO.getLevel().isEmpty()) {
            builder.and(song.level.in(filterDTO.getLevel()));
        }

        // Song.composer.id 필터 (FilterDTO의 composer)
        if (filterDTO.getComposer() != null && !filterDTO.getComposer().isEmpty()) {
            builder.and(song.composer.id.in(filterDTO.getComposer()));
        }

        // Cursor 기반 페이징 적용 (cursorId보다 큰 challengeId만 조회)
        if (cursor != null) {
            builder.and(challenge.id.gt(cursor));  // challenge.id > cursor
        }

        // 시작 쿼리: Challenge와 Song 조인 (필수)
        // many-to-one 관계는 join()으로, many-to-many 관계는 leftJoin()으로 처리
        JPAQuery<Challenge> query = queryFactory
                .selectFrom(challenge)
                .join(challenge.song, song).fetchJoin()
                .join(song.composer, composer).fetchJoin()
                .leftJoin(song.moods, mood).fetchJoin();  // many-to-many 관계 -> left join 권장

        // FilterDTO의 mood 조건이 있을 경우 추가 필터 적용
        if (filterDTO.getMood() != null && !filterDTO.getMood().isEmpty()) {
            builder.and(mood.id.in(filterDTO.getMood()));
            // 다대다 조인으로 인해 중복될 수 있으므로 distinct 처리
            query.distinct();
        }

        // where 절에 동적 조건 적용
        query.where(builder);

        // 페이징 처리: limit (pageSize + 1개 조회하여 hasNext 확인)
        List<Challenge> results = query.limit(pageable.getPageSize() + 1).fetch();

        // Slice로 변환 (hasNext 여부 판단)
        boolean hasNext = results.size() > pageable.getPageSize();
        if (hasNext) {
            results.remove(results.size() - 1); // hasNext 체크용 데이터 제거
        }

        return new SliceImpl<>(results, pageable, hasNext);
    }
}
