package com.epam.gymapp.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "trainers")
@Getter
@Setter
@NoArgsConstructor
@ToString
public class Trainer extends User{
    @ManyToOne
    @JoinColumn(name = "type_id")
    private TrainingType specialization;

    @ManyToMany(mappedBy = "trainers", fetch = FetchType.EAGER)
    @ToString.Exclude
    private Set<Trainee> trainees = new HashSet<>();

    public Trainer(String firstName,
                   String lastName,
                   boolean isActive,
                   TrainingType specialization) {
        super(firstName, lastName, isActive);
        this.specialization = specialization;
    }
}
