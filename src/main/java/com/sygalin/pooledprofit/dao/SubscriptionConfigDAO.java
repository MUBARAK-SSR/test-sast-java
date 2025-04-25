package com.sygalin.pooledprofit.dao;

import com.sygalin.pooledprofit.configurations.SubscriptionConfigType;
import com.sygalin.pooledprofit.entities.Cycles;
import com.sygalin.pooledprofit.entities.SubscriptionConfigs;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SubscriptionConfigDAO extends JpaRepository<SubscriptionConfigs,Long> {
    List<SubscriptionConfigs> findByCycleAndActiveFalse(Cycles cycle);
    SubscriptionConfigs findByCycleAndActiveTrue(Cycles cycle);
    List<SubscriptionConfigs> findByCycleAndSubscriptionConfigTypeAndActiveTrue(Cycles cycle, SubscriptionConfigType subscriptionConfigType);
    SubscriptionConfigs findByCycleAndSubscriptionConfigId(Cycles cycle, Long id);
    SubscriptionConfigs findByCycleAndSubscriptionConfigIdAndActiveTrue(Cycles cycle, Long id);
}
