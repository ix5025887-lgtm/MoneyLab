package dev.projetoicaro.moneyLab.dto;

import dev.projetoicaro.moneyLab.model.Investimentos.TipoAtivo;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;
import java.time.LocalDate;

// dataAplicacao pode vir vazia (usa a data de hoje)
public record InvestimentoRequest(
        @NotBlank(message = "Informe o nome do ativo.") String nomeAtivo,
        @NotNull(message = "Tipo de ativo inválido.") TipoAtivo tipoAtivo,
        @NotNull(message = "Informe o valor.") @Positive(message = "O valor deve ser maior que zero.") BigDecimal valorAplicado,
        @NotNull(message = "Informe a taxa anual (%).") @PositiveOrZero(message = "Informe a taxa anual (%).") BigDecimal taxaRendimentoAnual,
        LocalDate dataAplicacao) {
}
