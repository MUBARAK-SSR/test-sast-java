package com.sygalin.pooledprofit.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor @NoArgsConstructor
@Data
public class OfficeValidationDTO {
    @NotNull
    private Long officeId;
    @NotNull
    private String subscriberNiu;
    @NotNull
    private boolean validated;
}
