package dev.projetoicaro.moneyLab.dto;

import jakarta.validation.constraints.NotNull;

public record PagoRequest(@NotNull(message = "Informe se está pago.") Boolean pago) {
}
