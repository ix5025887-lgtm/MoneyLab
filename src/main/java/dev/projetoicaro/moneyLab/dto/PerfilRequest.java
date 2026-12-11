package dev.projetoicaro.moneyLab.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

// metaRendaMensal pode ser null (sem meta)
public record PerfilRequest(
        @NotBlank(message = "Informe o nome.") String nome,
        @PositiveOrZero(message = "A meta deve ser um valor positivo ou vazia.") BigDecimal metaRendaMensal) {
}
