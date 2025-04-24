package com.sygalin.pooledprofit.services;

import com.sygalin.pooledprofit.configurations.AppException;
import com.sygalin.pooledprofit.entities.AuctionConfigs;
import com.sygalin.pooledprofit.entities.Cycles;

import java.util.List;

public interface AuctionConfigService {
    List<AuctionConfigs> getAllDisabled(Cycles cycle);
    List<AuctionConfigs> getEnabled(Cycles cycle);
    AuctionConfigs save(AuctionConfigs auctionConfigs) throws AppException;
    AuctionConfigs update(Long id, AuctionConfigs auctionConfigs) throws AppException;
    AuctionConfigs delete(Cycles cycle, Long id) throws AppException;
}
