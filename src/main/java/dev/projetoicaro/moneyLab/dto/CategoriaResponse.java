package dev.projetoicaro.moneyLab.dto;

import dev.projetoicaro.moneyLab.model.Categoria;
import dev.projetoicaro.moneyLab.model.TipoCategoria;

public record CategoriaResponse(Long id, String nome, TipoCategoria tipo, boolean padrao) {

    public static CategoriaResponse from(Categoria categoria) {
        return new CategoriaResponse(categoria.getId(), categoria.getNome(), categoria.getTipo(), categoria.isPadrao());
    }
}
