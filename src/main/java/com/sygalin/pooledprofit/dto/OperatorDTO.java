package com.sygalin.pooledprofit.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class OperatorDTO {
    private Long operatorId;
    @NotNull(message = "This field must not be null")
    private String name;
    @NotNull(message = "This field must not be null")
    private String url;
}
