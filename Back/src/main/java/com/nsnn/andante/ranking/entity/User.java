package com.nsnn.andante.ranking.entity;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Entity(name = "ranking_user")
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EntityListeners(AuditingEntityListener.class)
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "provider", nullable = false, length = 50)
    private String provider;

    //    @Column(name = "provider_user_id", nullable = false, length = 50)
    private String providerUserId;

    @Column(name = "email", length = 50)
    private String email;

    @Column(name = "nickname", length = 50)
    private String nickname;

    @Column(name = "img_url", length = 500)
    private String imgUrl;

    @Column(name = "is_deleted", nullable = false)
    private Boolean isDeleted = false;

    @Column(name = "level", nullable = false)
    private Byte level = 1;

    @Column(name = "exp", nullable = false)
    private Integer exp = 0;
}