package com.epam.gymapp.config;

import com.epam.gymapp.entity.Trainee;
import com.epam.gymapp.entity.Trainer;
import com.epam.gymapp.entity.Training;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;
import org.springframework.context.support.PropertySourcesPlaceholderConfigurer;

import java.util.HashMap;
import java.util.Map;

@Configuration
@ComponentScan(basePackages = "com.epam.gymapp")
@PropertySource("classpath:application.properties")
public class AppConfig {

    @Bean
    Map<String, Integer> usersWithSerialNumbers() {
        return new HashMap<>();
    }

    @Bean
    Map<Long, Trainee> traineeStorage() {
        return new HashMap<>();
    }

    @Bean
    Map<Long, Trainer> trainerStorage() {
        return new HashMap<>();
    }

    @Bean
    Map<Long, Training> trainingStorage() {
        return new HashMap<>();
    }

    @Bean
    public static PropertySourcesPlaceholderConfigurer propertyConfig() {
        return new PropertySourcesPlaceholderConfigurer();
    }
}
