package com.sygalin.pooledprofit.entities;

import com.sygalin.pooledprofit.configurations.SubscriptionConfigType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@AllArgsConstructor
@NoArgsConstructor
@Entity
@Data
@Table(name = "subscription_configs", schema = "PUBLIC")
public class SubscriptionConfigs {
    @Id @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "subscription_config_id")
    private Long subscriptionConfigId;
    @Column(name = "observation_time")
    private int observationTime;
    @Column(name = "subscription_type")
    @Enumerated(EnumType.ORDINAL)
    private SubscriptionConfigType subscriptionConfigType;
    @Column(name = "acceptation_note")
    private int acceptationNote;
    @Column(name = "can_make_reminder")
    private boolean canMakeReminder;
    @Column(name = "subscription_deadline")
    private int subscriptionDeadline;
    @Column(name = "active")
    private boolean active = true;
    @ManyToOne
    @JoinColumn(name = "cycle_id")
    private Cycles cycle;
    @Column(name = "create_at")
    private LocalDateTime createAt;
    @Column(name = "update_at")
    private LocalDateTime updateAt;
    @Column(name = "delete_at")
    private LocalDateTime deleteAt;
}
