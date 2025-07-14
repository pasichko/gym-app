package com.epam.gymapp.entity;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@ToString
public class Trainee extends User{
    private LocalDate dateOfBirth;
    private String address;
    private long userId;

    public Trainee(String firstName,
                   String lastName,
                   boolean isActive,
                   LocalDate dateOfBirth,
                   String address,
                   long userId) {
        super(firstName, lastName, isActive);
        this.dateOfBirth = dateOfBirth;
        this.address = address;
        this.userId = userId;
    }
}
