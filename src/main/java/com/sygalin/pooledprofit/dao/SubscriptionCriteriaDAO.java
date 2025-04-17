package com.sygalin.pooledprofit.dao;

import com.sygalin.pooledprofit.entities.SubscriptionCriteriaConfigs;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SubscriptionCriteriaDAO extends JpaRepository<SubscriptionCriteriaConfigs,Long> {
    List<SubscriptionCriteriaConfigs> findByActiveFalse();
    List<SubscriptionCriteriaConfigs> findByActiveTrue();
}
