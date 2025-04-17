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
public class SubscriptionConfigDTO {
    private Long subscriptionConfigId;
    @NotNull(message = "This field must not be null")
    @Size(min = 0, message = "The value must not be less than 0")
    private int observationTime;
    @Enumerated(EnumType.STRING)
    @NotNull(message = "This field must not be null")
    private SubscriptionConfigType subscriptionConfigType;
    @NotNull(message = "This field must not be null")
    @Size(min = 0, message = "The value must not be less than 0")
    private int acceptationNote;
    private boolean canMakeReminder;
    private int subscriptionDeadline;
    @NotNull(message = "This field must not be null")
    private Long cycleId;

    public SubscriptionConfigDTO(Long subscriptionConfigId, int observationTime, SubscriptionConfigType subscriptionConfigType, int acceptationNote, Boolean canMakeReminder, int subscriptionDeadline) {
        this.subscriptionConfigId = subscriptionConfigId;
        this.observationTime = observationTime;
        this.subscriptionConfigType = subscriptionConfigType;
        this.acceptationNote = acceptationNote;
        this.canMakeReminder = canMakeReminder;
        this.subscriptionDeadline = subscriptionDeadline;
    }
}
