package com.sygalin.pooledprofit.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Data
@Table(name = "offices",schema = "PUBLIC")
public class Offices {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "office_id")
    private Long officeId;
    @Column(name = "workstation_label")
    private String workstationLabel;
    @Column(name = "level")
    private int level;
    @Column(name = "is_head")
    private boolean head;
    @Column(name = "is_active")
    private boolean active;
    @Column(name = "is_come_from_system")
    private boolean comeFromSystem=false;
    @ManyToOne
    @JoinColumn(name = "tontine_id")
    @JsonIgnore
    private Tontines tontine;
}
