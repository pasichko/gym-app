package com.epam.gymapp.bdd.config;


import com.epam.gymapp.messaging.TrainerWorkloadProducer;
import com.epam.gymapp.repo.TrainerRepository;
import com.epam.gymapp.service.impl.*;
import com.epam.gymapp.util.JwtUtils;
import io.cucumber.spring.CucumberContextConfiguration;
import org.mockito.Mockito;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Primary;
import org.springframework.security.core.userdetails.UserDetailsService;

@CucumberContextConfiguration
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.DEFINED_PORT)
@AutoConfigureMockMvc
@ComponentScan(basePackages = "com.epam.gymapp")
@EnableAutoConfiguration
public class CucumberConfig {
    @MockBean
    private AuthServiceImpl authServiceImpl;
    @MockBean
    private JwtUtils jwtUtils;
    @MockBean
    private LoginAttemptServiceImpl loginAttemptServiceImpl;
    @MockBean
    private TraineeServiceImpl traineeService;
    @MockBean
    private TrainerServiceImpl trainerService;
    @MockBean
    private TrainingServiceImpl trainingService;
    @MockBean
    private TrainerRepository trainerRepository;
    @MockBean
    private TrainerWorkloadProducer trainerWorkloadProducer;

    @TestConfiguration
    static class TestSecurityConfig {

        @Bean
        @Primary
        public UserDetailsService userDetailsService() {
            return Mockito.mock(UserDetailsService.class);
        }
    }
}