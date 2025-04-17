package com.sygalin.pooledprofit.dao;

import com.sygalin.pooledprofit.entities.Participants;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ParticipantDAO extends JpaRepository<Participants,String> {
    Participants findByEmailOrObjectId(String email,String objectId);
}
