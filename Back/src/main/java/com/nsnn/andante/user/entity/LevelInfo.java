package com.nsnn.andante.user.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.*;

@Entity
@Table(name = "level_info")
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LevelInfo {
    @Id
    private Integer level;

    private Integer requiredExp;
    private Integer accumulatedExp;

}