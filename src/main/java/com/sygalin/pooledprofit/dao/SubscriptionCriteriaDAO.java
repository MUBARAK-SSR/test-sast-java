package com.sygalin.pooledprofit.dao;

import com.sygalin.pooledprofit.entities.SubscriptionConfigs;
import com.sygalin.pooledprofit.entities.SubscriptionCriteriaConfigs;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SubscriptionCriteriaDAO extends JpaRepository<SubscriptionCriteriaConfigs,Long> {
    List<SubscriptionCriteriaConfigs> findByActiveFalse();
    List<SubscriptionCriteriaConfigs> findByActiveTrue();
    Optional<SubscriptionCriteriaConfigs> findBySubscriptionCriteriaIdAndSubscriptionConfigAndActive(Long id, SubscriptionConfigs subscriptionConfig,boolean isActive);
}
