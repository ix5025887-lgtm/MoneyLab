package dev.projetoicaro.moneyLab.dto;

import dev.projetoicaro.moneyLab.model.Investimentos.Investimento;
import dev.projetoicaro.moneyLab.model.Investimentos.TipoAtivo;

import java.math.BigDecimal;
import java.time.LocalDate;

public record InvestimentoResponse(Long id, String nomeAtivo, TipoAtivo tipoAtivo, BigDecimal valorAplicado,
                                   BigDecimal taxaRendimentoAnual, LocalDate dataAplicacao) {

    public static InvestimentoResponse from(Investimento investimento) {
        return new InvestimentoResponse(investimento.getId(), investimento.getNomeAtivo(), investimento.getTipoAtivo(),
                Dinheiro.duasCasas(investimento.getValorAplicado()), investimento.getTaxaRendimentoAnual(),
                investimento.getDataAplicacao());
    }
}
