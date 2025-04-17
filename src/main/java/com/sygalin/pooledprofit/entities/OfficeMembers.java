package com.sygalin.pooledprofit.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
@Entity
@AllArgsConstructor @NoArgsConstructor
@Data
@Table(name = "office_members",schema = "PUBLIC")
public class OfficeMembers {
    @Id
    @Column(name = "office_member_niu")
    private String officeMemberNiu;
    @Column(name = "date")
    private LocalDateTime date;
    @ManyToOne
    @JoinColumn(name = "office_id")
    private Offices office;
    @ManyToOne
    @JoinColumn(name = "subscriber_niu")
    private Subscribers subscriber;
    @ManyToOne
    @JoinColumn(name = "exercise_period_id")
    private ExercisePeriod exercisePeriod;
}
