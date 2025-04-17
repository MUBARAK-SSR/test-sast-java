package com.sygalin.pooledprofit.dto;

import com.sygalin.pooledprofit.configurations.SubscriptionConfigType;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class SubscriptionConfigReposneDTO {
    private Long subscriptionConfigId;
    private int observationTime;
    @Enumerated(EnumType.ORDINAL)
    private SubscriptionConfigType subscriptionConfigType;
    private int acceptationNote;
    private boolean canMakeReminder;
    private int subscriptionDeadline;
    private CycleDTO cycle;
}
