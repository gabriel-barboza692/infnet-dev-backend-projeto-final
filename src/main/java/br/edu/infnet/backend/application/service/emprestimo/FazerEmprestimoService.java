package br.edu.infnet.backend.application.service.emprestimo;

import java.time.Clock;
import java.time.LocalDate;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.edu.infnet.backend.application.service.AcessoBiblioteca;
import br.edu.infnet.backend.domain.entity.Emprestimo;
import br.edu.infnet.backend.domain.entity.Exemplar;
import br.edu.infnet.backend.domain.entity.Usuario;
import br.edu.infnet.backend.domain.exception.ExemplarImproprioException;
import br.edu.infnet.backend.domain.exception.ExemplarJaEmprestadoException;
import br.edu.infnet.backend.domain.exception.RecursoNaoEncontradoException;
import br.edu.infnet.backend.domain.exception.UsuarioNaoPodeRealizarEmprestimoException;
import br.edu.infnet.backend.domain.repository.EmprestimoRepository;
import br.edu.infnet.backend.domain.repository.ExemplarRepository;
import br.edu.infnet.backend.domain.repository.LivroRepository;
import br.edu.infnet.backend.domain.repository.UserRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class FazerEmprestimoService {
  private static final int LIMITE_EMPRESTIMOS_ATIVOS = 3;
  private static final int PRAZO_DEVOLUCAO = 14;

  private final EmprestimoRepository emprestimoRepository;
  private final UserRepository userRepository;
  private final ExemplarRepository exemplarRepository;
  private final LivroRepository livroRepository;
  private final Clock relogioDaBiblioteca;

  @Transactional
  public Emprestimo fazerEmprestimo(Long exemplarId, Long membroId) {
    // A reserva usa a mesma ordem de bloqueio do membro e do livro.
    Usuario membro = userRepository.buscarParaAtualizacao(membroId)
        .orElseThrow(() -> new RecursoNaoEncontradoException("Membro com ID " + membroId + " não encontrado."));
    AcessoBiblioteca.exigirCadastroValido(membro);
    if (emprestimoRepository.countByUsuario_IdAndDataEfetivaDeDevolucaoIsNull(membroId) >= LIMITE_EMPRESTIMOS_ATIVOS) {
      throw new UsuarioNaoPodeRealizarEmprestimoException(
          "O limite de " + LIMITE_EMPRESTIMOS_ATIVOS + " empréstimos ativos foi atingido.");
    }

    Long livroId = exemplarRepository.buscarLivroId(exemplarId)
        .orElseThrow(() -> exemplarNaoEncontrado(exemplarId));
    livroRepository.buscarParaAtualizacao(livroId).orElseThrow(() -> exemplarNaoEncontrado(exemplarId));
    Exemplar exemplar = exemplarRepository.buscarParaAtualizacao(exemplarId)
        .orElseThrow(() -> exemplarNaoEncontrado(exemplarId));
    if (!exemplar.aptoParaUso()) {
      throw new ExemplarImproprioException();
    }
    if (emprestimoRepository.exemplarEstaEmprestado(exemplarId)) {
      throw new ExemplarJaEmprestadoException("O exemplar com ID " + exemplarId + " já está emprestado.");
    }

    LocalDate retirada = LocalDate.now(relogioDaBiblioteca);
    return emprestimoRepository.save(Emprestimo.builder()
        .usuario(membro)
        .exemplar(exemplar)
        .dataDeRetirada(retirada)
        .prazoDeDevolucao(retirada.plusDays(PRAZO_DEVOLUCAO))
        .build());
  }

  private RecursoNaoEncontradoException exemplarNaoEncontrado(Long exemplarId) {
    return new RecursoNaoEncontradoException("Exemplar com ID " + exemplarId + " não encontrado.");
  }
}
