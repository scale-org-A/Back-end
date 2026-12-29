package com.nsnn.andante.challenge.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "sheets")
@Data
public class Sheet {
    @Id
    @Column(name = "id")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String title;

    @Column(name = "sheet_url")
    private String sheetUrl;
}
