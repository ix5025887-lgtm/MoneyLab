package dev.projetoicaro.moneyLab.controller;

import dev.projetoicaro.moneyLab.dto.CadastroRequest;
import dev.projetoicaro.moneyLab.dto.LoginRequest;
import dev.projetoicaro.moneyLab.dto.LoginResponse;
import dev.projetoicaro.moneyLab.dto.UsuarioResponse;
import dev.projetoicaro.moneyLab.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

// Rotas públicas (não precisam de token)
@RestController
@RequestMapping("/auth")
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/cadastro")
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioResponse cadastrar(@RequestBody @Valid CadastroRequest dados){return UsuarioResponse.from(authService.cadastrar(dados));}

    @PostMapping("/login")
    public LoginResponse login(@RequestBody @Valid LoginRequest dados){return authService.login(dados);}
}
