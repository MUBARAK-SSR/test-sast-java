package com.sygalin.pooledprofit.dto;

import com.sygalin.pooledprofit.entities.Cycles;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

@AllArgsConstructor @NoArgsConstructor
@Data
public class TontineDAOResponseDTO {
    private String tontineId;
    private String title;
    private String description;
    private BigDecimal amount;
    private int minNumberOfUnits;
    private int maxNumberOfUnits;
    private int subscriberSize;
    private List<CycleDTO> cycles=new ArrayList<>();
    public TontineDAOResponseDTO(String tontineId, String title, String description, BigDecimal amount, int minNumberOfUnits, int maxNumberOfUnits, Collection<Cycles> cyclesList) {
        this.tontineId = tontineId;
        this.title = title;
        this.description = description;
        this.amount = amount;
        this.minNumberOfUnits = minNumberOfUnits;
        this.maxNumberOfUnits = maxNumberOfUnits;
        cyclesList.forEach(c->{
            this.cycles.add(CycleDTO.builder()
                            .cycleId(c.getCycleId())
                            .startTime(c.getStartTime())
                            .endTime(c.getEndTime())
                            .frequencyCycle(c.getFrequencyCycle())
                            .frequencyWeek(c.getFrequencyWeek())
                            .dayNumber(c.getDayNumber())
                            .day(c.getDay())
                            .state(c.getState())
                            .tontineId(tontineId)
                    .build());
        });
    }

}
