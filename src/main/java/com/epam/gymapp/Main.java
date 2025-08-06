package com.epam.gymapp;

import com.epam.gymapp.config.AppConfig;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.web.context.support.AnnotationConfigWebApplicationContext;
import org.springframework.web.servlet.DispatcherServlet;

import java.io.File;
import java.util.Scanner;

public class Main {
   /* public static void main(String[] args) {
        AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext(AppConfig.class);
        context.register(AppConfig.class);
        context.register(Facade.class);
        Facade facade = context.getBean(Facade.class);
        facade.createTraining();

        context.close();
        new Scanner(System.in).nextLine();
    }*/


}
