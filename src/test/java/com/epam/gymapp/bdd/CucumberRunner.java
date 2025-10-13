package com.epam.gymapp.bdd;

import io.cucumber.junit.Cucumber;
import io.cucumber.junit.CucumberOptions;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;

@RunWith(Cucumber.class)
@CucumberOptions(
        features = "classpath:features",
        glue = "com.epam.gymapp.bdd",
        plugin = {"pretty", "json:target/cucumber-report.json"})
@SpringBootTest
public class CucumberRunner {
}
