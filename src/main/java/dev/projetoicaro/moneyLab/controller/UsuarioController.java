package dev.projetoicaro.moneyLab.controller;

import dev.projetoicaro.moneyLab.dto.PerfilRequest;
import dev.projetoicaro.moneyLab.dto.UsuarioResponse;
import dev.projetoicaro.moneyLab.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

// Perfil do usuário logado (/usuarios/me)
@RestController
@RequestMapping("/usuarios")
public class UsuarioController {
    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping("/me")
    public UsuarioResponse perfil(@AuthenticationPrincipal Jwt token){return UsuarioResponse.from(usuarioService.buscar(UsuarioLogado.id(token)));}

    @PutMapping("/me")
    public UsuarioResponse atualizar(@AuthenticationPrincipal Jwt token, @RequestBody @Valid PerfilRequest dados){
        return UsuarioResponse.from(usuarioService.atualizarPerfil(UsuarioLogado.id(token), dados));
    }
}
