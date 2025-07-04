package com.epam.gymapp.entity;

import com.epam.gymapp.util.Utils;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class User {
    private String firstName;
    private String lastName;
    private String username;
    private String password;
    private boolean isActive;

    public User(String firstName,
                String lastName,
                boolean isActive) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.username = firstName + "." + lastName;
        this.password = Utils.generatePassword();
        this.isActive = isActive;
    }
}
