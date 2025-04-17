package com.sygalin.pooledprofit.services;

import com.sygalin.pooledprofit.configurations.AppException;
import com.sygalin.pooledprofit.dao.SubscriptionFormCriteriaDAO;
import com.sygalin.pooledprofit.dao.SubscriptionConfigDAO;
import com.sygalin.pooledprofit.dao.SubscriptionCriteriaDAO;
import com.sygalin.pooledprofit.entities.*;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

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
    public SubscriptionConfigs saveSubscriptionConfig(SubscriptionConfigs subscriptionConfig) throws AppException{
        try {
            if (activeSubscriptionConfigExists(subscriptionConfig.getCycle())) {
                throw new IllegalStateException("A configuration already exist");
            }else{
                subscriptionConfig.setCreateAt(LocalDateTime.now());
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
                throw new IllegalStateException("The update is impossible");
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
                throw new IllegalStateException("Configuration not found");
            }
        } catch (Exception e) {
            throw new AppException(e.getLocalizedMessage(), HttpStatus.INTERNAL_SERVER_ERROR.value());
        }
    }

    @Override
    public List<SubscriptionCriteriaConfigs> getAllSubscriptionCriteriaDisabled() {
        return getSubscriptionCriteriaDisabled();
    }

    @Override
    public List<SubscriptionCriteriaConfigs> getSubscriptionCriteriaEnabled() {
        return subscriptionCriteriaDao.findByActiveTrue();
    }

    @Override
    public SubscriptionCriteriaConfigs getSubscriptionCriteriaById(Long id) {
        return subscriptionCriteriaDao.findById(id).orElseThrow();
    }

    @Override
    public SubscriptionCriteriaConfigs saveSubscriptionCriteria(SubscriptionCriteriaConfigs subscriptionCriteria) throws AppException {
        try {
            if (activeSubscriptionCriteriaConfigExists()) {
                throw new IllegalStateException("A configuration already exist");
            }else{
                subscriptionCriteria.setCreateAt(LocalDateTime.now());
                return subscriptionCriteriaDao.save(subscriptionCriteria);
            }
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
                throw new IllegalStateException("The update is not possible");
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
                throw new IllegalStateException("Configuration not found");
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
            if (!activeFormConfigExists()) {
                subscriptionFormConfigs.setCreateAt(LocalDateTime.now());
                return subscriptionFormCriteriaDao.save(subscriptionFormConfigs);
            }else{
                throw new IllegalStateException("A configuration already exist");
            }
        } catch (Exception e) {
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
                throw new IllegalStateException("The update is not possible");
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
                throw new IllegalStateException("Configuration not found");
            }
        } catch (Exception e) {
            throw new AppException(e.getLocalizedMessage(), HttpStatus.INTERNAL_SERVER_ERROR.value());
        }
    }

    protected boolean activeSubscriptionConfigExists(Cycles cycle) {
        return subscriptionConfigDao.findByCycleAndActiveTrue(cycle) != null;
    }
    protected boolean activeSubscriptionCriteriaConfigExists() {
        return subscriptionCriteriaDao.findByActiveTrue() != null;
    }
    protected boolean activeFormConfigExists() {
        return subscriptionFormCriteriaDao.findByActiveTrue() != null;
    }
    protected SubscriptionConfigs existingSubscriptionConfig(Cycles cycle, Long id) {
        return subscriptionConfigDao.findByCycleAndSubscriptionConfigId(cycle,id);
    }
    protected SubscriptionFormConfigs existingFormConfig(Long id){
        return subscriptionFormCriteriaDao.findById(id).orElseThrow();
    }
    protected SubscriptionCriteriaConfigs existingCriteriaConfig(Long id) {
        return subscriptionCriteriaDao.findById(id).orElseThrow();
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
}
