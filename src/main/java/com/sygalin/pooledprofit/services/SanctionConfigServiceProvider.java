package com.sygalin.pooledprofit.services;

import com.sygalin.pooledprofit.configurations.AppException;
import com.sygalin.pooledprofit.configurations.SanctionConfigType;
import com.sygalin.pooledprofit.dao.SanctionConfigDAO;
import com.sygalin.pooledprofit.entities.Cycles;
import com.sygalin.pooledprofit.entities.SanctionConfigs;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@AllArgsConstructor
public class SanctionConfigServiceProvider implements SanctionConfigService{
    private SanctionConfigDAO sanctionConfigDao;

    @Override
    @Transactional(readOnly = true)
    public List<SanctionConfigs> getAllDisabled(Cycles cycle) {
        return getSanctionDisabled(cycle);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SanctionConfigs> getEnabled(Cycles cycle) {
        return getSanctionEnabled(cycle);
    }

    @Override
    @Transactional
    public SanctionConfigs save(SanctionConfigs sanctionConfig) throws AppException {
        try {
            Cycles cycle = sanctionConfig.getCycle();
            if (activeSanctionConfigExists(cycle, sanctionConfig.getSanctionConfigType())) {
                throw new IllegalStateException("The "+sanctionConfig.getSanctionConfigType().toString()+" sanction configuration already exist.");
            }else{
                sanctionConfig.setCreateAt(LocalDateTime.now());
                return sanctionConfigDao.save(sanctionConfig);
            }
        } catch (Exception e) {
            e.printStackTrace();
            throw new AppException(e.getLocalizedMessage(), HttpStatus.INTERNAL_SERVER_ERROR.value());
        }
    }

    @Override
    @Transactional
    public SanctionConfigs update(Long id, SanctionConfigs sanctionConfigs) {
        try {
            SanctionConfigs existingConfig = existingSanctionConfig(sanctionConfigs.getCycle(),id);
            if (existingConfig!=null) {
                existingConfig.setActive(false);
                existingConfig.setUpdateAt(LocalDateTime.now());
                sanctionConfigDao.save(existingConfig);

                sanctionConfigs.setCreateAt(LocalDateTime.now());
                return sanctionConfigDao.save(sanctionConfigs);
            } else {
                throw new IllegalStateException("Sanction configuration not found.");
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    @Transactional
    public SanctionConfigs delete(Cycles cycle, Long id) throws AppException {
        try {
            SanctionConfigs config = existingSanctionConfig(cycle,id);
            if (config!=null) {
                config.setActive(false);
                config.setDeleteAt(LocalDateTime.now());
                return sanctionConfigDao.save(config);
            } else {
                throw new IllegalStateException("Sanction configuration not found.");
            }
        } catch (Exception e) {
            throw new AppException(e.getLocalizedMessage(), HttpStatus.INTERNAL_SERVER_ERROR.value());
        }
    }
    @Transactional(readOnly = true)
    protected boolean activeSanctionConfigExists(Cycles cycle, SanctionConfigType sanctionConfigType) {
        return !sanctionConfigDao.findByCycleAndSanctionConfigTypeAndActiveTrue(cycle, sanctionConfigType).isEmpty();
    }
    @Transactional(readOnly = true)
    protected SanctionConfigs existingSanctionConfig(Cycles cycle, Long id){
        return sanctionConfigDao.findByCycleAndSanctionConfigId(cycle,id);
    }
    @Transactional(readOnly = true)
    protected List<SanctionConfigs> getSanctionDisabled(Cycles cycle) {
        return sanctionConfigDao.findByCycleAndActiveFalse(cycle);
    }
    @Transactional(readOnly = true)
    protected List<SanctionConfigs> getSanctionEnabled(Cycles cycle) {
        return sanctionConfigDao.findByCycleAndActiveTrue(cycle);
    }
}
