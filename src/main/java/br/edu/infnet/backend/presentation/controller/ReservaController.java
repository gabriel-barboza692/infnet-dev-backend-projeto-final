package br.edu.infnet.backend.presentation.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import br.edu.infnet.backend.application.dto.reserva.ReservaAtualizarRequest;
import br.edu.infnet.backend.application.dto.reserva.ReservaCriarRequest;
import br.edu.infnet.backend.application.dto.reserva.ReservaResponse;
import br.edu.infnet.backend.application.service.reserva.ReservaService;
import br.edu.infnet.backend.config.JWTUserData;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/reservas")
@RequiredArgsConstructor
public class ReservaController {
  private final ReservaService reservas;

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public ReservaResponse criar(@Valid @RequestBody ReservaCriarRequest request,
      @AuthenticationPrincipal JWTUserData usuario) {
    return reservas.criar(usuario.userId(), request);
  }

  @GetMapping
  public List<ReservaResponse> listar(@AuthenticationPrincipal JWTUserData usuario) {
    return reservas.listar(usuario.userId());
  }

  @PatchMapping("/{id}")
  public ReservaResponse atualizar(@PathVariable @Positive Long id, @Valid @RequestBody ReservaAtualizarRequest request,
      @AuthenticationPrincipal JWTUserData usuario) {
    return reservas.atualizar(usuario.userId(), id, request.situacao());
  }
}
