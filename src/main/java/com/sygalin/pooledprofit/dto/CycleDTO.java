package com.sygalin.pooledprofit.dto;

import com.sygalin.pooledprofit.configurations.DayType;
import com.sygalin.pooledprofit.configurations.FrequencyCycleType;
import com.sygalin.pooledprofit.configurations.FrequencyWeek;
import com.sygalin.pooledprofit.configurations.TontineState;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalTime;
@AllArgsConstructor @NoArgsConstructor
@Data @Builder
public class CycleDTO {
    private Long cycleId;
    private int dayNumber;
    private FrequencyCycleType frequencyCycle;
    private DayType day;
    private FrequencyWeek frequencyWeek;
    @NotNull
    private LocalTime startTime;
    @NotNull
    private LocalTime endTime;
    private String tontineId;
    private TontineState state;
}
