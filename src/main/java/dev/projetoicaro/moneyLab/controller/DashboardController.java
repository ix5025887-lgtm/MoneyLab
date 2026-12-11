package dev.projetoicaro.moneyLab.controller;

import dev.projetoicaro.moneyLab.dto.DashboardResponse;
import dev.projetoicaro.moneyLab.service.DashboardService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.time.YearMonth;

@RestController
@RequestMapping("/dashboard")
public class DashboardController {
    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    // ?mes=2026-12 (sem mes = mês atual)
    @GetMapping
    public DashboardResponse resumo(@AuthenticationPrincipal Jwt token, @RequestParam(required = false) String mes){
        YearMonth yearMonth = mes == null || mes.isBlank() ? YearMonth.now() : YearMonth.parse(mes);
        return dashboardService.resumo(UsuarioLogado.id(token), yearMonth);
    }
}
