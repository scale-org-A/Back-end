package com.nsnn.andante.challenge.entity;

import com.nsnn.andante.badge.entity.Badge;
import jakarta.persistence.*;
import lombok.Data;

import java.util.List;

@Entity
@Table(name = "challenges")
@Data
public class Challenge {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "song_id")
    private Song song;

    @OneToMany(mappedBy = "challenge")
    private List<Record> records;

    @OneToMany(mappedBy = "challenge")
    private List<Badge> badges;

    private String title;

    private String description;

    private Integer challengers;

    private Integer likes;

    @Column(name = "img_url")
    private String imgUrl;
}
