package com.sygalin.pooledprofit.entities;

import com.sygalin.pooledprofit.configurations.SubscriptionFormType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Data
@Table(name = "subscription_form_configs",schema = "PUBLIC")
public class SubscriptionFormConfigs {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "form_id")
    private Long formId;
    @Column(name = "field")
    private String field;
    @Column(name = "type")
    @Enumerated(EnumType.ORDINAL)
    private SubscriptionFormType subscriptionFormType;
    @Column(name = "weight")
    private int weight;
    @Column(name = "required")
    private boolean Required;
    @Column(name = "joined_file")
    private  String joinedFile;
    @Column(name = "active")
    private boolean active = true;
    @ManyToOne
    @JoinColumn(name = "subscription_criteria_id")
    private SubscriptionCriteriaConfigs subscriptionCriteria;
    @Column(name = "create_at")
    private LocalDateTime createAt;
    @Column(name = "update_at")
    private LocalDateTime updateAt;
    @Column(name = "delete_at")
    private LocalDateTime deleteAt;
}
