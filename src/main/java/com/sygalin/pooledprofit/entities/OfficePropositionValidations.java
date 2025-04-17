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
@Table(name = "office_proposition_validations")
public class OfficePropositionValidations {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "proposition_validation_id")
    private Long propositionValidationId;
    @Column(name = "has_validated")
    private boolean validated;
    @Column(name = "date")
    private LocalDateTime date;
    @OneToOne
    @JoinColumn(name = "subscriber_vote")
    private Subscribers subscriber;
    @ManyToOne
    @JoinColumn(name = "office_id")
    private Offices office;
    @ManyToOne
    @JoinColumn(name = "proposition_subscriber_niu")
    private Subscribers proposition;
    @ManyToOne
    @JoinColumn(name = "office_proposition_id")
    private OfficePropositions officeProposition;
}
