package br.edu.infnet.backend.application.service.exemplar;

import java.util.List;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.edu.infnet.backend.application.dto.exemplar.ExemplarAtualizarRequest;
import br.edu.infnet.backend.application.dto.exemplar.ExemplarCriarRequest;
import br.edu.infnet.backend.application.dto.exemplar.ExemplarResponse;
import br.edu.infnet.backend.application.dto.livro.DisponibilidadeLivroResponse;
import br.edu.infnet.backend.application.service.AcessoBiblioteca;
import br.edu.infnet.backend.domain.entity.Exemplar;
import br.edu.infnet.backend.domain.entity.Livro;
import br.edu.infnet.backend.domain.exception.ConflitoDeRecursoException;
import br.edu.infnet.backend.domain.exception.RecursoNaoEncontradoException;
import br.edu.infnet.backend.domain.repository.ExemplarRepository;
import br.edu.infnet.backend.domain.repository.ExemplarRepository.DisponibilidadeExemplar;
import br.edu.infnet.backend.domain.repository.LivroRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ExemplarService {
  private final ExemplarRepository exemplares;
  private final LivroRepository livros;
  private final AcessoBiblioteca acesso;

  public List<ExemplarResponse> listar(Long livroId) {
    exigirLivro(livroId);
    return exemplares.findByLivro_IdOrderById(livroId).stream().map(ExemplarResponse::de).toList();
  }

  public ExemplarResponse consultar(Long exemplarId) {
    return exemplares.findById(exemplarId).map(ExemplarResponse::de)
        .orElseThrow(() -> exemplarNaoEncontrado(exemplarId));
  }

  public DisponibilidadeLivroResponse consultarDisponibilidade(Long livroId) {
    exigirLivro(livroId);
    List<DisponibilidadeExemplar> disponibilidade = exemplares.buscarDisponibilidade(livroId);
    long disponiveis = 0;
    long emprestados = 0;
    for (DisponibilidadeExemplar item : disponibilidade) {
      if (item.isEmprestado()) {
        emprestados++;
      } else if (item.getExemplar().aptoParaUso()) {
        disponiveis++;
      }
    }
    return new DisponibilidadeLivroResponse(livroId, disponibilidade.size(), disponiveis, emprestados,
        disponibilidade.size() - disponiveis - emprestados);
  }

  @Transactional
  public ExemplarResponse cadastrar(Long usuarioId, Long livroId, ExemplarCriarRequest request) {
    acesso.autorizarEquipe(usuarioId);
    Livro livro = livros.buscarParaAtualizacao(livroId).orElseThrow(() -> livroNaoEncontrado(livroId));
    Exemplar exemplar = new Exemplar(null, request.codigoDePatrimonio(), request.estadoDeConservacao(),
        livro, Boolean.TRUE.equals(request.bloqueadoParaUso()));
    return ExemplarResponse.de(exemplares.save(exemplar));
  }

  @Transactional
  public ExemplarResponse atualizar(Long usuarioId, Long exemplarId, ExemplarAtualizarRequest request) {
    acesso.autorizarEquipe(usuarioId);
    Exemplar exemplar = buscarParaAtualizacao(exemplarId);
    if (request.codigoDePatrimonio() != null) {
      exemplar.setCodigoDePatrimonio(request.codigoDePatrimonio());
    }
    if (request.estadoDeConservacao() != null) {
      exemplar.setEstadoDeConservacaoExemplar(request.estadoDeConservacao());
    }
    if (request.bloqueadoParaUso() != null) {
      exemplar.setBloqueadoParaUso(request.bloqueadoParaUso());
    }
    return ExemplarResponse.de(exemplar);
  }

  @Transactional
  public void remover(Long usuarioId, Long exemplarId) {
    acesso.autorizarEquipe(usuarioId);
    Exemplar exemplar = buscarParaAtualizacao(exemplarId);
    try {
      exemplares.delete(exemplar);
      exemplares.flush();
    } catch (DataIntegrityViolationException exception) {
      throw new ConflitoDeRecursoException(
          "O exemplar tem empréstimos ou solicitações vinculadas. Bloqueie o exemplar para retirá-lo de circulação.");
    }
  }

  private Exemplar buscarParaAtualizacao(Long exemplarId) {
    return exemplares.buscarParaAtualizacao(exemplarId).orElseThrow(() -> exemplarNaoEncontrado(exemplarId));
  }

  private void exigirLivro(Long livroId) {
    if (!livros.existsById(livroId)) {
      throw livroNaoEncontrado(livroId);
    }
  }

  private RecursoNaoEncontradoException livroNaoEncontrado(Long livroId) {
    return new RecursoNaoEncontradoException("Livro com ID " + livroId + " não encontrado.");
  }

  private RecursoNaoEncontradoException exemplarNaoEncontrado(Long exemplarId) {
    return new RecursoNaoEncontradoException("Exemplar com ID " + exemplarId + " não encontrado.");
  }
}
