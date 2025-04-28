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
public class SubscriptionConfigServiceProvider implements SubscriptionConfigService{
    private SubscriptionConfigDAO subscriptionConfigDao;
    private SubscriptionCriteriaDAO subscriptionCriteriaDao;
    private SubscriptionFormCriteriaDAO subscriptionFormCriteriaDao;

    @Override
    @Transactional(readOnly = true)
    public List<SubscriptionConfigs> getAllSubscriptionConfigDisabled(Cycles cycle) {
        return getSubscriptionConfigDisabled(cycle);
    }

    @Override
    @Transactional(readOnly = true)
    public SubscriptionConfigs getSubscriptionConfigEnabled(Cycles cycle) {
        return getSubscriptionEnabled(cycle);
    }

    @Override
    @Transactional(readOnly = true)
    public SubscriptionConfigs getSubscriptionConfigById(Long id) {
        return subscriptionConfigDao.findById(id).orElseThrow();
    }
    @Override
    @Transactional(readOnly = true)
    public SubscriptionConfigs getSubscriptionConfigByCycleAndId(Cycles cycle, Long id) {
        SubscriptionConfigs subscriptionConfig = subscriptionConfigDao.findByCycleAndSubscriptionConfigIdAndActiveTrue(cycle,id);
        if (subscriptionConfig!=null) {
            return subscriptionConfig;
        }else{
            throw new IllegalStateException("Subscription configuration not found.");
        }
    }

    @Override
    @Transactional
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
    @Transactional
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
    @Transactional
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
    @Transactional(readOnly = true)
    public List<SubscriptionCriteriaConfigResponseDTO> getAllSubscriptionCriteriaDisabled(Cycles cycle) {
        List<Object[]> results = subscriptionCriteriaDao.findAllSubscriptionCriteriaWithCycles(cycle, false);
        if (!results.isEmpty()) {
            return findSubscriptionCriteriaWithCycleMapper(results);
        }else{
            throw new IllegalStateException("Subscription configuration not found.");
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<SubscriptionCriteriaConfigs> getSubscriptionCriteriaEnabled() {
        return subscriptionCriteriaDao.findByActiveTrue();
    }
    @Override
    @Transactional(readOnly = true)
    public List<SubscriptionCriteriaConfigResponseDTO> getSubscriptionCriteriaEnabled(Cycles cycle) {
        List<Object[]> results = subscriptionCriteriaDao.findAllSubscriptionCriteriaWithCycles(cycle, true);
        if (!results.isEmpty()) {
            return findSubscriptionCriteriaWithCycleMapper(results);
        }else{
            throw new IllegalStateException("Subscription configuration not found.");
        }
    }
    @Override
    @Transactional(readOnly = true)
    public SubscriptionCriteriaConfigs getSubscriptionCriteriaById(Long id) {
        return subscriptionCriteriaDao.findById(id).orElseThrow();
    }
    @Override
    @Transactional(readOnly = true)
    public SubscriptionCriteriaConfigs getSubscriptionCriteriaByCycleAndId(Cycles cycle, Long id) {
        SubscriptionCriteriaConfigs subscriptionCriteriaConfig = existingCriteriaConfig(cycle, id);
        if (subscriptionCriteriaConfig!=null) {
            return subscriptionCriteriaConfig;
        }else{
            throw new IllegalStateException("Subscription criteria configuration not found.");
        }
    }

    @Override
    @Transactional(readOnly = true)
    public SubscriptionCriteriaConfigs getSubscriptionCriteriaByIdAndSubscription(Long id, SubscriptionConfigs subscriptionConfig) {
        System.out.println("Id "+id+" subs "+subscriptionConfig.getSubscriptionConfigId());
        return subscriptionCriteriaDao.findBySubscriptionCriteriaIdAndSubscriptionConfigAndActive(id,subscriptionConfig,true).orElseThrow();
    }

    @Override
    @Transactional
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
    @Transactional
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
    @Transactional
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
    @Transactional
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
    @Transactional(readOnly = true)
    public List<SubscriptionFormConfigs> getAllSubscriptionFormCriteriaDisabled() {
        return subscriptionFormCriteriaDao.findByActiveFalse();
    }

    @Override
    @Transactional(readOnly = true)
    public List<SubscriptionFormConfigs> getSubscriptionFormCriteriaEnabled() {
        return subscriptionFormCriteriaDao.findByActiveTrue();
    }

    @Override
    @Transactional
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
    @Transactional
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
    @Transactional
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
    @Transactional
    public SubscriptionFormConfigs deleteSubscriptionFormCriteria(Cycles cycle, Long id) throws AppException{
        try {
            System.out.println("cycle "+cycle.getCycleId()+" id "+id);
            SubscriptionFormConfigs config= existingFormConfig(cycle, id);
            //&& subscriptionCriteriaConfigExists(cycle)
            System.out.println("Pass to verification");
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

    @Transactional(readOnly = true)
    protected boolean activeSubscriptionConfigExists(Cycles cycle, SubscriptionConfigType subscriptionConfigType) {
        return !subscriptionConfigDao.findByCycleAndSubscriptionConfigTypeAndActiveTrue(cycle, subscriptionConfigType).isEmpty();
    }
    @Transactional(readOnly = true)
    protected SubscriptionConfigs existingSubscriptionConfig(Cycles cycle, Long id) {
        return subscriptionConfigDao.findByCycleAndSubscriptionConfigId(cycle,id);
    }
    @Transactional(readOnly = true)
    protected SubscriptionFormConfigs existingFormConfig(Long id){
        return subscriptionFormCriteriaDao.findById(id).orElseThrow();
    }
    @Transactional(readOnly = true)
    protected SubscriptionFormConfigs existingFormConfig(Cycles cycle, Long id){
        return subscriptionFormCriteriaDao.selectByCycleAndId(cycle, id);
    }
    protected boolean subscriptionCriteriaConfigExists(Cycles cycle){
        return subscriptionFormCriteriaDao.subscriptionCriteriaConfigExistsByCycle(cycle);
    }
    @Transactional(readOnly = true)
    protected boolean subscriptionConfigExists(Cycles cycle){
        return !subscriptionCriteriaDao.subscriptionConfigExistsByCycle(cycle).isEmpty();
    }
    @Transactional(readOnly = true)
    protected SubscriptionCriteriaConfigs existingCriteriaConfig(Long id) {
        return subscriptionCriteriaDao.findById(id).orElseThrow();
    }
    @Transactional(readOnly = true)
    protected SubscriptionCriteriaConfigs existingCriteriaConfig(Cycles cycle, Long id) {
        return subscriptionCriteriaDao.findSubscriptionCriteriaByCycleAndId(cycle, id);
    }
    @Transactional(readOnly = true)
    protected SubscriptionConfigs getSubscriptionEnabled(Cycles cycle) {
        return subscriptionConfigDao.findByCycleAndActiveTrue(cycle);
    }
    @Transactional(readOnly = true)
    protected List<SubscriptionConfigs> getSubscriptionConfigDisabled(Cycles cycle) {
        return subscriptionConfigDao.findByCycleAndActiveFalse(cycle);
    }
    @Transactional(readOnly = true)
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
                    subscriptionCriteriaConfigResponseDTO.setSubscriptionCriteriaId(subscriptionCriteriaConfig.getSubscriptionCriteriaId());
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
