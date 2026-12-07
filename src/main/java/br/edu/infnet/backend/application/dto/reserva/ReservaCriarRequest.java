package br.edu.infnet.backend.application.dto.reserva;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record ReservaCriarRequest(@NotNull @Positive Long livroId, @Positive Long membroId) {
}
