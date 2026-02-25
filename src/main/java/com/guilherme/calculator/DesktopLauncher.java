/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.guilherme.calculator;


import com.guilherme.calculator.ui.CalculatorFxApp;
import javafx.application.Application;
import org.springframework.boot.SpringApplication;
import org.springframework.context.ConfigurableApplicationContext;
/**
 *
 * @author Guilherme
 */
public class DesktopLauncher {

    private static ConfigurableApplicationContext context;

    public static void main(String[] args) {
        // Sobe o Spring Boot (backend)
        context = SpringApplication.run(CalculatorApplication.class, args);

        // Abre a interface JavaFX
        Application.launch(CalculatorFxApp.class, args);
    }
}