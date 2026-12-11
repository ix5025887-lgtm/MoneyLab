package dev.projetoicaro.moneyLab.model.Investimentos;

import dev.projetoicaro.moneyLab.interfaces.Rentavel;
import dev.projetoicaro.moneyLab.model.Usuario;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;

// Uma tabela só (investimentos); a coluna tipo_ativo diz qual subclasse é.
@Entity
@Table(name = "investimentos")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "tipo_ativo")
public abstract class Investimento implements Rentavel {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;

    @Column(nullable = false)
    private String nomeAtivo;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal valorAplicado;

    // % ao ano: 12.5 = 12,5% a.a.
    @Column(nullable = false, precision = 7, scale = 2)
    private BigDecimal taxaRendimentoAnual;

    @Column(nullable = false)
    private LocalDate dataAplicacao;

    public abstract TipoAtivo getTipoAtivo();

    public Investimento(Usuario usuario, String nomeAtivo, BigDecimal valorAplicado, BigDecimal taxaRendimentoAnual, LocalDate dataAplicacao) {
        this.usuario = usuario;
        this.nomeAtivo = nomeAtivo;
        this.valorAplicado = valorAplicado;
        this.taxaRendimentoAnual = taxaRendimentoAnual;
        this.dataAplicacao = dataAplicacao;
    }

    protected Investimento() {
    }

    @Override
    public BigDecimal calcularRendimentoProjetado(int meses) {
        return Rentavel.jurosCompostos(valorAplicado, taxaRendimentoAnual, meses);
    }

    @Override
    public String getNome() { return nomeAtivo; }

    @Override
    public String getOrigem() { return "INVESTIMENTO"; }

    @Override
    public String getTipoRentavel() { return getTipoAtivo().name(); }

    @Override
    public BigDecimal getValorAtual() { return valorAplicado; }

    @Override
    public Long getId() {
        return id;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public String getNomeAtivo() {
        return nomeAtivo;
    }

    public BigDecimal getValorAplicado() {
        return valorAplicado;
    }

    @Override
    public BigDecimal getTaxaRendimentoAnual() {
        return taxaRendimentoAnual;
    }

    public LocalDate getDataAplicacao() {
        return dataAplicacao;
    }
}
