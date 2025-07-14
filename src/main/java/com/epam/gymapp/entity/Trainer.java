package com.epam.gymapp.entity;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@NoArgsConstructor
@ToString
public class Trainer extends User{
    private String specialization;
    private long userId;

    public Trainer(String firstName,
                   String lastName,
                   boolean isActive,
                   String specialization,
                   long userId) {
        super(firstName, lastName, isActive);
        this.specialization = specialization;
        this.userId = userId;
    }
}
