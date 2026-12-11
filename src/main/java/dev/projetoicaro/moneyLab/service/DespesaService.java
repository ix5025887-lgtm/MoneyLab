package dev.projetoicaro.moneyLab.service;

import dev.projetoicaro.moneyLab.dto.DespesaRequest;
import dev.projetoicaro.moneyLab.exception.CampoInvalidoException;
import dev.projetoicaro.moneyLab.exception.NaoEncontradoException;
import dev.projetoicaro.moneyLab.model.Categoria;
import dev.projetoicaro.moneyLab.model.Contas.Conta;
import dev.projetoicaro.moneyLab.model.TipoCategoria;
import dev.projetoicaro.moneyLab.model.Transacoes.Despesa;
import dev.projetoicaro.moneyLab.repository.ContaRepository;
import dev.projetoicaro.moneyLab.repository.DespesaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.YearMonth;
import java.util.List;

@Service
public class DespesaService {

    private final DespesaRepository despesaRepository;
    private final ContaRepository contaRepository;
    private final CategoriaService categoriaService;
    private final UsuarioService usuarioService;

    public DespesaService(DespesaRepository despesaRepository, ContaRepository contaRepository,
                          CategoriaService categoriaService, UsuarioService usuarioService) {
        this.despesaRepository = despesaRepository;
        this.contaRepository = contaRepository;
        this.categoriaService = categoriaService;
        this.usuarioService = usuarioService;
    }

    //lista de despesas (mes nulo = todas), mais recentes primeiro
    public List<Despesa> listar(Long usuarioId, YearMonth mes) {
        if (mes == null) {
            return despesaRepository.findByUsuarioIdOrderByDataDescIdDesc(usuarioId);
        }
        return despesaRepository.findByUsuarioIdAndDataBetweenOrderByDataDescIdDesc(usuarioId, mes.atDay(1), mes.atEndOfMonth());
    }

    public Despesa buscar(Long id, Long usuarioId) {
        return despesaRepository.findByIdAndUsuarioId(id, usuarioId)
                .orElseThrow(() -> new NaoEncontradoException("Despesa não encontrada."));
    }

    //adicionar: saca da conta (se não tiver saldo/limite dá 422 e nada é salvo)
    @Transactional
    public Despesa criar(Long usuarioId, DespesaRequest dados) {
        Conta conta = contaRepository.findByIdAndUsuarioId(dados.contaId(), usuarioId)
                .orElseThrow(() -> new CampoInvalidoException("contaId", "Conta não encontrada."));
        Categoria categoria = categoriaService.buscarParaLancamento(dados.categoriaId(), usuarioId, TipoCategoria.DESPESA);

        Despesa despesa = new Despesa(usuarioService.buscar(usuarioId), conta, categoria,
                dados.descricao().trim(), dados.valor(), dados.data(), Boolean.TRUE.equals(dados.pago()));
        conta.sacar(despesa.getValor());
        contaRepository.save(conta);
        return despesaRepository.save(despesa);
    }

    //marcar como paga ou não paga (não mexe no saldo)
    @Transactional
    public Despesa marcarPago(Long id, Long usuarioId, Boolean pago) {
        Despesa despesa = buscar(id, usuarioId);
        despesa.setPago(pago);
        return despesaRepository.save(despesa);
    }

    //deletar: devolve o valor para a conta
    @Transactional
    public void excluir(Long id, Long usuarioId) {
        Despesa despesa = buscar(id, usuarioId);
        Conta conta = despesa.getConta();
        conta.depositar(despesa.getValor());
        contaRepository.save(conta);
        despesaRepository.delete(despesa);
    }
}
