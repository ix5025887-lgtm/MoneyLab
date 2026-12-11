package dev.projetoicaro.moneyLab.service;

import dev.projetoicaro.moneyLab.dto.InvestimentoRequest;
import dev.projetoicaro.moneyLab.dto.ItemProjecaoResponse;
import dev.projetoicaro.moneyLab.dto.ProjecaoResponse;
import dev.projetoicaro.moneyLab.exception.NaoEncontradoException;
import dev.projetoicaro.moneyLab.interfaces.Rentavel;
import dev.projetoicaro.moneyLab.interfaces.Tributavel;
import dev.projetoicaro.moneyLab.model.Contas.Conta;
import dev.projetoicaro.moneyLab.model.Investimentos.*;
import dev.projetoicaro.moneyLab.model.Usuario;
import dev.projetoicaro.moneyLab.repository.ContaRepository;
import dev.projetoicaro.moneyLab.repository.InvestimentoRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static dev.projetoicaro.moneyLab.dto.Dinheiro.duasCasas;

@Service
public class InvestimentoService {

    private final InvestimentoRepository investimentoRepository;
    private final ContaRepository contaRepository;
    private final UsuarioService usuarioService;

    public InvestimentoService(InvestimentoRepository investimentoRepository, ContaRepository contaRepository,
                               UsuarioService usuarioService) {
        this.investimentoRepository = investimentoRepository;
        this.contaRepository = contaRepository;
        this.usuarioService = usuarioService;
    }

    //lista de investimentos do usuário
    public List<Investimento> listar(Long usuarioId) {return investimentoRepository.findByUsuarioIdOrderByIdAsc(usuarioId);}

    //adicionar: o tipoAtivo escolhe a subclasse (não debita de nenhuma conta no MVP)
    public Investimento criar(Long usuarioId, InvestimentoRequest dados) {
        Usuario usuario = usuarioService.buscar(usuarioId);
        String nome = dados.nomeAtivo().trim();
        LocalDate data = dados.dataAplicacao() == null ? LocalDate.now() : dados.dataAplicacao();

        Investimento investimento = switch (dados.tipoAtivo()) {
            case CDB -> new InvestimentoCdb(usuario, nome, dados.valorAplicado(), dados.taxaRendimentoAnual(), data);
            case TESOURO -> new InvestimentoTesouro(usuario, nome, dados.valorAplicado(), dados.taxaRendimentoAnual(), data);
            case LCI_LCA -> new InvestimentoLciLca(usuario, nome, dados.valorAplicado(), dados.taxaRendimentoAnual(), data);
            case ACAO -> new InvestimentoAcao(usuario, nome, dados.valorAplicado(), dados.taxaRendimentoAnual(), data);
        };
        return investimentoRepository.save(investimento);
    }

    //deletar
    public void excluir(Long id, Long usuarioId) {
        Investimento investimento = investimentoRepository.findByIdAndUsuarioId(id, usuarioId)
                .orElseThrow(() -> new NaoEncontradoException("Investimento não encontrado."));
        investimentoRepository.delete(investimento);
    }

    //projeção: junta investimentos e poupanças numa List<Rentavel> e calcula tudo do mesmo jeito
    public ProjecaoResponse projetar(Long usuarioId, int meses) {
        List<Rentavel> rentaveis = new ArrayList<>(listar(usuarioId));
        for (Conta conta : contaRepository.findByUsuarioIdOrderByIdAsc(usuarioId)) {
            if (conta instanceof Rentavel rentavel && conta.getSaldo().compareTo(BigDecimal.ZERO) > 0) {
                rentaveis.add(rentavel);
            }
        }

        List<ItemProjecaoResponse> itens = new ArrayList<>();
        BigDecimal totalAtual = BigDecimal.ZERO;
        BigDecimal totalRendimento = BigDecimal.ZERO;
        BigDecimal totalImposto = BigDecimal.ZERO;
        BigDecimal totalFinal = BigDecimal.ZERO;

        for (Rentavel item : rentaveis) {
            BigDecimal rendimento = item.calcularRendimentoProjetado(meses);
            // só quem é Tributavel paga imposto; o resto fica null (isento)
            BigDecimal imposto = item instanceof Tributavel tributavel ? tributavel.calcularImposto(rendimento) : null;
            BigDecimal valorFinal = item.getValorAtual().add(rendimento).subtract(imposto == null ? BigDecimal.ZERO : imposto);

            itens.add(new ItemProjecaoResponse(item.getOrigem(), item.getId(), item.getNome(), item.getTipoRentavel(),
                    duasCasas(item.getValorAtual()), item.getTaxaRendimentoAnual(), duasCasas(rendimento),
                    duasCasas(imposto), duasCasas(valorFinal)));

            totalAtual = totalAtual.add(item.getValorAtual());
            totalRendimento = totalRendimento.add(rendimento);
            totalImposto = totalImposto.add(imposto == null ? BigDecimal.ZERO : imposto);
            totalFinal = totalFinal.add(valorFinal);
        }
        return new ProjecaoResponse(meses, itens, duasCasas(totalAtual), duasCasas(totalRendimento),
                duasCasas(totalImposto), duasCasas(totalFinal));
    }
}
