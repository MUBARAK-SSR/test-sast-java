package com.sygalin.pooledprofit.dto;

import jakarta.persistence.Column;
import jakarta.validation.constraints.Max;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor @NoArgsConstructor
@Data
public class OfficeRequestDTO {
    private Long officeId;
    private String workstationLabel;
    @Max(value = 4)
    private int level;
    private boolean head;
    private boolean active;
}
