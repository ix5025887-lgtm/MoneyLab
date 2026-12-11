package dev.projetoicaro.moneyLab.dto;

import dev.projetoicaro.moneyLab.model.Transacoes.Receita;
import dev.projetoicaro.moneyLab.model.Transacoes.SubtipoReceita;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ReceitaResponse(Long id, String descricao, BigDecimal valor, LocalDate data, SubtipoReceita subtipo,
                              Referencia conta, Referencia categoria) {

    public static ReceitaResponse from(Receita receita) {
        return new ReceitaResponse(receita.getId(), receita.getDescricao(), Dinheiro.duasCasas(receita.getValor()),
                receita.getData(), receita.getSubtipo(),
                new Referencia(receita.getConta().getId(), receita.getConta().getNome()),
                new Referencia(receita.getCategoria().getId(), receita.getCategoria().getNome()));
    }
}
