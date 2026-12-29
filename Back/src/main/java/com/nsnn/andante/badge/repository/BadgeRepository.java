package com.nsnn.andante.badge.repository;

import com.nsnn.andante.badge.entity.Badge;
import com.nsnn.andante.badge.type.BadgeType;
import com.nsnn.andante.user.entity.UserBadge;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface BadgeRepository extends JpaRepository<Badge, Integer> {

    Optional<Badge> findByBadgeType(BadgeType type);

    List<Badge> findByBadgeTypeIn(Collection<BadgeType> types);

}
