package dev.projetoicaro.moneyLab.model.Investimentos;

import dev.projetoicaro.moneyLab.model.Usuario;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

import java.math.BigDecimal;
import java.time.LocalDate;

// LCI/LCA: renda fixa isenta (não implementa Tributavel)
@Entity
@DiscriminatorValue("LCI_LCA")
public class InvestimentoLciLca extends Investimento {

    public InvestimentoLciLca(Usuario usuario, String nomeAtivo, BigDecimal valorAplicado, BigDecimal taxaRendimentoAnual, LocalDate dataAplicacao) {
        super(usuario, nomeAtivo, valorAplicado, taxaRendimentoAnual, dataAplicacao);
    }

    protected InvestimentoLciLca() {
    }

    @Override
    public TipoAtivo getTipoAtivo() { return TipoAtivo.LCI_LCA; }
}
