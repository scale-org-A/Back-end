package com.nsnn.andante.authentication.repository;

import com.nsnn.andante.authentication.entity.AuthUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AuthUserRepository extends JpaRepository<AuthUser, Long> {
    Optional<AuthUser> findByProviderAndProviderUserId(String provider, String providerUserId);
}
