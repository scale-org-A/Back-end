package com.nsnn.andante.challenge.util;

import com.nsnn.andante.challenge.dto.MoodDTO;
import com.nsnn.andante.challenge.dto.SongDTO;
import com.nsnn.andante.challenge.dto.SongDetailDTO;
import com.nsnn.andante.challenge.entity.Mood;
import com.nsnn.andante.challenge.entity.Song;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class SongMapper {

    public SongDTO toDto(Song song) {
        SongDTO dto = new SongDTO();
        dto.setSongId(song.getId());
        dto.setSongTitle(song.getTitle());
        dto.setComposerId(song.getComposer().getId());
        dto.setComposerName(song.getComposer().getName());
        dto.setInstrumentId(song.getInstrument().getId());
        dto.setInstrumentName(song.getInstrument().getName());
        dto.setLevel(song.getLevel());

        List<MoodDTO> moodDTOList = new ArrayList<>();
        for(Mood mood : song.getMoods()) {
            MoodDTO moodDTO = new MoodDTO();
            moodDTO.setMoodId(mood.getId());
            moodDTO.setType(mood.getType());
            moodDTOList.add(moodDTO);
        }

        dto.setMoods(moodDTOList);

        return dto;
    }

    public SongDetailDTO toDetailDto(Song song) {
        SongDetailDTO dto = new SongDetailDTO();

        dto.setSongId(song.getId());
        dto.setSongTitle(song.getTitle());
        dto.setComposerId(song.getComposer().getId());
        dto.setComposerName(song.getComposer().getName());
        dto.setSheetId(song.getSheet().getId());
        dto.setSheetTitle(song.getSheet().getTitle());
        dto.setSheetUrl(song.getSheet().getSheetUrl());
        dto.setInstrumentId(song.getInstrument().getId());
        dto.setInstrumentName(song.getInstrument().getName());
        dto.setPerformer(song.getPerformer());
        dto.setLevel(song.getLevel());
        dto.setAudioUrl(song.getAudioUrl());

        List<MoodDTO> moodDTOList = new ArrayList<>();
        for(Mood mood : song.getMoods()) {
            MoodDTO moodDTO = new MoodDTO();
            moodDTO.setMoodId(mood.getId());
            moodDTO.setType(mood.getType());
            moodDTOList.add(moodDTO);
        }

        dto.setMoods(moodDTOList);
        dto.setRuntime(song.getRuntime());

        return dto;
    }
}
