package dev.projetoicaro.moneyLab.dto;

import dev.projetoicaro.moneyLab.model.Transacoes.SubtipoReceita;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ReceitaRequest(
        @NotBlank(message = "Informe a descrição.") String descricao,
        @NotNull(message = "Informe o valor.") @Positive(message = "O valor deve ser maior que zero.") BigDecimal valor,
        @NotNull(message = "Informe a data.") LocalDate data,
        @NotNull(message = "Subtipo deve ser FIXA ou EXTRA.") SubtipoReceita subtipo,
        @NotNull(message = "Escolha a conta.") Long contaId,
        @NotNull(message = "Escolha a categoria.") Long categoriaId) {
}
