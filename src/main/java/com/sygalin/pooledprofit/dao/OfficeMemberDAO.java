package com.sygalin.pooledprofit.dao;

import com.sygalin.pooledprofit.dto.OfficeMemberResponseDTO;
import com.sygalin.pooledprofit.entities.ExercisePeriod;
import com.sygalin.pooledprofit.entities.OfficeMembers;
import com.sygalin.pooledprofit.entities.Tontines;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface OfficeMemberDAO extends JpaRepository<OfficeMembers,String> {
    @Query("SELECT new com.sygalin.pooledprofit.dto.OfficeMemberResponseDTO(om.office.officeId,om.office.workstationLabel,om.office.level,om.office.head,om.subscriber,om.subscriber.user) FROM OfficeMembers om WHERE  om.exercisePeriod=:y")
    List<OfficeMemberResponseDTO> selectAll(@Param("y") ExercisePeriod exercisePeriod);
}
