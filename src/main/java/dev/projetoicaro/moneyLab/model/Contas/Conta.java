package dev.projetoicaro.moneyLab.model.Contas;

import dev.projetoicaro.moneyLab.model.Usuario;
import jakarta.persistence.*;

import java.math.BigDecimal;

// Uma tabela só (contas) para os dois tipos; a coluna tipo_conta diz qual é.
@Entity
@Table(name = "contas")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "tipo_conta")
public abstract class Conta {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;

    @Column(nullable = false)
    private String nome;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal saldo = BigDecimal.ZERO;

    public void depositar(BigDecimal valor) {
        if (valor.compareTo(BigDecimal.ZERO) > 0) {
            this.saldo = this.saldo.add(valor);
        }
    }

    public abstract void sacar(BigDecimal valor);

    public abstract TipoConta getTipo();

    // só a conta corrente tem limite; a poupança devolve null
    public BigDecimal getLimiteChequeEspecial() {
        return null;
    }

    public Conta(Usuario usuario, String nome, BigDecimal saldoInicial) {
        this.usuario = usuario;
        this.nome = nome;
        this.saldo = saldoInicial;
    }

    protected Conta() {
    }

    public Long getId() {
        return id;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public BigDecimal getSaldo() {
        return saldo;
    }

    protected void setSaldo(BigDecimal saldo) {
        this.saldo = saldo;
    }
}
