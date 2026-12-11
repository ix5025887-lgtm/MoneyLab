package dev.projetoicaro.moneyLab.repository;

import dev.projetoicaro.moneyLab.model.Transacoes.Despesa;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

// como Despesa é subclasse de Transacao, as buscas daqui só trazem despesas
public interface DespesaRepository extends JpaRepository<Despesa, Long> {

    List<Despesa> findByUsuarioIdOrderByDataDescIdDesc(Long usuarioId);

    List<Despesa> findByUsuarioIdAndDataBetweenOrderByDataDescIdDesc(Long usuarioId, LocalDate inicio, LocalDate fim);

    Optional<Despesa> findByIdAndUsuarioId(Long id, Long usuarioId);
}
