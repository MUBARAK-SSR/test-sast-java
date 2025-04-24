package com.sygalin.pooledprofit.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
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
@Table(name = "contribution_configs", schema = "PUBLIC")
public class ContributionConfigs {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "contribution_config_id")
    private Long contributionConfigId;
    @Column(name = "max_part_number")
    private int maxPartNumber;
    @Column(name = "amount_per_share")
    private BigDecimal amountPerShare;
    @Column(name = "min_value_per_fraction")
    private Long minValuePerFraction;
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
