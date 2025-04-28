package com.sygalin.pooledprofit.dao;

import com.sygalin.pooledprofit.entities.Cycles;
import com.sygalin.pooledprofit.entities.SubscriptionConfigs;
import com.sygalin.pooledprofit.entities.SubscriptionCriteriaConfigs;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface SubscriptionCriteriaDAO extends JpaRepository<SubscriptionCriteriaConfigs,Long> {
    List<SubscriptionCriteriaConfigs> findByActiveFalse();
    List<SubscriptionCriteriaConfigs> findByActiveTrue();
    Optional<SubscriptionCriteriaConfigs> findBySubscriptionCriteriaIdAndSubscriptionConfigAndActive(Long id, SubscriptionConfigs subscriptionConfig,boolean isActive);
    @Query("SELECT sc FROM SubscriptionCriteriaConfigs sc " +
            "INNER JOIN SubscriptionConfigs s ON sc.subscriptionConfig.subscriptionConfigId = s.subscriptionConfigId WHERE s.cycle = :cycle")
    List<SubscriptionCriteriaConfigs> subscriptionConfigExistsByCycle(@Param("cycle") Cycles cycle);
    @Query("SELECT sc, sf  FROM SubscriptionCriteriaConfigs sc " +
            "INNER JOIN SubscriptionConfigs s ON sc.subscriptionConfig.subscriptionConfigId = s.subscriptionConfigId " +
            "INNER JOIN SubscriptionFormConfigs sf ON sf.subscriptionCriteria.subscriptionCriteriaId = sc.subscriptionCriteriaId " +
            "WHERE s.cycle = :cycle AND sc.active = :state")
    List<Object[]> findAllSubscriptionCriteriaWithCycles(@Param("cycle") Cycles cycle, @Param("state") boolean state);
    @Query("SELECT sc FROM SubscriptionCriteriaConfigs sc " +
            "INNER JOIN SubscriptionConfigs s ON sc.subscriptionConfig.subscriptionConfigId = s.subscriptionConfigId " +
            "WHERE s.cycle = :cycle AND sc.subscriptionCriteriaId = :id")
    SubscriptionCriteriaConfigs findSubscriptionCriteriaByCycleAndId(@Param("cycle") Cycles cycle, @Param("id") Long id);
}
