package com.epam.gymapp.entity;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.time.Duration;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@ToString
public class Training {
    private Trainee trainee;
    private Trainer trainer;
    private String name;
    private Type type;
    private LocalDate date;
    private Duration duration;

    public Training(Trainee trainee,
                    Trainer trainer,
                    String name,
                    Type type,
                    LocalDate date,
                    Duration duration) {
        this.trainee = trainee;
        this.trainer = trainer;
        this.name = name;
        this.type = type;
        this.date = date;
        this.duration = duration;
    }
}
