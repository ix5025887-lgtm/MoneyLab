package dev.projetoicaro.moneyLab.dto;

import dev.projetoicaro.moneyLab.model.Contas.TipoConta;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

public record ContaRequest(
        @NotBlank(message = "Informe o nome da conta.") String nome,
        @NotNull(message = "Tipo deve ser CORRENTE ou POUPANCA.") TipoConta tipo,
        BigDecimal saldoInicial,
        @PositiveOrZero(message = "O limite não pode ser negativo.") BigDecimal limiteChequeEspecial) {
}
