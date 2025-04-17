package com.sygalin.pooledprofit.entities;

import com.sygalin.pooledprofit.configurations.BelongsTo;
import com.sygalin.pooledprofit.configurations.TontineState;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "tontines",schema = "PUBLIC")
@AllArgsConstructor
@NoArgsConstructor
@Data
public class Tontines {
    @Id
    @Column(name = "tontine_id")
    private String tontineId;
    @Column(name = "title")
    private String title;
    @Column(name = "description")
    private String description;
    @Column(name = "min_number_of_units")
    private int minNumberOfUnits;
    @Column(name = "max_number_of_units")
    private int maxNumberOfUnits;
    @Column(name = "date")
    private LocalDate date;
    @Column(name = "amount")
    private BigDecimal amount;
    @Column(name = "state")
    @Enumerated(EnumType.ORDINAL)
    private TontineState state;
    @Column(name = "currency")
    private String currency;
    @Column(name = "belongs_to")
    @Enumerated(EnumType.STRING)
    private BelongsTo belongsTo;
    @Column(name = "object_id")
    private String objectId;
    @Column(name = "identification_belong")
    private String identificationBelong;
    @ManyToOne
    @JoinColumn(name = "type_of_tontine_id")
    private TypesOfTontines typesOfTontine;
    @ManyToOne
    @JoinColumn(name = "operating_mode_id")
    private OperatingModes operatingMode;
}
