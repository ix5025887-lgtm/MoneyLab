package dev.projetoicaro.moneyLab.dto;

import java.math.BigDecimal;
import java.util.List;

public record ProjecaoResponse(int meses, List<ItemProjecaoResponse> itens, BigDecimal totalAtual,
                               BigDecimal totalRendimento, BigDecimal totalImposto, BigDecimal totalFinal) {
}
