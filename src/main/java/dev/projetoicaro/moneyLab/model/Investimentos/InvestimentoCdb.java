package dev.projetoicaro.moneyLab.model.Investimentos;

import dev.projetoicaro.moneyLab.interfaces.Tributavel;
import dev.projetoicaro.moneyLab.model.Usuario;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

import java.math.BigDecimal;
import java.time.LocalDate;

// CDB: renda fixa, paga imposto
@Entity
@DiscriminatorValue("CDB")
public class InvestimentoCdb extends Investimento implements Tributavel {

    public InvestimentoCdb(Usuario usuario, String nomeAtivo, BigDecimal valorAplicado, BigDecimal taxaRendimentoAnual, LocalDate dataAplicacao) {
        super(usuario, nomeAtivo, valorAplicado, taxaRendimentoAnual, dataAplicacao);
    }

    protected InvestimentoCdb() {
    }

    @Override
    public TipoAtivo getTipoAtivo() { return TipoAtivo.CDB; }
}
