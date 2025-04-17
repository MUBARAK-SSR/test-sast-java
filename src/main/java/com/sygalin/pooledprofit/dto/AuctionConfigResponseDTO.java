package com.sygalin.pooledprofit.dto;

import com.sygalin.pooledprofit.configurations.AuctionConfigType;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class AuctionConfigResponseDTO {
    private Long auctionConfigId;
    private BigDecimal initialPrice;
    private boolean endoserRequired;
    private boolean canPresidentEndose;
    @Enumerated(EnumType.STRING)
    private AuctionConfigType auctionConfigType;
    private CycleDTO cycle;
}
