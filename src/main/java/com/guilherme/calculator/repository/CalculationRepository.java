/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.guilherme.calculator.repository;

import com.guilherme.calculator.model.Calculation;
import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;
/**
 *
 * @author Guilherme
 */
public interface CalculationRepository extends JpaRepository<Calculation, Long>{
    
    List<Calculation> findAllByOrderByCreatedAtDesc(Pageable pageable);
     
    Optional<Calculation> findTopByOrderByCreatedAtDesc();
    
    @Modifying
    @Transactional
    @Query(value = """
        DELETE FROM calculation
        WHERE id NOT IN (
            SELECT id FROM calculation
            ORDER BY created_at DESC
            LIMIT 20
        )
    """, nativeQuery = true)
    void deleteAllExceptLast20();
}
