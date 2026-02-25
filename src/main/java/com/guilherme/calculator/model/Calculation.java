/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.guilherme.calculator.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
/**
 *
 * @author Guilherme
 */

@Entity
@Table(name = "calculation")
public class Calculation {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private String expression;
    
    private Double result;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    public Calculation(){
        this.createdAt = LocalDateTime.now();
    }
    
     public Calculation(String expression, Double result) {
        this.expression = expression;
        this.result = result;
        this.createdAt = LocalDateTime.now();
    }
    
    public Long getId() {
        return id;
    }

    public String getExpression() {
        return expression;
    }

    public void setExpression(String expression) {
        this.expression = expression;
    }

    public Double getResult() {
        return result;
    }

    public void setResult(Double result) {
        this.result = result;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
}
