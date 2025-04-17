package com.sygalin.pooledprofit.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "types_of_tontines",schema = "PUBLIC")
@AllArgsConstructor
@NoArgsConstructor
@Data
public class TypesOfTontines {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "type_of_tontine_id")
    private Long typeOfTontineId;
    @Column(name = "label")
    private String label;
    @Column(name = "description")
    private String description;
}
