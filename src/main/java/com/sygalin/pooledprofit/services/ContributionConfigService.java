package com.sygalin.pooledprofit.services;

import com.sygalin.pooledprofit.configurations.AppException;
import com.sygalin.pooledprofit.entities.AuctionConfigs;
import com.sygalin.pooledprofit.entities.ContributionConfigs;
import com.sygalin.pooledprofit.entities.Cycles;

import java.util.List;

public interface ContributionConfigService {
    List<ContributionConfigs> getAllDisabled(Cycles cycle);
    ContributionConfigs getEnabled(Cycles cycle);
    ContributionConfigs save(ContributionConfigs contributionConfigs) throws AppException;
    ContributionConfigs update(Long id, ContributionConfigs contributionConfigs) throws AppException;
    ContributionConfigs delete(Cycles cycle, Long id) throws AppException;
}
