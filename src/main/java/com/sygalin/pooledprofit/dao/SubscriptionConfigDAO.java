package com.sygalin.pooledprofit.dao;

import com.sygalin.pooledprofit.entities.Cycles;
import com.sygalin.pooledprofit.entities.SubscriptionConfigs;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SubscriptionConfigDAO extends JpaRepository<SubscriptionConfigs,Long> {
    List<SubscriptionConfigs> findByCycleAndActiveFalse(Cycles cycle);
    SubscriptionConfigs findByCycleAndActiveTrue(Cycles cycle);
    SubscriptionConfigs findByCycleAndSubscriptionConfigId(Cycles cycle, Long id);
}
