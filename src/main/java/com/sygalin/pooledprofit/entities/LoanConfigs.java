package com.sygalin.pooledprofit.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Data
@Table(name = "loan_configs", schema = "PUBLIC")
public class LoanConfigs {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "loan_config_id")
    private Long loanConfigId;
    @Column(name = "duration")
    private Long duration;
    @Column(name = "interest_rate")
    private Float interestRate;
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
