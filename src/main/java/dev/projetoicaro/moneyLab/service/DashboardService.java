package dev.projetoicaro.moneyLab.service;

import dev.projetoicaro.moneyLab.dto.DashboardResponse;
import dev.projetoicaro.moneyLab.dto.GastoCategoriaResponse;
import dev.projetoicaro.moneyLab.model.Contas.Conta;
import dev.projetoicaro.moneyLab.model.Transacoes.Despesa;
import dev.projetoicaro.moneyLab.model.Transacoes.Receita;
import dev.projetoicaro.moneyLab.model.Transacoes.Transacao;
import dev.projetoicaro.moneyLab.model.Usuario;
import dev.projetoicaro.moneyLab.repository.ContaRepository;
import dev.projetoicaro.moneyLab.repository.DespesaRepository;
import dev.projetoicaro.moneyLab.repository.ReceitaRepository;
import dev.projetoicaro.moneyLab.repository.TransacaoRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static dev.projetoicaro.moneyLab.dto.Dinheiro.duasCasas;

@Service
public class DashboardService {

    private final ContaRepository contaRepository;
    private final TransacaoRepository transacaoRepository;
    private final ReceitaRepository receitaRepository;
    private final DespesaRepository despesaRepository;
    private final UsuarioService usuarioService;

    public DashboardService(ContaRepository contaRepository, TransacaoRepository transacaoRepository,
                            ReceitaRepository receitaRepository, DespesaRepository despesaRepository,
                            UsuarioService usuarioService) {
        this.contaRepository = contaRepository;
        this.transacaoRepository = transacaoRepository;
        this.receitaRepository = receitaRepository;
        this.despesaRepository = despesaRepository;
        this.usuarioService = usuarioService;
    }

    //resumo do mês
    public DashboardResponse resumo(Long usuarioId, YearMonth mes) {
        Usuario usuario = usuarioService.buscar(usuarioId);
        LocalDate inicio = mes.atDay(1);
        LocalDate fim = mes.atEndOfMonth();

        // saldo de todas as contas (não depende do mês)
        BigDecimal saldoConsolidado = BigDecimal.ZERO;
        for (Conta conta : contaRepository.findByUsuarioIdOrderByIdAsc(usuarioId)) {
            saldoConsolidado = saldoConsolidado.add(conta.getSaldo());
        }

        // balanço com polimorfismo: cada transação sabe se soma ou subtrai
        BigDecimal balanco = BigDecimal.ZERO;
        for (Transacao transacao : transacaoRepository.findByUsuarioIdAndDataBetween(usuarioId, inicio, fim)) {
            balanco = balanco.add(transacao.calcularImpactoNoSaldo());
        }

        BigDecimal totalReceitas = BigDecimal.ZERO;
        for (Receita receita : receitaRepository.findByUsuarioIdAndDataBetweenOrderByDataDescIdDesc(usuarioId, inicio, fim)) {
            totalReceitas = totalReceitas.add(receita.getValor());
        }

        // despesas do mês somadas por categoria
        BigDecimal totalDespesas = BigDecimal.ZERO;
        Map<Long, BigDecimal> porCategoria = new LinkedHashMap<>();
        Map<Long, String> nomes = new LinkedHashMap<>();
        for (Despesa despesa : despesaRepository.findByUsuarioIdAndDataBetweenOrderByDataDescIdDesc(usuarioId, inicio, fim)) {
            totalDespesas = totalDespesas.add(despesa.getValor());
            porCategoria.merge(despesa.getCategoria().getId(), despesa.getValor(), BigDecimal::add);
            nomes.put(despesa.getCategoria().getId(), despesa.getCategoria().getNome());
        }

        List<GastoCategoriaResponse> gastos = new ArrayList<>();
        porCategoria.forEach((categoriaId, total) -> gastos.add(new GastoCategoriaResponse(categoriaId, nomes.get(categoriaId), duasCasas(total))));
        gastos.sort(Comparator.comparing(GastoCategoriaResponse::total).reversed()); // maior para o menor

        return new DashboardResponse(mes.toString(), duasCasas(saldoConsolidado), duasCasas(totalReceitas),
                duasCasas(totalDespesas), duasCasas(balanco), duasCasas(usuario.getRendaMensalBase()), gastos);
    }
}
