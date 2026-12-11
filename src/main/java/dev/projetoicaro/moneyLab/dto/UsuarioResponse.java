package dev.projetoicaro.moneyLab.dto;

import dev.projetoicaro.moneyLab.model.Usuario;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

// Nunca devolve o hash da senha
public record UsuarioResponse(Long id, String nome, String email, BigDecimal metaRendaMensal, LocalDateTime criadoEm) {

    public static UsuarioResponse from(Usuario usuario) {
        LocalDateTime criadoEm = usuario.getCriadoEm() == null ? null : usuario.getCriadoEm().truncatedTo(ChronoUnit.SECONDS);
        return new UsuarioResponse(usuario.getId(), usuario.getNome(), usuario.getEmail(),
                Dinheiro.duasCasas(usuario.getRendaMensalBase()), criadoEm);
    }
}
