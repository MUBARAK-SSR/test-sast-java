package com.sygalin.pooledprofit.entities;

import com.sygalin.pooledprofit.configurations.DayType;
import com.sygalin.pooledprofit.configurations.FrequencyCycleType;
import com.sygalin.pooledprofit.configurations.FrequencyWeek;
import com.sygalin.pooledprofit.configurations.TontineState;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Data
@Table(name = "cycles",schema = "PUBLIC")
public class Cycles {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "cycle_id")
    private Long cycleId;
    @Column(name = "day_number")
    private int dayNumber;
    @Column(name = "frequency_cycle")
    @Enumerated(EnumType.STRING)
    private FrequencyCycleType frequencyCycle;
    @Column(name = "day")
    @Enumerated(EnumType.ORDINAL)
    private DayType day;
    @Column(name = "frequency_week")
    @Enumerated(EnumType.STRING)
    private FrequencyWeek frequencyWeek;
    @Column(name = "start_time")
    private LocalTime startTime;
    @Column(name = "end_time")
    private LocalTime endTime;
    @Column(name = "state")
    @Enumerated(EnumType.STRING)
    private TontineState state;
    @ManyToOne
    @JoinColumn(name = "tontine_id")
    private Tontines tontine;
}
