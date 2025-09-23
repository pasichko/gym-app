package com.epam.trainerworkload.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Entity
@NoArgsConstructor
public class TrainerWorkload {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String trainerUsername;
    private String trainerFirstName;
    private String trainerLastName;
    private boolean isActive;
    @Column(name = "yearr")
    private int year;
    @Column(name = "monthh")
    private int month;
    private int totalDuration;

    public TrainerWorkload(String trainerUsername,
                           String trainerFirstName,
                           String trainerLastName,
                           boolean isActive,
                           int year,
                           int month,
                           int i) {
        this.trainerUsername = trainerUsername;
        this.trainerFirstName = trainerFirstName;
        this.trainerLastName = trainerLastName;
        this.isActive = isActive;
        this.year = year;
        this.month = month;
        this.totalDuration = i;
    }
}