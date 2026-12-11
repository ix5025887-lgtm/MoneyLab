package dev.projetoicaro.moneyLab.interfaces;

import java.math.BigDecimal;
import java.math.RoundingMode;

// Só ativos que pagam imposto implementam (CDB, Tesouro, Ações).
// Poupança e LCI/LCA são isentos e NÃO implementam.
public interface Tributavel {

    BigDecimal ALIQUOTA_IR = new BigDecimal("0.15"); // 15% sobre o rendimento (simplificado)

    default BigDecimal calcularImposto(BigDecimal rendimento) {
        return rendimento.multiply(ALIQUOTA_IR).setScale(2, RoundingMode.HALF_EVEN);
    }
}
