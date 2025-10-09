package com.epam.gymapp.bdd.config;


import com.epam.gymapp.service.impl.AuthServiceImpl;
import com.epam.gymapp.service.impl.LoginAttemptServiceImpl;
import com.epam.gymapp.service.impl.TraineeServiceImpl;
import com.epam.gymapp.util.JwtUtils;
import io.cucumber.spring.CucumberContextConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.ComponentScan;


@CucumberContextConfiguration
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.DEFINED_PORT)
@AutoConfigureMockMvc
@ComponentScan(basePackages = "com.epam.gymapp")
@EnableAutoConfiguration
public class CucumberSpringConfig {
    @MockBean
    private AuthServiceImpl authServiceImpl;
    @MockBean
    private JwtUtils jwtUtils;
    @MockBean
    private LoginAttemptServiceImpl loginAttemptServiceImpl;
    @MockBean
    private TraineeServiceImpl traineeService;

}