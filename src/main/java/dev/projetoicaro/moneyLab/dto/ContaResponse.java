package dev.projetoicaro.moneyLab.dto;

import dev.projetoicaro.moneyLab.model.Contas.Conta;
import dev.projetoicaro.moneyLab.model.Contas.TipoConta;

import java.math.BigDecimal;

public record ContaResponse(Long id, String nome, TipoConta tipo, BigDecimal saldo, BigDecimal limiteChequeEspecial) {

    public static ContaResponse from(Conta conta) {
        return new ContaResponse(conta.getId(), conta.getNome(), conta.getTipo(),
                Dinheiro.duasCasas(conta.getSaldo()), Dinheiro.duasCasas(conta.getLimiteChequeEspecial()));
    }
}
