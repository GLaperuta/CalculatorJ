/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.guilherme.calculator.dto;

/**
 *
 * @author Guilherme
 */
import java.time.LocalDateTime;

public class CalcResponseDto {
    private Long id;
    private String expression;
    private Double result;
    private LocalDateTime createdAt;

    public CalcResponseDto() {}

    public CalcResponseDto(Long id, String expression, Double result, LocalDateTime createdAt) {
        this.id = id;
        this.expression = expression;
        this.result = result;
        this.createdAt = createdAt;
    }

    public Long getId() { return id; }
    public String getExpression() { return expression; }
    public Double getResult() { return result; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    public void setId(Long id) { this.id = id; }
    public void setExpression(String expression) { this.expression = expression; }
    public void setResult(Double result) { this.result = result; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
