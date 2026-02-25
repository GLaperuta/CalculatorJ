/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.guilherme.calculator.ui.util;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
/**
 *
 * @author Guilherme
 */
public class DateFormatter {

    private static final DateTimeFormatter OUT =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public static String format(String iso) {
        if (iso == null || iso.isBlank()) return "-";

        try {
            return OffsetDateTime.parse(iso).format(OUT);
        } catch (Exception e1) {
            try {
                return LocalDateTime.parse(iso).format(OUT);
            } catch (Exception e2) {
                return iso;
            }
        }
    }
}