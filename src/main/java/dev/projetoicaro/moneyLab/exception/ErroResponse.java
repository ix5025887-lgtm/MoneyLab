package dev.projetoicaro.moneyLab.exception;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.Map;

// Formato de erro que o frontend entende: { "mensagem": "...", "campos": { "email": "..." } }
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ErroResponse(String mensagem, Map<String, String> campos) {

    public ErroResponse(String mensagem) {
        this(mensagem, null);
    }
}
