package com.sygalin.pooledprofit.services;

import com.sygalin.pooledprofit.configurations.AppException;
import com.sygalin.pooledprofit.configurations.SubscriptionConfigType;
import com.sygalin.pooledprofit.dao.SubscriptionFormCriteriaDAO;
import com.sygalin.pooledprofit.dao.SubscriptionConfigDAO;
import com.sygalin.pooledprofit.dao.SubscriptionCriteriaDAO;
import com.sygalin.pooledprofit.dto.SubscriptionCriteriaConfigResponseDTO;
import com.sygalin.pooledprofit.dto.SubscriptionFormConfigResponseDTO;
import com.sygalin.pooledprofit.entities.*;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
@Transactional
public class SubscriptionConfigServiceProvider implements SubscriptionConfigService{
    private SubscriptionConfigDAO subscriptionConfigDao;
    private SubscriptionCriteriaDAO subscriptionCriteriaDao;
    private SubscriptionFormCriteriaDAO subscriptionFormCriteriaDao;

    @Override
    public List<SubscriptionConfigs> getAllSubscriptionConfigDisabled(Cycles cycle) {
        return getSubscriptionConfigDisabled(cycle);
    }

    @Override
    public SubscriptionConfigs getSubscriptionConfigEnabled(Cycles cycle) {
        return getSubscriptionEnabled(cycle);
    }

    @Override
    public SubscriptionConfigs getSubscriptionConfigById(Long id) {
        return subscriptionConfigDao.findById(id).orElseThrow();
    }
    @Override
    public SubscriptionConfigs getSubscriptionConfigByCycleAndId(Cycles cycle, Long id) {
        SubscriptionConfigs subscriptionConfig = subscriptionConfigDao.findByCycleAndSubscriptionConfigIdAndActiveTrue(cycle,id);
        if (subscriptionConfig!=null) {
            return subscriptionConfig;
        }else{
            throw new IllegalStateException("Subscription configuration not found.");
        }
    }

    @Override
    public SubscriptionConfigs saveSubscriptionConfig(SubscriptionConfigs subscriptionConfig) throws AppException{
        try {
            if (activeSubscriptionConfigExists(subscriptionConfig.getCycle(), subscriptionConfig.getSubscriptionConfigType())) {

                throw new IllegalStateException("The "+ subscriptionConfig.getSubscriptionConfigType().toString() +" subscription configuration already exist.");
            }else{
                subscriptionConfig.setCreateAt(LocalDateTime.now());
                subscriptionConfig.setActive(true);
                return subscriptionConfigDao.save(subscriptionConfig);
            }
        } catch (Exception e) {
            e.printStackTrace();
            throw new AppException(e.getLocalizedMessage(),HttpStatus.INTERNAL_SERVER_ERROR.value());
        }
    }

    @Override
    public SubscriptionConfigs updateSubscriptionConfig(Long id, SubscriptionConfigs subscriptionConfigs) throws AppException {
        try {
            SubscriptionConfigs existingConfig = existingSubscriptionConfig(subscriptionConfigs.getCycle(),id);
            if (existingConfig != null) {
                existingConfig.setActive(false);
                existingConfig.setUpdateAt(LocalDateTime.now());
                subscriptionConfigDao.save(existingConfig);
                return subscriptionConfigDao.save(subscriptionConfigs);
            } else {
                throw new IllegalStateException("Subscription configuration not found.");
            }
        } catch (Exception e) {
            throw new AppException(e.getLocalizedMessage(),HttpStatus.INTERNAL_SERVER_ERROR.value());
        }
    }

    @Override
    public SubscriptionConfigs deleteSubscriptionConfig(Cycles cycle, Long id) throws AppException {
        try {
            SubscriptionConfigs config = existingSubscriptionConfig(cycle,id);
            if (config != null) {
                config.setActive(false);
                config.setDeleteAt(LocalDateTime.now());
                return subscriptionConfigDao.save(config);
            } else {
                throw new IllegalStateException("Subscription configuration not found.");
            }
        } catch (Exception e) {
            throw new AppException(e.getLocalizedMessage(), HttpStatus.INTERNAL_SERVER_ERROR.value());
        }
    }

