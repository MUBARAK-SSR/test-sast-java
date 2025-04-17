package com.sygalin.pooledprofit.dao;

import com.sygalin.pooledprofit.entities.TransactionRequestToJoin;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TransactionRequestToJoinDAO extends JpaRepository<TransactionRequestToJoin,Long> {
}
