package dev.projetoicaro.moneyLab.controller;

import dev.projetoicaro.moneyLab.dto.CategoriaRequest;
import dev.projetoicaro.moneyLab.dto.CategoriaResponse;
import dev.projetoicaro.moneyLab.model.TipoCategoria;
import dev.projetoicaro.moneyLab.service.CategoriaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/categorias")
public class CategoriaController {
    private final CategoriaService categoriaService;

    public CategoriaController(CategoriaService categoriaService) {
        this.categoriaService = categoriaService;
    }

    // ?tipo=RECEITA ou ?tipo=DESPESA (opcional)
    @GetMapping
    public List<CategoriaResponse> listar(@AuthenticationPrincipal Jwt token, @RequestParam(required = false) TipoCategoria tipo){
        return categoriaService.listar(UsuarioLogado.id(token), tipo).stream().map(CategoriaResponse::from).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CategoriaResponse criar(@AuthenticationPrincipal Jwt token, @RequestBody @Valid CategoriaRequest dados){
        return CategoriaResponse.from(categoriaService.criar(UsuarioLogado.id(token), dados));
    }
}
