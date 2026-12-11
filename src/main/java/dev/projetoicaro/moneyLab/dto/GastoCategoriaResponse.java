package dev.projetoicaro.moneyLab.dto;

import java.math.BigDecimal;

public record GastoCategoriaResponse(Long categoriaId, String categoria, BigDecimal total) {
}
