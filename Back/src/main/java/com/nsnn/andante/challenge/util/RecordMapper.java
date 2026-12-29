package com.nsnn.andante.challenge.util;

import com.nsnn.andante.challenge.dto.RecordDTO;
import com.nsnn.andante.challenge.entity.Record;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class RecordMapper {
    public List<RecordDTO> toDtoList(List<Record> records) {
        List<RecordDTO> dtoList = new ArrayList<>();
        for (Record record : records) {
            dtoList.add(toDto(record));
        }

        return dtoList;
    }

    public RecordDTO toDto(Record record) {
        RecordDTO dto = new RecordDTO();
        dto.setRecordId(record.getId());
        dto.setUserId(record.getUser().getId());
        dto.setUserName(record.getUser().getNickname());
        dto.setSimilarity(record.getSimilarity());
        dto.setCreatedAt(record.getCreatedAt());
        dto.setAiFeedback(record.getAiFeedback());

        return dto;
    }
}
