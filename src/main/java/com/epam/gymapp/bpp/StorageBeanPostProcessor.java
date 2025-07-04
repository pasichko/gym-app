package com.epam.gymapp.bpp;

import com.epam.gymapp.entity.Trainee;
import com.epam.gymapp.entity.Trainer;
import com.epam.gymapp.entity.User;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.util.Map;

public class StorageBeanPostProcessor implements BeanPostProcessor, ApplicationContextAware {
    private static final Logger log = LoggerFactory.getLogger(StorageBeanPostProcessor.class);
    private final ObjectMapper objectMapper;
    private ApplicationContext applicationContext;
    @Value("${init-data.trainee}")
    private String traineePath;
    @Value("${init-data.trainer}")
    private String trainerPath;

    public StorageBeanPostProcessor() {
        this.objectMapper = new ObjectMapper();
        this.objectMapper.findAndRegisterModules();
        log.info("StorageBeanPostProcessor initialized with custom ObjectMapper");
    }

    @Override
    public Object postProcessAfterInitialization(Object bean, String beanName) throws BeansException {
        return switch (beanName) {
            case "traineeStorage" -> {
                log.info("Initializing traineeStorage from '{}'", traineePath);
                initPreparedData(bean, traineePath, new TypeReference<Map<Long, Trainee>>() {});
                yield bean;
            }
            case "trainerStorage" -> {
                log.info("Initializing trainerStorage from '{}'", trainerPath);
                initPreparedData(bean, trainerPath, new TypeReference<Map<Long, Trainer>>() {});
                yield bean;
            }
            default -> bean;
        };
    }

    private <T> void initPreparedData(Object bean, String path, TypeReference<Map<Long, T>> typeRef) {
        if (bean instanceof Map<?, ?> map) {
            try (InputStream inputStream = getClass().getClassLoader().getResourceAsStream(path)) {
                if (inputStream == null) {
                    log.error("Failed to load data: file '{}' not found in classpath", path);
                    throw new FileNotFoundException("File not found: " + path);
                }

                Map<Long, T> prepared = objectMapper.readValue(inputStream, typeRef);
                Map<Long, T> storage = (Map<Long, T>) bean;

                storage.clear();
                storage.putAll(prepared);

                Map<String, Integer> usersWithSerialNumbers =
                        (Map<String, Integer>) applicationContext.getBean("usersWithSerialNumbers");

                for (Object user : storage.values()) {
                    String username = ((User) user).getUsername();
                    usersWithSerialNumbers.put(username, 0);
                }

                log.info("Successfully initialized {} records into '{}'", storage.size(), path);

            } catch (IOException e) {
                log.error("Failed to initialize data from '{}': {}", path, e.getMessage(), e);
                throw new RuntimeException("Error initializing data from: " + path, e);
            }
        } else {
            log.warn("Bean '{}' is not of expected type Map<?, ?>", bean.getClass().getSimpleName());
        }
    }

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        this.applicationContext = applicationContext;
        log.debug("ApplicationContext has been set for StorageBeanPostProcessor");
    }
}
