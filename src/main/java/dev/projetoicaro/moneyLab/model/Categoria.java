package dev.projetoicaro.moneyLab.model;

import jakarta.persistence.*;

@Entity
@Table(name = "categorias")
public class Categoria {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // nulo = categoria padrão do sistema (vale para todos os usuários)
    @ManyToOne
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;

    @Column(nullable = false)
    private String nome;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoCategoria tipo;

    public Categoria(Usuario usuario, String nome, TipoCategoria tipo) {
        this.usuario = usuario;
        this.nome = nome;
        this.tipo = tipo;
    }

    protected Categoria() {
    }

    public boolean isPadrao() {
        return usuario == null;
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

    public TipoCategoria getTipo() {
        return tipo;
    }
}
