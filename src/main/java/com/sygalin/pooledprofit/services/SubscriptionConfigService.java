package com.sygalin.pooledprofit.services;

import com.sygalin.pooledprofit.configurations.AppException;
import com.sygalin.pooledprofit.dto.SubscriptionCriteriaConfigResponseDTO;
import com.sygalin.pooledprofit.entities.Cycles;
import com.sygalin.pooledprofit.entities.SubscriptionFormConfigs;
import com.sygalin.pooledprofit.entities.SubscriptionConfigs;
import com.sygalin.pooledprofit.entities.SubscriptionCriteriaConfigs;

import java.util.List;

public interface SubscriptionConfigService {
    //SubscriptionConfig
    List<SubscriptionConfigs> getAllSubscriptionConfigDisabled(Cycles cycle);
    SubscriptionConfigs getSubscriptionConfigEnabled(Cycles cycle);
    SubscriptionConfigs getSubscriptionConfigById(Long id);
    SubscriptionConfigs getSubscriptionConfigByCycleAndId(Cycles cycle, Long id);
    SubscriptionConfigs saveSubscriptionConfig(SubscriptionConfigs subscriptionConfigs) throws AppException;
    SubscriptionConfigs updateSubscriptionConfig(Long id, SubscriptionConfigs subscriptionConfigs) throws AppException;
    SubscriptionConfigs deleteSubscriptionConfig(Cycles cycle, Long id) throws AppException;

    //SubscriptionCriteria
   // List<SubscriptionCriteriaConfigResponseDTO> getAllSubscriptionCriteriaDisabled();

    List<SubscriptionCriteriaConfigResponseDTO> getAllSubscriptionCriteriaDisabled(Cycles cycle);

    List<SubscriptionCriteriaConfigs> getSubscriptionCriteriaEnabled();
    List<SubscriptionCriteriaConfigResponseDTO> getSubscriptionCriteriaEnabled(Cycles cycle);
    SubscriptionCriteriaConfigs getSubscriptionCriteriaById(Long id);
    SubscriptionCriteriaConfigs getSubscriptionCriteriaByCycleAndId(Cycles cycle, Long id);
    SubscriptionCriteriaConfigs getSubscriptionCriteriaByIdAndSubscription(Long id,SubscriptionConfigs subscriptionConfig);
    SubscriptionCriteriaConfigs saveSubscriptionCriteria(SubscriptionCriteriaConfigs subscriptionCriteria) throws AppException;
    SubscriptionCriteriaConfigs updateSubscriptionCriteria(Long id, SubscriptionCriteriaConfigs subscriptionCriteriaConfigs) throws AppException;
    SubscriptionCriteriaConfigs deleteSubscriptionCriteria(Long id) throws AppException;
    SubscriptionCriteriaConfigs deleteSubscriptionCriteria(Cycles cycle, Long id) throws AppException;
    //Form
    List<SubscriptionFormConfigs> getAllSubscriptionFormCriteriaDisabled();
    List<SubscriptionFormConfigs> getSubscriptionFormCriteriaEnabled();
    SubscriptionFormConfigs saveSubscriptionFormCriteria(SubscriptionFormConfigs subscriptionFormConfigs) throws AppException;
    SubscriptionFormConfigs updateSubscriptionFormCriteria(Long id, SubscriptionFormConfigs subscriptionFormConfigs) throws AppException;
    SubscriptionFormConfigs deleteSubscriptionFormCriteria(Long id) throws AppException;
    SubscriptionFormConfigs deleteSubscriptionFormCriteria(Cycles cycle, Long id) throws AppException;
}
