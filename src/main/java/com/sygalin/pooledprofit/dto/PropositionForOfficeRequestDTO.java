package com.sygalin.pooledprofit.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor @NoArgsConstructor
@Data
public class PropositionForOfficeRequestDTO {
    @NotNull
    private Long officeId;
    @NotEmpty
    private String subscriberNiu;
}
