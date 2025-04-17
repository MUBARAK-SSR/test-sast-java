package com.sygalin.pooledprofit.dao;

import com.sygalin.pooledprofit.entities.Operators;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OperatorDAO extends JpaRepository<Operators,Long> {
}
