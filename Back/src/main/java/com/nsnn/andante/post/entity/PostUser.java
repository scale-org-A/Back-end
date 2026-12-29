package com.nsnn.andante.post.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter @Setter
@Builder
@Table(name = "users")
@NoArgsConstructor
@AllArgsConstructor
public class PostUser {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nickname;

    @Column(name="img_url")
    private String imgUrl;

    private Integer level;

    private Integer exp;

}
