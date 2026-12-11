package dev.projetoicaro.moneyLab.controller;

import dev.projetoicaro.moneyLab.dto.ContaRequest;
import dev.projetoicaro.moneyLab.dto.ContaResponse;
import dev.projetoicaro.moneyLab.service.ContaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/contas")
public class ContaController {
    private final ContaService contaService;

    public ContaController(ContaService contaService) {
        this.contaService = contaService;
    }

    @GetMapping
    public List<ContaResponse> listar(@AuthenticationPrincipal Jwt token){
        return contaService.listar(UsuarioLogado.id(token)).stream().map(ContaResponse::from).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ContaResponse criar(@AuthenticationPrincipal Jwt token, @RequestBody @Valid ContaRequest dados){
        return ContaResponse.from(contaService.criar(UsuarioLogado.id(token), dados));
    }

    @PutMapping("/{id}")
    public ContaResponse atualizar(@AuthenticationPrincipal Jwt token, @PathVariable Long id, @RequestBody @Valid ContaRequest dados){
        return ContaResponse.from(contaService.atualizar(id, UsuarioLogado.id(token), dados));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@AuthenticationPrincipal Jwt token, @PathVariable Long id){contaService.excluir(id, UsuarioLogado.id(token));}
}
