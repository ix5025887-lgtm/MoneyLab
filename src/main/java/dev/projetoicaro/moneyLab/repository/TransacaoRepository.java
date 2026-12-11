package dev.projetoicaro.moneyLab.repository;

import dev.projetoicaro.moneyLab.model.Transacoes.Transacao;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

// receitas e despesas juntas (usado no dashboard)
public interface TransacaoRepository extends JpaRepository<Transacao, Long> {

    List<Transacao> findByUsuarioIdAndDataBetween(Long usuarioId, LocalDate inicio, LocalDate fim);

    boolean existsByContaId(Long contaId);
}
