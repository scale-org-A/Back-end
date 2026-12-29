package com.nsnn.andante.challenge.dto;

import lombok.Data;

import java.util.List;

@Data
public class FilterDTO {
    private List<Integer> level;
    private List<Integer> composer;
    private List<Integer> mood;
}
