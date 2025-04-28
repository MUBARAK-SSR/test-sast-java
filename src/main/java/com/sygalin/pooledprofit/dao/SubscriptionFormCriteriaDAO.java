package com.sygalin.pooledprofit.dao;

import com.sygalin.pooledprofit.entities.Cycles;
import com.sygalin.pooledprofit.entities.SubscriptionCriteriaConfigs;
import com.sygalin.pooledprofit.entities.SubscriptionFormConfigs;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface SubscriptionFormCriteriaDAO extends JpaRepository<SubscriptionFormConfigs,Long> {
    List<SubscriptionFormConfigs> findBySubscriptionCriteriaAndActiveFalse(SubscriptionCriteriaConfigs subscriptionCriteriaConfig);
    List<SubscriptionFormConfigs> findByActiveTrue();
    List<SubscriptionFormConfigs> findByActiveFalse();
    @Query("SELECT sf FROM SubscriptionFormConfigs sf " +
            "INNER JOIN SubscriptionCriteriaConfigs sc ON sf.subscriptionCriteria.subscriptionCriteriaId = sc.subscriptionCriteriaId " +
            "INNER JOIN SubscriptionConfigs s ON sc.subscriptionConfig.subscriptionConfigId = s.subscriptionConfigId " +
            "WHERE s.cycle = :cycle")
    boolean subscriptionCriteriaConfigExistsByCycle(@Param("cycle") Cycles cycle);
    @Query("SELECT sf FROM SubscriptionFormConfigs sf " +
            "INNER JOIN SubscriptionCriteriaConfigs sc ON sf.subscriptionCriteria.subscriptionCriteriaId = sc.subscriptionCriteriaId " +
            "INNER JOIN SubscriptionConfigs s ON sc.subscriptionConfig.subscriptionConfigId = s.subscriptionConfigId " +
            "WHERE s.cycle = :cycle AND sf.formId = :id")
    SubscriptionFormConfigs selectByCycleAndId(@Param("cycle") Cycles cycle, @Param("id") Long id);
    SubscriptionFormConfigs findByFormIdAndSubscriptionCriteria_SubscriptionConfig(Long id,SubscriptionFormConfigs config);
}
