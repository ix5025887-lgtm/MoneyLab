package dev.projetoicaro.moneyLab.service;

import dev.projetoicaro.moneyLab.dto.ContaRequest;
import dev.projetoicaro.moneyLab.exception.CampoInvalidoException;
import dev.projetoicaro.moneyLab.exception.ConflitoException;
import dev.projetoicaro.moneyLab.exception.NaoEncontradoException;
import dev.projetoicaro.moneyLab.model.Contas.Conta;
import dev.projetoicaro.moneyLab.model.Contas.TipoConta;
import dev.projetoicaro.moneyLab.model.Contas.contaCorrente;
import dev.projetoicaro.moneyLab.model.Contas.contaPoupanca;
import dev.projetoicaro.moneyLab.model.Usuario;
import dev.projetoicaro.moneyLab.repository.ContaRepository;
import dev.projetoicaro.moneyLab.repository.TransacaoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class ContaService {

    private final ContaRepository contaRepository;
    private final TransacaoRepository transacaoRepository;
    private final UsuarioService usuarioService;

    public ContaService(ContaRepository contaRepository, TransacaoRepository transacaoRepository, UsuarioService usuarioService) {
        this.contaRepository = contaRepository;
        this.transacaoRepository = transacaoRepository;
        this.usuarioService = usuarioService;
    }

    //lista de contas do usuário
    public List<Conta> listar(Long usuarioId) {return contaRepository.findByUsuarioIdOrderByIdAsc(usuarioId);}

    //buscar uma conta do usuário (de outro usuário = 404)
    public Conta buscar(Long id, Long usuarioId) {
        return contaRepository.findByIdAndUsuarioId(id, usuarioId)
                .orElseThrow(() -> new NaoEncontradoException("Conta não encontrada."));
    }

    //adicionar: o tipo escolhe a subclasse
    public Conta criar(Long usuarioId, ContaRequest dados) {
        Usuario usuario = usuarioService.buscar(usuarioId);
        BigDecimal saldoInicial = dados.saldoInicial() == null ? BigDecimal.ZERO : dados.saldoInicial();
        BigDecimal limite = dados.limiteChequeEspecial() == null ? BigDecimal.ZERO : dados.limiteChequeEspecial();
        String nome = dados.nome().trim();

        Conta conta;
        if (dados.tipo() == TipoConta.POUPANCA) {
            if (saldoInicial.compareTo(BigDecimal.ZERO) < 0) {
                throw new CampoInvalidoException("saldoInicial", "A poupança não pode começar negativa.");
            }
            conta = new contaPoupanca(usuario, nome, saldoInicial);
        } else {
            conta = new contaCorrente(usuario, nome, saldoInicial, limite);
        }
        return contaRepository.save(conta);
    }

    //editar: só nome e limite (tipo e saldo não mudam aqui)
    @Transactional
    public Conta atualizar(Long id, Long usuarioId, ContaRequest dados) {
        Conta conta = buscar(id, usuarioId);
        conta.setNome(dados.nome().trim());
        if (conta instanceof contaCorrente corrente) {
            corrente.setLimiteChequeEspecial(dados.limiteChequeEspecial() == null ? BigDecimal.ZERO : dados.limiteChequeEspecial());
        }
        return contaRepository.save(conta);
    }

    //deletar (não deixa se tiver lançamentos)
    public void excluir(Long id, Long usuarioId) {
        Conta conta = buscar(id, usuarioId);
        if (transacaoRepository.existsByContaId(conta.getId())) {
            throw new ConflitoException("A conta tem lançamentos. Exclua os lançamentos antes.");
        }
        contaRepository.delete(conta);
    }
}
