package br.edu.infnet.backend.presentation.controller;

import java.util.List;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import br.edu.infnet.backend.application.dto.multa.MultaResponse;
import br.edu.infnet.backend.application.dto.multa.MultaResponse.Situacao;
import br.edu.infnet.backend.application.service.multa.MultaService;
import br.edu.infnet.backend.config.JWTUserData;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/multas")
@RequiredArgsConstructor
public class MultaController {
  private final MultaService multas;

  @GetMapping
  public List<MultaResponse> listar(@AuthenticationPrincipal JWTUserData usuario,
      @RequestParam(required = false) @Positive Long membroId, @RequestParam(required = false) Situacao situacao) {
    return multas.listar(usuario.userId(), membroId, situacao);
  }

  @PatchMapping("/{id}/pagamento")
  public MultaResponse quitar(@PathVariable @Positive Long id, @AuthenticationPrincipal JWTUserData usuario) {
    return multas.quitar(usuario.userId(), id);
  }
}
