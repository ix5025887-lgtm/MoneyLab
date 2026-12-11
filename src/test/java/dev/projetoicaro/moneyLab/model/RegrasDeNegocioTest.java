package dev.projetoicaro.moneyLab.model;

import dev.projetoicaro.moneyLab.exception.SaldoInsuficienteException;
import dev.projetoicaro.moneyLab.interfaces.Tributavel;
import dev.projetoicaro.moneyLab.model.Contas.contaCorrente;
import dev.projetoicaro.moneyLab.model.Contas.contaPoupanca;
import dev.projetoicaro.moneyLab.model.Investimentos.InvestimentoCdb;
import dev.projetoicaro.moneyLab.model.Investimentos.InvestimentoLciLca;
import dev.projetoicaro.moneyLab.model.Transacoes.Despesa;
import dev.projetoicaro.moneyLab.model.Transacoes.Receita;
import dev.projetoicaro.moneyLab.model.Transacoes.SubtipoReceita;
import dev.projetoicaro.moneyLab.model.Transacoes.Transacao;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

// Testes dos cálculos, sem banco (rodam rápido)
class RegrasDeNegocioTest {

    private BigDecimal v(String valor) { return new BigDecimal(valor); }

    @Test
    void receitaSomaEDespesaSubtraiNoBalanco() {
        List<Transacao> transacoes = List.of(
                new Receita(null, null, null, "Salário", v("5000.00"), LocalDate.now(), SubtipoReceita.FIXA),
                new Despesa(null, null, null, "Mercado", v("650.40"), LocalDate.now(), true));
        BigDecimal balanco = BigDecimal.ZERO;
        for (Transacao t : transacoes) {
            balanco = balanco.add(t.calcularImpactoNoSaldo());
        }
        assertEquals(0, balanco.compareTo(v("4349.60")));
    }

    @Test
    void contaCorrenteUsaOChequeEspecial() {
        contaCorrente conta = new contaCorrente(null, "Nubank", v("100"), v("500"));
        conta.sacar(v("600"));
        assertEquals(0, conta.getSaldo().compareTo(v("-500")));
        assertThrows(SaldoInsuficienteException.class, () -> conta.sacar(v("0.01")));
    }

    @Test
    void poupancaNuncaFicaNegativa() {
        contaPoupanca conta = new contaPoupanca(null, "Poupança", v("100"));
        assertThrows(SaldoInsuficienteException.class, () -> conta.sacar(v("100.01")));
        conta.sacar(v("100"));
        assertEquals(0, conta.getSaldo().compareTo(BigDecimal.ZERO));
    }

    @Test
    void cdbRendeEPagaImposto() {
        InvestimentoCdb cdb = new InvestimentoCdb(null, "CDB", v("10000"), v("12.5"), LocalDate.now());
        BigDecimal rendimento = cdb.calcularRendimentoProjetado(12);
        assertEquals(v("1250.00"), rendimento);
        assertEquals(v("187.50"), cdb.calcularImposto(rendimento));
    }

    @Test
    void lciEPoupancaSaoIsentas() {
        assertFalse(new InvestimentoLciLca(null, "LCI", v("1000"), v("10"), LocalDate.now()) instanceof Tributavel);
        assertFalse(new contaPoupanca(null, "Poupança", v("3000")) instanceof Tributavel);
        assertEquals(v("185.10"), new contaPoupanca(null, "Poupança", v("3000")).calcularRendimentoProjetado(12));
    }
}
