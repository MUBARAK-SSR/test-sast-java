package com.sygalin.pooledprofit.entities;

import io.hypersistence.utils.hibernate.type.array.ListArrayType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Type;

import java.time.LocalDateTime;
import java.util.List;
@Entity
@AllArgsConstructor @NoArgsConstructor
@Data
@Table(name = "offices_propositions",schema = "PUBLIC")
public class OfficePropositions {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "proposition_id")
    private Long propositionId;
    @Type(ListArrayType.class)
    @Column(name = "next_users",columnDefinition = "text[]")
    private List<String> nextUser;
    @Type(ListArrayType.class)
    @Column(name = "propositions",columnDefinition = "text[]")
    private List<String> propositions;
    @Column(name = "done_date")
    private LocalDateTime doneDate;
    @Column(name = "member_who_submitted")
    private String memberWhoSubmitted;
    @Column(name = "date_proposition")
    private LocalDateTime dateProposition;
    @Column(name = "is_active")
    private boolean active;
    @ManyToOne
    @JoinColumn(name = "tontine_id")
    private Tontines tontine;
}
