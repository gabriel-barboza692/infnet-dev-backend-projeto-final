package br.edu.infnet.backend.presentation.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.edu.infnet.backend.application.dto.livro.LivroAtualizarRequest;
import br.edu.infnet.backend.application.dto.livro.LivroCreateRequest;
import br.edu.infnet.backend.application.dto.livro.LivroResponse;
import br.edu.infnet.backend.application.service.livro.AdicionarLivroService;
import br.edu.infnet.backend.application.service.livro.AtualizarLivroService;
import br.edu.infnet.backend.application.service.livro.RemoverLivroService;
import br.edu.infnet.backend.config.JWTUserData;
import br.edu.infnet.backend.domain.entity.Livro;
import br.edu.infnet.backend.domain.exception.RecursoNaoEncontradoException;
import br.edu.infnet.backend.domain.repository.LivroRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/livros")
@RequiredArgsConstructor
public class LivroController {
  private final AdicionarLivroService adicionarLivroService;
  private final RemoverLivroService removerLivroService;
  private final AtualizarLivroService atualizarLivroService;
  private final LivroRepository livroRepository;

  @GetMapping()
  public ResponseEntity<List<LivroResponse>> findAll() {
    List<Livro> livros = livroRepository.findAll();
    List<LivroResponse> livrosResponse = livros.stream()
        .map((l) -> new LivroResponse(l.getId(), l.getTitulo(), l.getAutor().nome(), l.getIsbn().value())).toList();
    return ResponseEntity.ok(livrosResponse);
  }

  @GetMapping("/{id}")
  public ResponseEntity<LivroResponse> findById(@PathVariable Long id) {
    Livro livro = livroRepository.findById(id)
        .orElseThrow(() -> new RecursoNaoEncontradoException("Livro com id: " + id + " não foi encontrado"));
    LivroResponse livroResponse = new LivroResponse(livro.getId(), livro.getTitulo(), livro.getAutor().nome(),
        livro.getIsbn().value());
    return ResponseEntity.ok(livroResponse);
  }

  @PostMapping()
  public ResponseEntity<LivroResponse> criarLivro(@Valid @RequestBody LivroCreateRequest request,
      @AuthenticationPrincipal JWTUserData usuario) {
    LivroResponse livroResponse = adicionarLivroService.adicionar(usuario.userId(), request);
    return ResponseEntity.status(HttpStatus.CREATED).body(livroResponse);
  }

  @PutMapping("/{id}")
  public ResponseEntity<LivroResponse> atualizarLivro(@PathVariable Long id,
      @Valid @RequestBody LivroAtualizarRequest request,
      @AuthenticationPrincipal JWTUserData usuario) {
    return ResponseEntity.ok(atualizarLivroService.atualizar(usuario.userId(), id, request));
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> removerLivro(@PathVariable Long id,
      @AuthenticationPrincipal JWTUserData usuario) {
    removerLivroService.remover(usuario.userId(), id);
    return ResponseEntity.noContent().build();
  }

}
