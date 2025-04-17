package com.sygalin.pooledprofit.dao;

import com.sygalin.pooledprofit.entities.ExercisePeriod;
import com.sygalin.pooledprofit.entities.Tontines;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ExercisePeriodDAO extends JpaRepository<ExercisePeriod,String> {
    ExercisePeriod findByTontineAndEndDateIsNull(Tontines tontine);
    ExercisePeriod findByExercisePeriodNiuAndTontine(String id,Tontines tontine);

}
