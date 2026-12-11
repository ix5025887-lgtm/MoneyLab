package dev.projetoicaro.moneyLab.model.Transacoes;

import dev.projetoicaro.moneyLab.model.Categoria;
import dev.projetoicaro.moneyLab.model.Contas.Conta;
import dev.projetoicaro.moneyLab.model.Usuario;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@DiscriminatorValue("DESPESA")
public class Despesa extends Transacao {

    private Boolean pago;

    public Despesa(Usuario usuario, Conta conta, Categoria categoria, String descricao, BigDecimal valor, LocalDate data, Boolean pago) {
        super(usuario, conta, categoria, descricao, valor, data);
        this.pago = pago;
    }

    protected Despesa() {
    }

    @Override
    public BigDecimal calcularImpactoNoSaldo() { return getValor().negate(); }

    public Boolean getPago() { return pago; }
    public void setPago(Boolean pago) { this.pago = pago; }
}
