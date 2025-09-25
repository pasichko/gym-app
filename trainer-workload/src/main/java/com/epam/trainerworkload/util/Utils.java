package com.epam.trainerworkload.util;

import java.security.SecureRandom;

public class Utils {
    private static final SecureRandom random = new SecureRandom();
    private static final String CHARACTERS_FOR_PASSWORD = "0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final short LENGTH_OF_PASSWORD = 10;

    public static String generatePassword() {
        StringBuilder password = new StringBuilder(LENGTH_OF_PASSWORD);
        for (int i = 0; i < LENGTH_OF_PASSWORD; i++) {
            int index = random.nextInt(CHARACTERS_FOR_PASSWORD.length());
            password.append(CHARACTERS_FOR_PASSWORD.charAt(index));
        }
        return password.toString();
    }

    public static String createUsername(String firstName, String lastName) {
        return firstName + "." + lastName;
    }
}
