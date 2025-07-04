package com.epam.gymapp;

import com.epam.gymapp.bpp.StorageBeanPostProcessor;
import com.epam.gymapp.config.AppConfig;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

public class Main {
    public static void main(String[] args) {
        AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext();
        context.register(AppConfig.class);
        context.register(Facade.class);
        context.register(StorageBeanPostProcessor.class);
        context.refresh();

        Facade facade = context.getBean(Facade.class);
        facade.createTraining();

        context.close();
    }
}
