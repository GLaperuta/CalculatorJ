/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.guilherme.calculator.ui.util;

import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

public class NumberFormatter {

    public static String format(Double value) {
        if (value == null) return "0";

        if (Math.abs(value - Math.rint(value)) < 1e-9) {
            return String.valueOf(value.longValue());
        }

        DecimalFormatSymbols sym = new DecimalFormatSymbols(new Locale("pt", "BR"));
        sym.setDecimalSeparator(',');
        sym.setGroupingSeparator('.');

        DecimalFormat df = new DecimalFormat("#,##0.########", sym);
        df.setRoundingMode(RoundingMode.HALF_UP);

        return df.format(value);
    }
}