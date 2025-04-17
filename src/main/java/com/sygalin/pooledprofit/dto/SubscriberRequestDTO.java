package com.sygalin.pooledprofit.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor @NoArgsConstructor
@Data
public class SubscriberRequestDTO {
    private String tontineId;
    @NotEmpty
    private String objectId;
    @NotEmpty
    private String email;
    @NotEmpty
    private String completName;
}