    @Override
    public List<SubscriptionCriteriaConfigResponseDTO> getAllSubscriptionCriteriaDisabled(Cycles cycle) {
        List<Object[]> results = subscriptionCriteriaDao.findAllSubscriptionCriteriaWithCycles(cycle, false);
        if (!results.isEmpty()) {
            return findSubscriptionCriteriaWithCycleMapper(results);
        }else{
            throw new IllegalStateException("Subscription configuration not found.");
        }
    }

    @Override
    public List<SubscriptionCriteriaConfigs> getSubscriptionCriteriaEnabled() {
        return subscriptionCriteriaDao.findByActiveTrue();
    }
    @Override
    public List<SubscriptionCriteriaConfigResponseDTO> getSubscriptionCriteriaEnabled(Cycles cycle) {
        List<Object[]> results = subscriptionCriteriaDao.findAllSubscriptionCriteriaWithCycles(cycle, true);
        if (!results.isEmpty()) {
            return findSubscriptionCriteriaWithCycleMapper(results);
        }else{
            throw new IllegalStateException("Subscription configuration not found.");
        }
    }
    @Override
    public SubscriptionCriteriaConfigs getSubscriptionCriteriaById(Long id) {
        return subscriptionCriteriaDao.findById(id).orElseThrow();
    }
    @Override
    public SubscriptionCriteriaConfigs getSubscriptionCriteriaByCycleAndId(Cycles cycle, Long id) {
        SubscriptionCriteriaConfigs subscriptionCriteriaConfig = existingCriteriaConfig(cycle, id);
        if (subscriptionCriteriaConfig!=null) {
            return subscriptionCriteriaConfig;
        }else{
            throw new IllegalStateException("Subscription criteria configuration not found.");
        }
    }

    @Override
    public SubscriptionCriteriaConfigs getSubscriptionCriteriaByIdAndSubscription(Long id, SubscriptionConfigs subscriptionConfig) {
        System.out.println("Id "+id+" subs "+subscriptionConfig.getSubscriptionConfigId());
        return subscriptionCriteriaDao.findBySubscriptionCriteriaIdAndSubscriptionConfigAndActive(id,subscriptionConfig,true).orElseThrow();
    }

    @Override
    public SubscriptionCriteriaConfigs saveSubscriptionCriteria(SubscriptionCriteriaConfigs subscriptionCriteria) throws AppException {
        try {
            subscriptionCriteria.setCreateAt(LocalDateTime.now());
            subscriptionCriteria.setActive(true);
            return subscriptionCriteriaDao.save(subscriptionCriteria);
        } catch (Exception e) {
            throw new AppException(e.getLocalizedMessage(), HttpStatus.INTERNAL_SERVER_ERROR.value());
        }
    }

    @Override
    public SubscriptionCriteriaConfigs updateSubscriptionCriteria(Long id, SubscriptionCriteriaConfigs subscriptionCriteriaConfigs) throws AppException{
        try {
            SubscriptionCriteriaConfigs existingConfig = existingCriteriaConfig(id);
            if (existingConfig != null) {
                existingConfig.setActive(false);
                existingConfig.setUpdateAt(LocalDateTime.now());
                subscriptionCriteriaDao.save(existingConfig);
                return subscriptionCriteriaDao.save(subscriptionCriteriaConfigs);
            } else {
                throw new IllegalStateException("Subscription criteria configuration not found.");
            }
        } catch (Exception e) {
            throw new AppException(e.getLocalizedMessage(), HttpStatus.INTERNAL_SERVER_ERROR.value());
        }
    }

