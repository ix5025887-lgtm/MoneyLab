package dev.projetoicaro.moneyLab.model.Transacoes;

import dev.projetoicaro.moneyLab.model.Categoria;
import dev.projetoicaro.moneyLab.model.Contas.Conta;
import dev.projetoicaro.moneyLab.model.Usuario;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@DiscriminatorValue("RECEITA")
public class Receita extends Transacao {

    @Enumerated(EnumType.STRING)
    @Column(name = "subtipo_receita")
    private SubtipoReceita subtipo;

    public Receita(Usuario usuario, Conta conta, Categoria categoria, String descricao, BigDecimal valor, LocalDate data, SubtipoReceita subtipo) {
        super(usuario, conta, categoria, descricao, valor, data);
        this.subtipo = subtipo;
    }

    protected Receita() {
    }

    @Override
    public BigDecimal calcularImpactoNoSaldo() { return getValor(); }

    public SubtipoReceita getSubtipo() { return subtipo; }
}
