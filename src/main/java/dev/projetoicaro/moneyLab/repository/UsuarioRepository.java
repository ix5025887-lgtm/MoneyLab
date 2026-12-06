package dev.projetoicaro.moneyLab.repository;

import dev.projetoicaro.moneyLab.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

}
