package dev.projetoicaro.moneyLab.interfaces;

import java.math.BigDecimal;
import java.math.RoundingMode;

// Tudo que rende dinheiro com o tempo: investimentos e conta poupança.
// Com uma List<Rentavel> dá para projetar o patrimônio inteiro sem if por tipo.
public interface Rentavel {

    BigDecimal calcularRendimentoProjetado(int meses);

    // dados mostrados na tela de projeção
    Long getId();
    String getNome();
    String getOrigem();        // INVESTIMENTO ou CONTA_POUPANCA
    String getTipoRentavel();  // CDB, TESOURO, LCI_LCA, ACAO ou POUPANCA
    BigDecimal getValorAtual();
    BigDecimal getTaxaRendimentoAnual();

    // juros compostos: valor x ((1 + taxa/100) ^ (meses/12) - 1)
    static BigDecimal jurosCompostos(BigDecimal valor, BigDecimal taxaAnual, int meses) {
        double fator = Math.pow(1 + taxaAnual.doubleValue() / 100, meses / 12.0) - 1;
        return valor.multiply(BigDecimal.valueOf(fator)).setScale(2, RoundingMode.HALF_EVEN);
    }
}
