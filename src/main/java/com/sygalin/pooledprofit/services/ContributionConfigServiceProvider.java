package com.sygalin.pooledprofit.services;

import com.sygalin.pooledprofit.configurations.AppException;
import com.sygalin.pooledprofit.dao.ContributionConfigDAO;
import com.sygalin.pooledprofit.entities.ContributionConfigs;
import com.sygalin.pooledprofit.entities.Cycles;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;

@Service
@AllArgsConstructor
@Transactional
public class ContributionConfigServiceProvider implements ContributionConfigService{
    private ContributionConfigDAO contributionConfigDao;

    @Override
    public List<ContributionConfigs> getAllDisabled(Cycles cycle) {
        return contributionConfigDao.findByCycleAndActiveFalse(cycle);
    }

    @Override
    public ContributionConfigs getEnabled(Cycles cycle) {
        return contributionConfigDao.findByCycleAndActiveTrue(cycle);
    }

    @Override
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
    protected boolean activeContributionConfigExists(Cycles cycle) {
        return contributionConfigDao.findByCycleAndActiveTrue(cycle) != null;
    }
    protected ContributionConfigs existingContributionConfig(Cycles cycle, Long id){
        return contributionConfigDao.findByCycleAndContributionConfigId(cycle,id);
    }
}
