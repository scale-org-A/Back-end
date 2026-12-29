package com.nsnn.andante.user.dto.request;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PreferencesRequestDTO {
    private List<Integer> moods;
    private List<Integer> instruments;
    private List<Integer> composers;
}
