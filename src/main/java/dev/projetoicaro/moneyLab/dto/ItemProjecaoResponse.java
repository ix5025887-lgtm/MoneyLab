package dev.projetoicaro.moneyLab.dto;

import java.math.BigDecimal;

// imposto = null quando o item é isento (poupança, LCI/LCA)
public record ItemProjecaoResponse(String origem, Long id, String nome, String tipo, BigDecimal valorAtual,
                                   BigDecimal taxaRendimentoAnual, BigDecimal rendimentoProjetado,
                                   BigDecimal imposto, BigDecimal valorFinal) {
}
