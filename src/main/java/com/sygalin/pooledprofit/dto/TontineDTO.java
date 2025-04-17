package com.sygalin.pooledprofit.dto;

import com.sygalin.pooledprofit.configurations.BelongsTo;
import com.sygalin.pooledprofit.configurations.TontineState;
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
public class TontineDTO {
    private String tontineId;
    @NotNull(message = "This field must not be null")
    private String title;
    @NotNull(message = "This field must not be null")
    private String description;
    @NotNull(message = "This field must not be null")
    @Size(min = 0, message = "The value must not be less than 0")
    private String minNumberOfUnits;
    @Enumerated(EnumType.ORDINAL)
    @NotNull(message = "This field must not be null")
    private TontineState state;
    @NotNull(message = "This field must not be null")
    private String currency;
    @Enumerated(EnumType.STRING)
    @NotNull(message = "This field must not be null")
    private BelongsTo belongsTo;
    @NotNull(message = "This field must not be null")
    private String objectId;
    @NotNull(message = "This field must not be null")
    private String identificationBelong;
    @NotNull(message = "This field must not be null")
    private Long typesOfTontineId;
    @NotNull(message = "This field must not be null")
    private Long operatingModeId;
}
