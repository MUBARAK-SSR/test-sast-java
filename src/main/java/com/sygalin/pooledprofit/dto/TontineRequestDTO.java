package com.sygalin.pooledprofit.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@AllArgsConstructor @NoArgsConstructor
@Data
public class TontineRequestDTO {
    private String tontineId;
    @NotEmpty
    private String title;
    @NotEmpty
    private String description;
    @NotEmpty
    private String currency;
    @NotNull
    private Long typeOfTontine;
    @NotNull
    private Long operatingMode;
    @NotNull
    private int minNumberOfUnits;
    @NotNull
    private int maxNumberOfUnits;
    @NotNull
    private BigDecimal amount;
}
