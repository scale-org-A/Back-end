package com.nsnn.andante.user.entity;

import jakarta.persistence.*;
import lombok.*;


import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.CreationTimestamp;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EntityListeners(AuditingEntityListener.class)
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @CreationTimestamp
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
    @ColumnDefault("false")
    private boolean isDeleted;

    @Column(name = "level", nullable = false)
    private Integer level = 1;

    @Column(name = "exp", nullable = false)
    private int exp = 0;

    public void addExp(int amount) {
        this.exp += amount;
    }

    public boolean shouldLevelUp(int nextLevel) {
        return nextLevel > this.level;
    }

}