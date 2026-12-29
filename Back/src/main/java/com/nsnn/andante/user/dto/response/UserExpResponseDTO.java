package com.nsnn.andante.user.dto.response;

import com.nsnn.andante.user.dto.ExpDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserExpResponseDTO {
    private List<ExpDTO> userExps;
}
