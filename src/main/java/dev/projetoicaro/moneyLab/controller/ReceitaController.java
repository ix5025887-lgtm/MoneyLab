package dev.projetoicaro.moneyLab.controller;

import dev.projetoicaro.moneyLab.dto.ReceitaRequest;
import dev.projetoicaro.moneyLab.dto.ReceitaResponse;
import dev.projetoicaro.moneyLab.service.ReceitaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.time.YearMonth;
import java.util.List;

@RestController
@RequestMapping("/receitas")
public class ReceitaController {
    private final ReceitaService receitaService;

    public ReceitaController(ReceitaService receitaService) {
        this.receitaService = receitaService;
    }

    // ?mes=2026-12 (opcional; sem mes = todas)
    @GetMapping
    public List<ReceitaResponse> listar(@AuthenticationPrincipal Jwt token, @RequestParam(required = false) String mes){
        YearMonth yearMonth = mes == null || mes.isBlank() ? null : YearMonth.parse(mes);
        return receitaService.listar(UsuarioLogado.id(token), yearMonth).stream().map(ReceitaResponse::from).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReceitaResponse criar(@AuthenticationPrincipal Jwt token, @RequestBody @Valid ReceitaRequest dados){
        return ReceitaResponse.from(receitaService.criar(UsuarioLogado.id(token), dados));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@AuthenticationPrincipal Jwt token, @PathVariable Long id){receitaService.excluir(id, UsuarioLogado.id(token));}
}
