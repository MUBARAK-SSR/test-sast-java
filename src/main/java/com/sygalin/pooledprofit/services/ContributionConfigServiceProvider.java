package com.sygalin.pooledprofit.services;

import com.sygalin.pooledprofit.configurations.AppException;
import com.sygalin.pooledprofit.dao.ContributionConfigDAO;
import com.sygalin.pooledprofit.entities.ContributionConfigs;
import com.sygalin.pooledprofit.entities.Cycles;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@AllArgsConstructor
public class ContributionConfigServiceProvider implements ContributionConfigService{
    private ContributionConfigDAO contributionConfigDao;

    @Override
    @Transactional(readOnly = true)
    public List<ContributionConfigs> getAllDisabled(Cycles cycle) {
        return contributionConfigDao.findByCycleAndActiveFalse(cycle);
    }

    @Override
    @Transactional(readOnly = true)
    public ContributionConfigs getEnabled(Cycles cycle) {
        return contributionConfigDao.findByCycleAndActiveTrue(cycle);
    }

    @Override
    @Transactional
    public ContributionConfigs save(ContributionConfigs contributionConfigs)  throws AppException {
        try {
            Cycles cycle = contributionConfigs.getCycle();
            if (contributionConfigs.isActive() && activeContributionConfigExists(cycle)) {
                throw new IllegalStateException("Contribution configuration already exists.");
            }
        }catch (Exception e) {
            e.printStackTrace();
            throw new AppException(e.getLocalizedMessage(), HttpStatus.INTERNAL_SERVER_ERROR.value());
        }
        contributionConfigs.setCreateAt(LocalDateTime.now());
        return contributionConfigDao.save(contributionConfigs);
    }


    @Override
    @Transactional
    public ContributionConfigs delete(Cycles cycle, Long id) throws AppException {
        try {
            ContributionConfigs config = existingContributionConfig(cycle, id);
            if (config!=null) {
                config.setActive(false);
                config.setDeleteAt(LocalDateTime.now());
                return contributionConfigDao.save(config);
            } else {
                throw new IllegalStateException("Contribution configuration not found.");
            }
        } catch (Exception e) {
            throw new AppException(e.getLocalizedMessage(), HttpStatus.INTERNAL_SERVER_ERROR.value());
        }
    }

    @Override
    @Transactional
    public ContributionConfigs update(Long id, ContributionConfigs contributionConfigs) throws AppException {
        try {
            ContributionConfigs existingConfig = existingContributionConfig(contributionConfigs.getCycle(), id);
            if (existingConfig!=null) {
                existingConfig.setActive(false);
                existingConfig.setUpdateAt(LocalDateTime.now());
                contributionConfigDao.save(existingConfig);

                contributionConfigs.setCreateAt(LocalDateTime.now());
                return contributionConfigDao.save(contributionConfigs);

            } else {
                throw new IllegalArgumentException("Contribution configuration not found.");
            }
        } catch (Exception e) {
            throw new AppException(e.getLocalizedMessage(), HttpStatus.INTERNAL_SERVER_ERROR.value());
        }
    }
    @Transactional(readOnly = true)
    protected boolean activeContributionConfigExists(Cycles cycle) {
        return contributionConfigDao.findByCycleAndActiveTrue(cycle) != null;
    }
    @Transactional(readOnly = true)
    protected ContributionConfigs existingContributionConfig(Cycles cycle, Long id){
        return contributionConfigDao.findByCycleAndContributionConfigId(cycle,id);
    }
}
