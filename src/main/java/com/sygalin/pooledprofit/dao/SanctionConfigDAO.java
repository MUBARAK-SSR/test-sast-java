package com.sygalin.pooledprofit.dao;

import com.sygalin.pooledprofit.configurations.SanctionConfigType;
import com.sygalin.pooledprofit.entities.Cycles;
import com.sygalin.pooledprofit.entities.SanctionConfigs;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SanctionConfigDAO extends JpaRepository<SanctionConfigs, Long> {
    SanctionConfigs findByCycleAndSanctionConfigId(Cycles cycles, Long id);
    List<SanctionConfigs> findByCycleAndActiveTrue(Cycles cycle);
    List<SanctionConfigs> findByCycleAndSanctionConfigTypeAndActiveTrue(Cycles cycle, SanctionConfigType sanctionConfigType);
    List<SanctionConfigs> findByCycleAndActiveFalse(Cycles cycle);
}

