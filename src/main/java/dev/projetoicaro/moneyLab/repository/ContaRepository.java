package dev.projetoicaro.moneyLab.repository;

import dev.projetoicaro.moneyLab.model.Contas.Conta;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ContaRepository extends JpaRepository<Conta, Long> {

    List<Conta> findByUsuarioIdOrderByIdAsc(Long usuarioId);

    // só acha se a conta for do usuário
    Optional<Conta> findByIdAndUsuarioId(Long id, Long usuarioId);
}
