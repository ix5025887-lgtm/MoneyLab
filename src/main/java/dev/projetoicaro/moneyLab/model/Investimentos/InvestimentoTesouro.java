package dev.projetoicaro.moneyLab.model.Investimentos;

import dev.projetoicaro.moneyLab.interfaces.Tributavel;
import dev.projetoicaro.moneyLab.model.Usuario;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

import java.math.BigDecimal;
import java.time.LocalDate;

// Tesouro Direto: renda fixa, paga imposto
@Entity
@DiscriminatorValue("TESOURO")
public class InvestimentoTesouro extends Investimento implements Tributavel {

    public InvestimentoTesouro(Usuario usuario, String nomeAtivo, BigDecimal valorAplicado, BigDecimal taxaRendimentoAnual, LocalDate dataAplicacao) {
        super(usuario, nomeAtivo, valorAplicado, taxaRendimentoAnual, dataAplicacao);
    }

    protected InvestimentoTesouro() {
    }

    @Override
    public TipoAtivo getTipoAtivo() { return TipoAtivo.TESOURO; }
}
