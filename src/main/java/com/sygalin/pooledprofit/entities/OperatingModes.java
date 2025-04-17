package com.sygalin.pooledprofit.entities;

import com.sygalin.pooledprofit.configurations.OperatingModeType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Data
@Table(name = "operating_modes",schema = "PUBLIC")
public class OperatingModes {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "operating_mode_id")
    private Long operatingModeId;
    @Column(name = "label_fr")
    private String labelFr;
    @Column(name = "unique_designation",unique = true)
    @Enumerated(EnumType.STRING)
    private OperatingModeType uniqueDesignation;
}
