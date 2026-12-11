package dev.projetoicaro.moneyLab.dto;

public record LoginResponse(String token, String tipo, UsuarioResponse usuario) {
}
