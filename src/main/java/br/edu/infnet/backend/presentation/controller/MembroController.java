package br.edu.infnet.backend.presentation.controller;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.edu.infnet.backend.application.dto.usuario.MembroAtualizarRequest;
import br.edu.infnet.backend.application.dto.usuario.MembroResponse;
import br.edu.infnet.backend.application.dto.usuario.RegisterUsuarioRequest;
import br.edu.infnet.backend.application.service.usuario.MembroService;
import br.edu.infnet.backend.config.JWTUserData;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/membros")
@RequiredArgsConstructor
public class MembroController {
  private final MembroService membros;

  @PostMapping
  public ResponseEntity<MembroResponse> cadastrar(@Valid @RequestBody RegisterUsuarioRequest request,
      @AuthenticationPrincipal JWTUserData usuario) {
    MembroResponse membro = membros.cadastrar(usuario.userId(), request);
    return ResponseEntity.created(URI.create("/api/membros/" + membro.id())).body(membro);
  }

  @GetMapping
  public List<MembroResponse> listar(@AuthenticationPrincipal JWTUserData usuario) {
    return membros.listar(usuario.userId());
  }

  @GetMapping("/{id}")
  public MembroResponse consultar(@PathVariable @Positive Long id, @AuthenticationPrincipal JWTUserData usuario) {
    return membros.consultar(usuario.userId(), id);
  }

  @PatchMapping("/{id}")
  public MembroResponse atualizar(@PathVariable @Positive Long id, @Valid @RequestBody MembroAtualizarRequest request,
      @AuthenticationPrincipal JWTUserData usuario) {
    return membros.atualizar(usuario.userId(), id, request);
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> desativar(@PathVariable @Positive Long id, @AuthenticationPrincipal JWTUserData usuario) {
    membros.desativar(usuario.userId(), id);
    return ResponseEntity.noContent().build();
  }
}
