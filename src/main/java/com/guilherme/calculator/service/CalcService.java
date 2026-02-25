/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.guilherme.calculator.service;

import com.guilherme.calculator.model.Calculation;
import com.guilherme.calculator.repository.CalculationRepository;
import java.util.List;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import net.objecthunter.exp4j.ExpressionBuilder;
/**
 *
 * @author Guilherme
 */
@Service
public class CalcService {
    private final CalculationRepository repository;
    
    public CalcService(CalculationRepository repository){
        this.repository = repository;
    }
    
    @Transactional
    public Calculation calculateAndSave(String expression){
        if (expression == null || expression.trim().isEmpty()){
            throw new IllegalArgumentException("Expressão vazia.");
        }
        String normalized = expression.trim().replace(",", ".");
        Double result = evaluate(normalized);
        //Double result = evaluate(expression);
        
       var lastOpt = repository.findTopByOrderByCreatedAtDesc();
        if (lastOpt.isPresent()) {
            var last = lastOpt.get();
            boolean sameExpression = normalized.equals(last.getExpression());
            boolean sameResult = last.getResult() != null && Math.abs(last.getResult() - result) < 1e-9;
            if (sameExpression && sameResult) {
                return last; //não salva de novo
            }
        }
        
        Calculation calc = new Calculation (expression, result);
        repository.save(calc);
        
        keepOnlyLast20();
        
        return calc;
    }
    
    public List<Calculation> getLast20(){
        return repository.findAllByOrderByCreatedAtDesc(PageRequest.of(0,20));
    }
    
    private Double evaluate(String expression){
        try{
            var exp = new ExpressionBuilder(expression).build();
            double value = exp.evaluate();
            
            if(Double.isNaN(value) || Double.isInfinite(value)){
                throw new IllegalArgumentException("Resultado inválido.");
            }
            return value;
        } catch(Exception ex){
            throw new IllegalArgumentException("Expressão inválida: " + ex.getMessage());
        } 
    }
    
    private void keepOnlyLast20(){
        repository.deleteAllExceptLast20();
    }
}
