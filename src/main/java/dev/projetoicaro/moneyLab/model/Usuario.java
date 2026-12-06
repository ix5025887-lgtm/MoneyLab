package dev.projetoicaro.moneyLab.model;

import dev.projetoicaro.moneyLab.service.UsuarioService;
import jakarta.persistence.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@EntityListeners(AuditingEntityListener.class)
public class Usuario {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String nome;

    @Column(unique = true)
    private String email;
    private String senha_hash;
    private BigDecimal renda_mensal_base;


    @CreatedDate
    @Column(nullable = false, updatable = false)
    private LocalDateTime data_criacao;

    public Usuario(Long id, String nome, String email, String senha_hash, BigDecimal renda_mensal_base, LocalDateTime data_criação) {
        this.id = id;
        this.nome = nome;
        this.email = email;
        this.senha_hash = senha_hash;
        this.renda_mensal_base = renda_mensal_base;
        this.data_criacao = data_criação;
    }

    public Usuario() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getSenha_hash() {
        return senha_hash;
    }

    public void setSenha_hash(String senha_hash) {
        this.senha_hash = senha_hash;
    }

    public BigDecimal getRenda_mensal_base() {
        return renda_mensal_base;
    }

    public void setRenda_mensal_base(BigDecimal renda_mensal_base) {
        this.renda_mensal_base = renda_mensal_base;
    }

    public LocalDateTime getData_criação() {
        return data_criacao;
    }

    public void setData_criação(LocalDateTime data_criação) {
        this.data_criacao = data_criação;
    }
}