    @Override
    public SubscriptionCriteriaConfigs deleteSubscriptionCriteria(Long id) throws AppException{
        try {
            SubscriptionCriteriaConfigs config = existingCriteriaConfig(id);
            if (config != null) {
                config.setActive(false);
                config.setDeleteAt(LocalDateTime.now());
                return subscriptionCriteriaDao.save(config);
            } else {
                throw new IllegalStateException("Subscription criteria configuration not found.");
            }
        } catch (Exception e) {
            throw new AppException(e.getLocalizedMessage(),HttpStatus.INTERNAL_SERVER_ERROR.value());
        }
    }
    @Override
    public SubscriptionCriteriaConfigs deleteSubscriptionCriteria(Cycles cycle, Long id) throws AppException{
        try {
            SubscriptionCriteriaConfigs config = existingCriteriaConfig(cycle, id);
            if (config != null && subscriptionConfigExists(cycle)) {
                config.setActive(false);
                config.setDeleteAt(LocalDateTime.now());
                return subscriptionCriteriaDao.save(config);
            } else {
                throw new IllegalStateException("Subscription criteria configuration not found.");
            }
        } catch (Exception e) {
            throw new AppException(e.getLocalizedMessage(),HttpStatus.INTERNAL_SERVER_ERROR.value());
        }
    }

    @Override
    public List<SubscriptionFormConfigs> getAllSubscriptionFormCriteriaDisabled() {
        return subscriptionFormCriteriaDao.findByActiveFalse();
    }

    @Override
    public List<SubscriptionFormConfigs> getSubscriptionFormCriteriaEnabled() {
        return subscriptionFormCriteriaDao.findByActiveTrue();
    }

    @Override
    public SubscriptionFormConfigs saveSubscriptionFormCriteria(SubscriptionFormConfigs subscriptionFormConfigs) throws AppException {
        try {
            subscriptionFormConfigs.setCreateAt(LocalDateTime.now());
            return subscriptionFormCriteriaDao.save(subscriptionFormConfigs);
        } catch (Exception e) {
            e.printStackTrace();
            throw new AppException(e.getLocalizedMessage(), HttpStatus.INTERNAL_SERVER_ERROR.value());
        }
    }

    @Override
    public SubscriptionFormConfigs updateSubscriptionFormCriteria(Long id, SubscriptionFormConfigs subscriptionFormConfigs) throws AppException {
        try {
            SubscriptionFormConfigs existingConfig = existingFormConfig(id);
            if (existingConfig!=null) {
                existingConfig.setActive(false);
                existingConfig.setUpdateAt(LocalDateTime.now());
                subscriptionFormCriteriaDao.save(existingConfig);
                return subscriptionFormCriteriaDao.save(subscriptionFormConfigs);

            } else {
                throw new IllegalStateException("Subscription form configuration not found.");
            }
        } catch (Exception e) {
            throw new AppException(e.getLocalizedMessage(), HttpStatus.INTERNAL_SERVER_ERROR.value());
        }
    }

    @Override
    public SubscriptionFormConfigs deleteSubscriptionFormCriteria(Long id) throws AppException{
        try {
            SubscriptionFormConfigs config= existingFormConfig(id);
            if (config!=null) {
                config.setActive(false);
                config.setDeleteAt(LocalDateTime.now());
                return subscriptionFormCriteriaDao.save(config);
            } else {
                throw new IllegalStateException("Subscription form configuration not found.");
            }
        } catch (Exception e) {
            throw new AppException(e.getLocalizedMessage(), HttpStatus.INTERNAL_SERVER_ERROR.value());
        }
    }
    @Override
    public SubscriptionFormConfigs deleteSubscriptionFormCriteria(Cycles cycle, Long id) throws AppException{
        try {
            SubscriptionFormConfigs config= existingFormConfig(cycle, id);
            //&& subscriptionCriteriaConfigExists(cycle)
            if (config!=null) {
                config.setActive(false);
                config.setDeleteAt(LocalDateTime.now());
                return subscriptionFormCriteriaDao.save(config);
            } else {
                throw new IllegalStateException("Subscription form configuration not found.");
            }
        } catch (Exception e) {
            throw new AppException(e.getLocalizedMessage(), HttpStatus.INTERNAL_SERVER_ERROR.value());
        }
    }

