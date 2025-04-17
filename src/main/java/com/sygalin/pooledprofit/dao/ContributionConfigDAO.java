package com.sygalin.pooledprofit.dao;

import com.sygalin.pooledprofit.entities.ContributionConfigs;
import com.sygalin.pooledprofit.entities.Cycles;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ContributionConfigDAO extends JpaRepository<ContributionConfigs, Long> {
    ContributionConfigs findByCycleAndActiveTrue(Cycles cycle);
    ContributionConfigs findByCycleAndContributionConfigId(Cycles cycle, Long id);
    List<ContributionConfigs> findByCycleAndActiveFalse(Cycles cycle);
}
