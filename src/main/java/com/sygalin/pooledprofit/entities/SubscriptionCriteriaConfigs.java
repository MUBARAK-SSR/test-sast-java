package com.sygalin.pooledprofit.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Data
@Table(name = "subscription_criteria_configs",schema = "PUBLIC")
public class SubscriptionCriteriaConfigs {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "subscription_criteria_id")
    private Long subscriptionCriteriaId;
    @Column(name = "label")
    private String label;
    @Column(name = "active")
    private boolean active = true;
    @ManyToOne
    @JoinColumn(name = "subscription_config_id")
    private SubscriptionConfigs subscriptionConfig;
    @Column(name = "create_at")
    private LocalDateTime createAt;
    @Column(name = "update_at")
    private LocalDateTime updateAt;
    @Column(name = "delete_at")
    private LocalDateTime deleteAt;
}
