package dev.projetoicaro.moneyLab.model.Transacoes;

import dev.projetoicaro.moneyLab.model.Categoria;
import dev.projetoicaro.moneyLab.model.Contas.Conta;
import dev.projetoicaro.moneyLab.model.Usuario;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;

// Receita e Despesa ficam na mesma tabela (transacoes); a coluna tipo_transacao diz qual é.
@Entity
@Table(name = "transacoes")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "tipo_transacao")
public abstract class Transacao {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;

    @ManyToOne(optional = false)
    @JoinColumn(name = "conta_id")
    private Conta conta;

    @ManyToOne(optional = false)
    @JoinColumn(name = "categoria_id")
    private Categoria categoria;

    @Column(nullable = false)
    private String descricao;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal valor;

    @Column(name = "data_transacao", nullable = false)
    private LocalDate data;

    // receita soma (+) e despesa subtrai (-) no saldo
    public abstract BigDecimal calcularImpactoNoSaldo();

    public Transacao(Usuario usuario, Conta conta, Categoria categoria, String descricao, BigDecimal valor, LocalDate data) {
        this.usuario = usuario;
        this.conta = conta;
        this.categoria = categoria;
        this.descricao = descricao;
        this.valor = valor;
        this.data = data;
    }

    protected Transacao() {
    }

    public Long getId() {
        return id;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public Conta getConta() {
        return conta;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public String getDescricao() {
        return descricao;
    }

    public BigDecimal getValor() {
        return valor;
    }

    public LocalDate getData() {
        return data;
    }
}
