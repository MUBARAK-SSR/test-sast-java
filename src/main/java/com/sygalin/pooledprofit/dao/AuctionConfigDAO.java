package com.sygalin.pooledprofit.dao;

import com.sygalin.pooledprofit.configurations.AuctionConfigType;
import com.sygalin.pooledprofit.entities.AuctionConfigs;
import com.sygalin.pooledprofit.entities.Cycles;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AuctionConfigDAO extends JpaRepository<AuctionConfigs, Long> {
    List<AuctionConfigs> findByCycleAndAuctionConfigTypeAndActiveTrue(Cycles cycle, AuctionConfigType auctionConfigType);
    List<AuctionConfigs> findByCycleAndActiveTrue(Cycles cycle);
    AuctionConfigs findByCycleAndAuctionConfigId(Cycles cycle, Long id);
    List<AuctionConfigs> findByCycleAndActiveFalse(Cycles cycle);
}

