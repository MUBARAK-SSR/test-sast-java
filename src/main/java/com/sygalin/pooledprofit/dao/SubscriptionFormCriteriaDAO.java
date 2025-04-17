package com.sygalin.pooledprofit.dao;

import com.sygalin.pooledprofit.entities.SubscriptionFormConfigs;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SubscriptionFormCriteriaDAO extends JpaRepository<SubscriptionFormConfigs,Long> {
    List<SubscriptionFormConfigs> findByActiveTrue();
    List<SubscriptionFormConfigs> findByActiveFalse();
}
