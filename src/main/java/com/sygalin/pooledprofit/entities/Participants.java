package com.sygalin.pooledprofit.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@AllArgsConstructor @NoArgsConstructor
@Data
@Table(name = "user_participants",schema = "PUBLIC")
public class Participants {
    @Id
    @Column(name = "object_id")
    private String objectId;
    @Column(name = "email",unique = true)
    private String email;
    @Column(name = "complet_name")
    private String completName;
    @Column(name = "longitude")
    private float longitude;
    @Column(name = "latitude")
    private float latitude;
}
