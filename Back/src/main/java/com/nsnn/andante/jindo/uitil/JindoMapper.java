package com.nsnn.andante.jindo.uitil;

import com.nsnn.andante.jindo.dto.JindoResponse;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class JindoMapper {

    public List<JindoResponse> toListDTO(List<JindoResponse> streaks) {
        List<JindoResponse> jindoResponses = new ArrayList<>();
        for (JindoResponse streak : streaks) {
            jindoResponses.add(toDTO(streak));
        }

        return jindoResponses;
    }

    public JindoResponse toDTO(JindoResponse streak) {
        JindoResponse dto = new JindoResponse();
        dto.setId(streak.getId());
        dto.setCreatedAt(streak.getCreatedAt());
        return dto;
    }
}
