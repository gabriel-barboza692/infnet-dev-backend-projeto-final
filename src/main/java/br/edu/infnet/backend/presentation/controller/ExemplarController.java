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

import br.edu.infnet.backend.application.dto.exemplar.ExemplarAtualizarRequest;
import br.edu.infnet.backend.application.dto.exemplar.ExemplarCriarRequest;
import br.edu.infnet.backend.application.dto.exemplar.ExemplarResponse;
import br.edu.infnet.backend.application.dto.livro.DisponibilidadeLivroResponse;
import br.edu.infnet.backend.application.service.exemplar.ExemplarService;
import br.edu.infnet.backend.config.JWTUserData;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ExemplarController {
  private final ExemplarService exemplares;

  @GetMapping("/livros/{livroId}/exemplares")
  public List<ExemplarResponse> listar(@PathVariable @Positive Long livroId) {
    return exemplares.listar(livroId);
  }

  @GetMapping("/livros/{livroId}/disponibilidade")
  public DisponibilidadeLivroResponse consultarDisponibilidade(@PathVariable @Positive Long livroId) {
    return exemplares.consultarDisponibilidade(livroId);
  }

  @PostMapping("/livros/{livroId}/exemplares")
  public ResponseEntity<ExemplarResponse> cadastrar(@PathVariable @Positive Long livroId,
      @Valid @RequestBody ExemplarCriarRequest request, @AuthenticationPrincipal JWTUserData usuario) {
    ExemplarResponse exemplar = exemplares.cadastrar(usuario.userId(), livroId, request);
    return ResponseEntity.created(URI.create("/api/exemplares/" + exemplar.id())).body(exemplar);
  }

  @GetMapping("/exemplares/{id}")
  public ExemplarResponse consultar(@PathVariable @Positive Long id) {
    return exemplares.consultar(id);
  }

  @PatchMapping("/exemplares/{id}")
  public ExemplarResponse atualizar(@PathVariable @Positive Long id, @Valid @RequestBody ExemplarAtualizarRequest request,
      @AuthenticationPrincipal JWTUserData usuario) {
    return exemplares.atualizar(usuario.userId(), id, request);
  }

  @DeleteMapping("/exemplares/{id}")
  public ResponseEntity<Void> remover(@PathVariable @Positive Long id, @AuthenticationPrincipal JWTUserData usuario) {
    exemplares.remover(usuario.userId(), id);
    return ResponseEntity.noContent().build();
  }
}
