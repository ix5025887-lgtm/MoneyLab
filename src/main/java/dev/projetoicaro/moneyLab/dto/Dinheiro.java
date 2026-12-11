package dev.projetoicaro.moneyLab.dto;

import java.math.BigDecimal;
import java.math.RoundingMode;

// Deixa o valor sempre com 2 casas (1500 -> 1500.00) antes de devolver para o front
public class Dinheiro {

    public static BigDecimal duasCasas(BigDecimal valor) {
        return valor == null ? null : valor.setScale(2, RoundingMode.HALF_EVEN);
    }
}
