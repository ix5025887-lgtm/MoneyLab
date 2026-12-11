package dev.projetoicaro.moneyLab.dto;

import java.math.BigDecimal;
import java.util.List;

public record DashboardResponse(String mes, BigDecimal saldoConsolidado, BigDecimal totalReceitas,
                                BigDecimal totalDespesas, BigDecimal balanco, BigDecimal metaRendaMensal,
                                List<GastoCategoriaResponse> gastosPorCategoria) {
}
