package dev.projetoicaro.moneyLab.controller;

import org.springframework.security.oauth2.jwt.Jwt;

// Pega o id do usuário de dentro do token (nunca confie num usuarioId vindo do corpo)
public class UsuarioLogado {

    public static Long id(Jwt token) {
        return Long.valueOf(token.getSubject());
    }
}
