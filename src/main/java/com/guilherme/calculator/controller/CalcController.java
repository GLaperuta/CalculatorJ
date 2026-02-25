/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.guilherme.calculator.controller;

import com.guilherme.calculator.dto.CalcRequestDto;
import com.guilherme.calculator.dto.CalcResponseDto;
import com.guilherme.calculator.model.Calculation;
import com.guilherme.calculator.service.CalcService;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
/**
 *
 * @author Guilherme
 */

@RestController
@RequestMapping("/api")
public class CalcController {

    private final CalcService service;

    public CalcController(CalcService service) {
        this.service = service;
    }

    //POST - /api/calc
    @PostMapping("/calc")
    public ResponseEntity<CalcResponseDto> calculate(@RequestBody CalcRequestDto request) {
        Calculation saved = service.calculateAndSave(request.getExpression());

        CalcResponseDto response = new CalcResponseDto(
                saved.getId(),
                saved.getExpression(),
                saved.getResult(),
                saved.getCreatedAt()
        );

        return ResponseEntity.ok(response);
    }

    //GET - /api/history
    @GetMapping("/history")
    public ResponseEntity<List<CalcResponseDto>> history() {
        List<CalcResponseDto> result = service.getLast20().stream()
                .map(c -> new CalcResponseDto(
                        c.getId(),
                        c.getExpression(),
                        c.getResult(),
                        c.getCreatedAt()
                ))
                .toList();

        return ResponseEntity.ok(result);
    }
}