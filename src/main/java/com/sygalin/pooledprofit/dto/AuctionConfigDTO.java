package com.sygalin.pooledprofit.dto;

import com.sygalin.pooledprofit.configurations.AuctionConfigType;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class AuctionConfigDTO {
    private Long auctionConfigId;
    @NotNull(message = "This field must not be null")
    @Size(min = 0, message = "The value must not be less than 0")
    private BigDecimal initialPrice;
    private boolean EndoserRequired;
    private boolean canPresidentEndose;
    @Enumerated(EnumType.STRING)
    private AuctionConfigType auctionConfigType;
    @NotNull(message = "This field must not be null")
    private Long cycleId;

    public AuctionConfigDTO(Long auctionConfigId, BigDecimal initialPrice, boolean EndoserRequired, boolean canPresidentEndose, AuctionConfigType auctionConfigType) {
        this.auctionConfigId = auctionConfigId;
        this.initialPrice = initialPrice;
        this.EndoserRequired = EndoserRequired;
        this.canPresidentEndose = canPresidentEndose;
        this.auctionConfigType = auctionConfigType;
    }
}
