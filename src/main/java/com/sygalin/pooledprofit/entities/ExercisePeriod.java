package com.sygalin.pooledprofit.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
@Entity
@AllArgsConstructor @NoArgsConstructor
@Data
@Table(name = "exercise_periods",schema = "PUBLIC")
public class ExercisePeriod {
    @Id
    @Column(name = "exercise_period_niu")
    private String exercisePeriodNiu;
    @Column(name = "start_date")
    private LocalDateTime startDate;
    @Column(name = "end_date")
    private LocalDate endDate;
    @ManyToOne
    @JoinColumn(name = "tontine_id")
    private Tontines tontine;
}
