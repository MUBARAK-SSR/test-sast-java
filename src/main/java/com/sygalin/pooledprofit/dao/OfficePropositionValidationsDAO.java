package com.sygalin.pooledprofit.dao;

import com.sygalin.pooledprofit.entities.OfficePropositionValidations;
import com.sygalin.pooledprofit.entities.OfficePropositions;
import com.sygalin.pooledprofit.entities.Offices;
import com.sygalin.pooledprofit.entities.Subscribers;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface OfficePropositionValidationsDAO extends JpaRepository<OfficePropositionValidations,Long> {
    int countByOfficeAndValidated(Offices office,boolean isValidated);
    @Query("SELECT opv.office.officeId, COUNT(opv) as validationCount FROM OfficePropositionValidations opv WHERE opv.validated = true AND opv.office IN :offices GROUP BY opv.office")
    List<Object[]> countValidationsByOffices(@Param("offices") List<Offices> offices);
    List<OfficePropositionValidations> findBySubscriberAndOfficeProposition(Subscribers subscriber, OfficePropositions officeProposition);
}
