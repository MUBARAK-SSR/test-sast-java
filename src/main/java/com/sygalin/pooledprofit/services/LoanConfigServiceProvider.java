package com.sygalin.pooledprofit.services;

import com.sygalin.pooledprofit.configurations.AppException;
import com.sygalin.pooledprofit.dao.LoanConfigDAO;
import com.sygalin.pooledprofit.entities.Cycles;
import com.sygalin.pooledprofit.entities.LoanConfigs;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@AllArgsConstructor
public class LoanConfigServiceProvider implements LoanConfigService{
    private LoanConfigDAO loanConfigDao;

    @Override
    @Transactional(readOnly = true)
    public List<LoanConfigs> getAllDisabled(Cycles cycle) {
        return getLoanDisabled(cycle);
    }

    @Override
    @Transactional(readOnly = true)
    public  List<LoanConfigs> getEnabled(Cycles cycle) {
        return loanConfigDao.findByCycleAndActiveTrue(cycle);
    }

    @Override
    @Transactional
    public LoanConfigs save(LoanConfigs loanConfigs) throws AppException {
        try {
            Cycles cycle = loanConfigs.getCycle();
            /*if (loanConfigs.isActive() && activeLoanConfigExists(cycle)) {
                throw new IllegalStateException("Loan configuration already exist.");
            }*/
            loanConfigs.setCreateAt(LocalDateTime.now());
            return loanConfigDao.save(loanConfigs);
        } catch (Exception e) {
            e.printStackTrace();
            throw new AppException(e.getLocalizedMessage(),HttpStatus.INTERNAL_SERVER_ERROR.value());
        }
    }

    @Override
    @Transactional
    public LoanConfigs update(Long id, LoanConfigs loanConfigs) throws AppException {
        try {
            LoanConfigs existingConfig = existingLoanConfig(loanConfigs.getCycle(),id);
            if (existingConfig!=null) {
                existingConfig.setActive(false);
                existingConfig.setUpdateAt(LocalDateTime.now());
                loanConfigDao.save(existingConfig);

                loanConfigs.setCreateAt(LocalDateTime.now());
                return loanConfigDao.save(loanConfigs);

            } else {
                throw new IllegalStateException("Loan configuration not found.");
            }
        } catch (Exception e) {
            throw new AppException(e.getLocalizedMessage(), HttpStatus.INTERNAL_SERVER_ERROR.value());
        }
    }

    @Override
    @Transactional
    public LoanConfigs delete(Cycles cycle, Long id) throws AppException {
        try {
            LoanConfigs config= existingLoanConfig(cycle,id);
            if (config!=null) {
                config.setActive(false);
                config.setDeleteAt(LocalDateTime.now());
                return loanConfigDao.save(config);
            } else {
                throw new IllegalStateException("Loan configuration not found.");
            }
        } catch (Exception e) {
            throw new AppException(e.getLocalizedMessage(), HttpStatus.INTERNAL_SERVER_ERROR.value());
        }
    }
    @Transactional(readOnly = true)
    protected boolean activeLoanConfigExists(Cycles cycle) {
        return loanConfigDao.findByCycleAndActiveTrue(cycle) != null;
    }
    @Transactional(readOnly = true)
    protected LoanConfigs existingLoanConfig(Cycles cycle, Long id){
        return loanConfigDao.findByCycleAndLoanConfigId(cycle,id);
    }
    @Transactional(readOnly = true)
    protected List<LoanConfigs> getLoanDisabled(Cycles cycle){
        return loanConfigDao.findByCycleAndActiveFalse(cycle);
    }
}