    protected boolean activeSubscriptionConfigExists(Cycles cycle, SubscriptionConfigType subscriptionConfigType) {
        return !subscriptionConfigDao.findByCycleAndSubscriptionConfigTypeAndActiveTrue(cycle, subscriptionConfigType).isEmpty();
    }
    protected SubscriptionConfigs existingSubscriptionConfig(Cycles cycle, Long id) {
        return subscriptionConfigDao.findByCycleAndSubscriptionConfigId(cycle,id);
    }
    protected SubscriptionFormConfigs existingFormConfig(Long id){
        return subscriptionFormCriteriaDao.findById(id).orElseThrow();
    }
    protected SubscriptionFormConfigs existingFormConfig(Cycles cycle, Long id){
        return subscriptionFormCriteriaDao.findSubscriptionFormByCycleAndFormId(cycle, id);
    }
    protected boolean subscriptionCriteriaConfigExists(Cycles cycle){
        return subscriptionFormCriteriaDao.subscriptionCriteriaConfigExistsByCycle(cycle);
    }
    protected boolean subscriptionConfigExists(Cycles cycle){
        return !subscriptionCriteriaDao.subscriptionConfigExistsByCycle(cycle).isEmpty();
    }
    protected SubscriptionCriteriaConfigs existingCriteriaConfig(Long id) {
        return subscriptionCriteriaDao.findById(id).orElseThrow();
    }
    protected SubscriptionCriteriaConfigs existingCriteriaConfig(Cycles cycle, Long id) {
        return subscriptionCriteriaDao.findSubscriptionCriteriaByCycleAndId(cycle, id);
    }
    protected SubscriptionConfigs getSubscriptionEnabled(Cycles cycle) {
        return subscriptionConfigDao.findByCycleAndActiveTrue(cycle);
    }
    protected List<SubscriptionConfigs> getSubscriptionConfigDisabled(Cycles cycle) {
        return subscriptionConfigDao.findByCycleAndActiveFalse(cycle);
    }
    protected List<SubscriptionCriteriaConfigs> getSubscriptionCriteriaDisabled() {
        return subscriptionCriteriaDao.findByActiveFalse();
    }
    protected List<SubscriptionCriteriaConfigResponseDTO> findSubscriptionCriteriaWithCycleMapper(List<Object[]> subscriptionCriteria) {
        Map<SubscriptionCriteriaConfigs, List<SubscriptionFormConfigs>> subscriptionCriteriaMap =
                subscriptionCriteria.stream()
                        .collect(Collectors.groupingBy(
                                result -> (SubscriptionCriteriaConfigs) result[0],
                                Collectors.mapping(
                                        result -> (SubscriptionFormConfigs) result[1],
                                        Collectors.filtering(c -> c != null, Collectors.toList())
                                )
                        ));

        return subscriptionCriteriaMap.entrySet().stream()
                .map(entry -> {
                    SubscriptionCriteriaConfigs subscriptionCriteriaConfig = entry.getKey();
                    List<SubscriptionFormConfigs> subscriptionFormConfig = entry.getValue();
                    SubscriptionCriteriaConfigResponseDTO subscriptionCriteriaConfigResponseDTO = new SubscriptionCriteriaConfigResponseDTO();
                    subscriptionCriteriaConfigResponseDTO.setSubscriptionConfigId(subscriptionCriteriaConfig.getSubscriptionCriteriaId());
                    subscriptionCriteriaConfigResponseDTO.setLabel(subscriptionCriteriaConfig.getLabel());
                    subscriptionCriteriaConfigResponseDTO.setSubscriptionConfigId(subscriptionCriteriaConfig.getSubscriptionConfig().getSubscriptionConfigId());
                    List<SubscriptionFormConfigResponseDTO> subscriptionCriteriaConfigResponse = subscriptionFormConfig.stream()
                            .map(c -> SubscriptionFormConfigResponseDTO.builder()
                                    .formId(c.getFormId())
                                    .subscriptionFormType(c.getSubscriptionFormType())
                                    .field(c.getField())
                                    .weight(c.getWeight())
                                    .Required(c.isRequired())
                                    .joinedFile(c.getJoinedFile())
                                    .build())
                            .collect(Collectors.toList());
                    subscriptionCriteriaConfigResponseDTO.setSubscriptionFormConfig(subscriptionCriteriaConfigResponse);

                    return subscriptionCriteriaConfigResponseDTO;
                })
                .collect(Collectors.toList());
    }
}
