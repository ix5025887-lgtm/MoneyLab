package dev.projetoicaro.moneyLab.controller;

import dev.projetoicaro.moneyLab.dto.DespesaRequest;
import dev.projetoicaro.moneyLab.dto.DespesaResponse;
import dev.projetoicaro.moneyLab.dto.PagoRequest;
import dev.projetoicaro.moneyLab.service.DespesaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.time.YearMonth;
import java.util.List;

@RestController
@RequestMapping("/despesas")
public class DespesaController {
    private final DespesaService despesaService;

    public DespesaController(DespesaService despesaService) {
        this.despesaService = despesaService;
    }

    // ?mes=2026-12 (opcional; sem mes = todas)
    @GetMapping
    public List<DespesaResponse> listar(@AuthenticationPrincipal Jwt token, @RequestParam(required = false) String mes){
        YearMonth yearMonth = mes == null || mes.isBlank() ? null : YearMonth.parse(mes);
        return despesaService.listar(UsuarioLogado.id(token), yearMonth).stream().map(DespesaResponse::from).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DespesaResponse criar(@AuthenticationPrincipal Jwt token, @RequestBody @Valid DespesaRequest dados){
        return DespesaResponse.from(despesaService.criar(UsuarioLogado.id(token), dados));
    }

    // marcar como paga / não paga
    @PatchMapping("/{id}")
    public DespesaResponse marcarPago(@AuthenticationPrincipal Jwt token, @PathVariable Long id, @RequestBody @Valid PagoRequest dados){
        return DespesaResponse.from(despesaService.marcarPago(id, UsuarioLogado.id(token), dados.pago()));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@AuthenticationPrincipal Jwt token, @PathVariable Long id){despesaService.excluir(id, UsuarioLogado.id(token));}
}
