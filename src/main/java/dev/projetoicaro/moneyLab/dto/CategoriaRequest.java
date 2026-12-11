package dev.projetoicaro.moneyLab.dto;

import dev.projetoicaro.moneyLab.model.TipoCategoria;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CategoriaRequest(
        @NotBlank(message = "Informe o nome.") String nome,
        @NotNull(message = "Tipo deve ser RECEITA ou DESPESA.") TipoCategoria tipo) {
}
