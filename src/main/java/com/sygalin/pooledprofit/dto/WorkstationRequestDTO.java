package com.sygalin.pooledprofit.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class WorkstationRequestDTO {
    private Long officeId;
    @NotEmpty
    private String workstationLabel;
    @NotNull
    private int level;
    @NotNull
    private boolean head;
    @NotNull
    private boolean active;
}
