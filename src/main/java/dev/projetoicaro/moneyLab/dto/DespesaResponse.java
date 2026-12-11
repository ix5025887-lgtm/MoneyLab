package dev.projetoicaro.moneyLab.dto;

import dev.projetoicaro.moneyLab.model.Transacoes.Despesa;

import java.math.BigDecimal;
import java.time.LocalDate;

public record DespesaResponse(Long id, String descricao, BigDecimal valor, LocalDate data, Boolean pago,
                              Referencia conta, Referencia categoria) {

    public static DespesaResponse from(Despesa despesa) {
        return new DespesaResponse(despesa.getId(), despesa.getDescricao(), Dinheiro.duasCasas(despesa.getValor()),
                despesa.getData(), despesa.getPago(),
                new Referencia(despesa.getConta().getId(), despesa.getConta().getNome()),
                new Referencia(despesa.getCategoria().getId(), despesa.getCategoria().getNome()));
    }
}
