package dev.projetoicaro.moneyLab.controller;

import dev.projetoicaro.moneyLab.dto.InvestimentoRequest;
import dev.projetoicaro.moneyLab.dto.InvestimentoResponse;
import dev.projetoicaro.moneyLab.dto.ProjecaoResponse;
import dev.projetoicaro.moneyLab.exception.CampoInvalidoException;
import dev.projetoicaro.moneyLab.service.InvestimentoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/investimentos")
public class InvestimentoController {
    private final InvestimentoService investimentoService;

    public InvestimentoController(InvestimentoService investimentoService) {
        this.investimentoService = investimentoService;
    }

    @GetMapping
    public List<InvestimentoResponse> listar(@AuthenticationPrincipal Jwt token){
        return investimentoService.listar(UsuarioLogado.id(token)).stream().map(InvestimentoResponse::from).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public InvestimentoResponse criar(@AuthenticationPrincipal Jwt token, @RequestBody @Valid InvestimentoRequest dados){
        return InvestimentoResponse.from(investimentoService.criar(UsuarioLogado.id(token), dados));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@AuthenticationPrincipal Jwt token, @PathVariable Long id){investimentoService.excluir(id, UsuarioLogado.id(token));}

    // ?meses=12 (entre 1 e 600)
    @GetMapping("/projecao")
    public ProjecaoResponse projecao(@AuthenticationPrincipal Jwt token, @RequestParam(defaultValue = "12") int meses){
        if (meses < 1 || meses > 600) {
            throw new CampoInvalidoException("meses", "meses deve ser um inteiro entre 1 e 600.");
        }
        return investimentoService.projetar(UsuarioLogado.id(token), meses);
    }
}
