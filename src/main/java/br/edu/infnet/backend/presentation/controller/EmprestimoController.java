package br.edu.infnet.backend.presentation.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.edu.infnet.backend.application.dto.emprestimo.DecisaoSolicitacaoRequest;
import br.edu.infnet.backend.application.dto.emprestimo.DevolucaoRequest;
import br.edu.infnet.backend.application.dto.emprestimo.EmprestimoRequest;
import br.edu.infnet.backend.application.dto.emprestimo.EmprestimoResponse;
import br.edu.infnet.backend.application.dto.emprestimo.SolicitacaoCirculacaoResponse;
import br.edu.infnet.backend.application.service.emprestimo.ConsultarEmprestimoService;
import br.edu.infnet.backend.application.service.emprestimo.SolicitacaoCirculacaoService;
import br.edu.infnet.backend.config.JWTUserData;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class EmprestimoController {
  private final ConsultarEmprestimoService consultarEmprestimoService;
  private final SolicitacaoCirculacaoService solicitacaoCirculacaoService;

  @PostMapping("/solicitacoes/emprestimos")
  public ResponseEntity<SolicitacaoCirculacaoResponse> solicitarEmprestimo(@Valid @RequestBody EmprestimoRequest request,
      @AuthenticationPrincipal JWTUserData usuario) {
    return ResponseEntity.status(HttpStatus.CREATED)
        .body(solicitacaoCirculacaoService.solicitarEmprestimo(usuario.userId(), request));
  }

  @PostMapping("/solicitacoes/devolucoes")
  public ResponseEntity<SolicitacaoCirculacaoResponse> solicitarDevolucao(@Valid @RequestBody DevolucaoRequest request,
      @AuthenticationPrincipal JWTUserData usuario) {
    return ResponseEntity.status(HttpStatus.CREATED)
        .body(solicitacaoCirculacaoService.solicitarDevolucao(usuario.userId(), request));
  }

  @GetMapping("/solicitacoes")
  public ResponseEntity<List<SolicitacaoCirculacaoResponse>> listarSolicitacoes(
      @AuthenticationPrincipal JWTUserData usuario) {
    return ResponseEntity.ok(solicitacaoCirculacaoService.listar(usuario.userId()));
  }

  @PostMapping("/solicitacoes/{id}/decisao")
  public ResponseEntity<SolicitacaoCirculacaoResponse> decidirSolicitacao(@PathVariable @Positive Long id,
      @Valid @RequestBody DecisaoSolicitacaoRequest request, @AuthenticationPrincipal JWTUserData usuario) {
    return ResponseEntity.ok(solicitacaoCirculacaoService.decidir(usuario.userId(), id, request.getDecisao()));
  }

  @GetMapping("/emprestimos")
  public ResponseEntity<List<EmprestimoResponse>> listarEmprestimos(@AuthenticationPrincipal JWTUserData usuario) {
    return ResponseEntity.ok(consultarEmprestimoService.listar(usuario.userId()));
  }

  @GetMapping("/emprestimos/{id}")
  public ResponseEntity<EmprestimoResponse> consultarEmprestimo(@PathVariable @Positive Long id,
      @AuthenticationPrincipal JWTUserData usuario) {
    return ResponseEntity.ok(consultarEmprestimoService.consultar(usuario.userId(), id));
  }
}
