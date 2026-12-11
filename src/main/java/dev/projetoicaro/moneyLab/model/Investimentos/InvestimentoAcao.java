package dev.projetoicaro.moneyLab.model.Investimentos;

import dev.projetoicaro.moneyLab.interfaces.Tributavel;
import dev.projetoicaro.moneyLab.model.Usuario;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

import java.math.BigDecimal;
import java.time.LocalDate;

// Ações: renda variável, paga imposto
@Entity
@DiscriminatorValue("ACAO")
public class InvestimentoAcao extends Investimento implements Tributavel {

    public InvestimentoAcao(Usuario usuario, String nomeAtivo, BigDecimal valorAplicado, BigDecimal taxaRendimentoAnual, LocalDate dataAplicacao) {
        super(usuario, nomeAtivo, valorAplicado, taxaRendimentoAnual, dataAplicacao);
    }

    protected InvestimentoAcao() {
    }

    @Override
    public TipoAtivo getTipoAtivo() { return TipoAtivo.ACAO; }
}
