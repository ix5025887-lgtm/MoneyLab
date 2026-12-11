package dev.projetoicaro.moneyLab.service;

import dev.projetoicaro.moneyLab.dto.ReceitaRequest;
import dev.projetoicaro.moneyLab.exception.CampoInvalidoException;
import dev.projetoicaro.moneyLab.exception.NaoEncontradoException;
import dev.projetoicaro.moneyLab.model.Categoria;
import dev.projetoicaro.moneyLab.model.Contas.Conta;
import dev.projetoicaro.moneyLab.model.TipoCategoria;
import dev.projetoicaro.moneyLab.model.Transacoes.Receita;
import dev.projetoicaro.moneyLab.repository.ContaRepository;
import dev.projetoicaro.moneyLab.repository.ReceitaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.YearMonth;
import java.util.List;

@Service
public class ReceitaService {

    private final ReceitaRepository receitaRepository;
    private final ContaRepository contaRepository;
    private final CategoriaService categoriaService;
    private final UsuarioService usuarioService;

    public ReceitaService(ReceitaRepository receitaRepository, ContaRepository contaRepository,
                          CategoriaService categoriaService, UsuarioService usuarioService) {
        this.receitaRepository = receitaRepository;
        this.contaRepository = contaRepository;
        this.categoriaService = categoriaService;
        this.usuarioService = usuarioService;
    }

    //lista de receitas (mes nulo = todas), mais recentes primeiro
    public List<Receita> listar(Long usuarioId, YearMonth mes) {
        if (mes == null) {
            return receitaRepository.findByUsuarioIdOrderByDataDescIdDesc(usuarioId);
        }
        return receitaRepository.findByUsuarioIdAndDataBetweenOrderByDataDescIdDesc(usuarioId, mes.atDay(1), mes.atEndOfMonth());
    }

    //adicionar: deposita na conta e salva tudo junto (@Transactional)
    @Transactional
    public Receita criar(Long usuarioId, ReceitaRequest dados) {
        Conta conta = contaRepository.findByIdAndUsuarioId(dados.contaId(), usuarioId)
                .orElseThrow(() -> new CampoInvalidoException("contaId", "Conta não encontrada."));
        Categoria categoria = categoriaService.buscarParaLancamento(dados.categoriaId(), usuarioId, TipoCategoria.RECEITA);

        Receita receita = new Receita(usuarioService.buscar(usuarioId), conta, categoria,
                dados.descricao().trim(), dados.valor(), dados.data(), dados.subtipo());
        conta.depositar(receita.getValor());
        contaRepository.save(conta);
        return receitaRepository.save(receita);
    }

    //deletar: tira o valor da conta de volta (se a poupança ficar negativa, dá 422 e nada muda)
    @Transactional
    public void excluir(Long id, Long usuarioId) {
        Receita receita = receitaRepository.findByIdAndUsuarioId(id, usuarioId)
                .orElseThrow(() -> new NaoEncontradoException("Lançamento não encontrado."));
        Conta conta = receita.getConta();
        conta.sacar(receita.getValor());
        contaRepository.save(conta);
        receitaRepository.delete(receita);
    }
}
