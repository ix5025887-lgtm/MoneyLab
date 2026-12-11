package dev.projetoicaro.moneyLab.repository;

import dev.projetoicaro.moneyLab.model.Categoria;
import dev.projetoicaro.moneyLab.model.TipoCategoria;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CategoriaRepository extends JpaRepository<Categoria, Long> {

    // categorias padrão (usuario nulo) + as do usuário; tipo nulo = todos os tipos
    @Query("select c from Categoria c where (c.usuario is null or c.usuario.id = :usuarioId) " +
           "and (:tipo is null or c.tipo = :tipo) order by c.id")
    List<Categoria> buscarVisiveis(@Param("usuarioId") Long usuarioId, @Param("tipo") TipoCategoria tipo);

    @Query("select c from Categoria c where c.id = :id and (c.usuario is null or c.usuario.id = :usuarioId)")
    Optional<Categoria> buscarVisivel(@Param("id") Long id, @Param("usuarioId") Long usuarioId);
}
