package dev.projetoicaro.moneyLab.repository;

import dev.projetoicaro.moneyLab.model.Transacoes.Receita;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

// como Receita é subclasse de Transacao, as buscas daqui só trazem receitas
public interface ReceitaRepository extends JpaRepository<Receita, Long> {

    List<Receita> findByUsuarioIdOrderByDataDescIdDesc(Long usuarioId);

    List<Receita> findByUsuarioIdAndDataBetweenOrderByDataDescIdDesc(Long usuarioId, LocalDate inicio, LocalDate fim);

    Optional<Receita> findByIdAndUsuarioId(Long id, Long usuarioId);
}
