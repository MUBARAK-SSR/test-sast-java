package com.sygalin.pooledprofit.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.sygalin.pooledprofit.configurations.SanctionConfigType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Data
@Table(name = "sanction_configs", schema = "PUBLIC")
public class SanctionConfigs {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "sanction_config_id")
    private Long sanctionConfigId;
    @Column(name = "name")
    private String name;
    @Column(name = "type")
    @Enumerated(EnumType.ORDINAL)
    private SanctionConfigType sanctionConfigType;
    @Column(name = "value")
    private BigDecimal value;
    @Column(name = "percentage_levy")
    private Float percentageLevy;
    @Column(name = "active")
    private boolean active = true;
    @Column(name = "create_at")
    private LocalDateTime createAt;
    @Column(name = "update_at")
    private LocalDateTime updateAt;
    @Column(name = "delete_at")
    private LocalDateTime deleteAt;
    @ManyToOne
    @JoinColumn(name = "cycle_id")
    @JsonIgnore
    private Cycles cycle;
}
