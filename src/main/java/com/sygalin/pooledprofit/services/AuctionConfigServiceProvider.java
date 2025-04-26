package com.sygalin.pooledprofit.services;

import com.sygalin.pooledprofit.configurations.AppException;
import com.sygalin.pooledprofit.configurations.AuctionConfigType;
import com.sygalin.pooledprofit.dao.AuctionConfigDAO;
import com.sygalin.pooledprofit.entities.AuctionConfigs;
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
public class AuctionConfigServiceProvider implements AuctionConfigService{
    private AuctionConfigDAO auctionConfigDao;

    @Override
    public List<AuctionConfigs> getAllDisabled(Cycles cycle) {
       return getAuctionConfigDisabled(cycle);
    }

    @Override
    public List<AuctionConfigs> getEnabled(Cycles cycle) {
        return getAuctionConfigEnabled(cycle);
    }

    @Override
    public AuctionConfigs save(AuctionConfigs auctionConfigs) throws AppException {
        try {
            Cycles cycle = auctionConfigs.getCycle();
            System.out.println("Auction type "+auctionConfigs.getAuctionConfigType());
            if (activeAuctionConfigExists(cycle, auctionConfigs.getAuctionConfigType())) {
                throw new IllegalStateException("The "+ auctionConfigs.getAuctionConfigType().toString() +" auction configuration already exists.");
            }
            auctionConfigs.setCreateAt(LocalDateTime.now());
            return auctionConfigDao.save(auctionConfigs);
        } catch (Exception e) {
            e.printStackTrace();
            throw new AppException(e.getLocalizedMessage(), HttpStatus.INTERNAL_SERVER_ERROR.value());
        }
    }



    @Override
    public AuctionConfigs update(Long id, AuctionConfigs auctionConfigs) throws AppException {
        try {
            AuctionConfigs existingConfig = existingAuctionConfig(auctionConfigs.getCycle(),id);
            if (existingConfig!=null) {
                existingConfig.setActive(false);
                existingConfig.setUpdateAt(LocalDateTime.now());
                auctionConfigDao.save(existingConfig);

                auctionConfigs.setCreateAt(LocalDateTime.now());
                return auctionConfigDao.save(auctionConfigs);
            }else{
                throw new IllegalStateException("Auction configuration not found.");
            }
        } catch (Exception e) {
            throw new AppException(e.getLocalizedMessage(), HttpStatus.INTERNAL_SERVER_ERROR.value());
        }

    }

    @Override
    public AuctionConfigs delete(Cycles cycle, Long id) throws AppException {
        try {
            AuctionConfigs config = existingAuctionConfig(cycle,id);
            if (config!=null) {
                config.setActive(false);
                config.setDeleteAt(LocalDateTime.now());
                return auctionConfigDao.save(config);
            }else{
                throw new IllegalStateException("Auction configuration not found.");
            }
        } catch (Exception e) {
            throw new AppException(e.getLocalizedMessage(), HttpStatus.INTERNAL_SERVER_ERROR.value());
        }
    }
    protected boolean activeAuctionConfigExists(Cycles cycle, AuctionConfigType auctionConfigType) {
        return !auctionConfigDao.findByCycleAndAuctionConfigTypeAndActiveTrue(cycle, auctionConfigType).isEmpty();
    }
    protected AuctionConfigs existingAuctionConfig(Cycles cycle, Long id){
        return auctionConfigDao.findByCycleAndAuctionConfigId(cycle,id);
    }
    protected List<AuctionConfigs> getAuctionConfigEnabled(Cycles cycle){
        return auctionConfigDao.findByCycleAndActiveTrue(cycle);
    }
    protected List<AuctionConfigs> getAuctionConfigDisabled(Cycles cycle){
        return auctionConfigDao.findByCycleAndActiveFalse(cycle);
    }
}
