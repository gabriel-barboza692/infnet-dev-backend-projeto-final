package br.edu.infnet.backend.application.service.emprestimo;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.edu.infnet.backend.application.service.AcessoBiblioteca;
import br.edu.infnet.backend.domain.entity.Emprestimo;
import br.edu.infnet.backend.domain.entity.Multa;
import br.edu.infnet.backend.domain.exception.RecursoNaoEncontradoException;
import br.edu.infnet.backend.domain.repository.EmprestimoRepository;
import br.edu.infnet.backend.domain.repository.LivroRepository;
import br.edu.infnet.backend.domain.repository.MultaRepository;

@Service
public class DevolverEmprestimoService {
  private final EmprestimoRepository emprestimoRepository;
  private final MultaRepository multaRepository;
  private final LivroRepository livroRepository;
  private final Clock relogioDaBiblioteca;
  private final BigDecimal multaPorDia;

  public DevolverEmprestimoService(EmprestimoRepository emprestimoRepository, MultaRepository multaRepository,
      LivroRepository livroRepository, Clock relogioDaBiblioteca,
      @Value("${biblioteca.circulacao.multa-por-dia}") BigDecimal multaPorDia) {
    this.emprestimoRepository = emprestimoRepository;
    this.multaRepository = multaRepository;
    this.livroRepository = livroRepository;
    this.relogioDaBiblioteca = relogioDaBiblioteca;
    this.multaPorDia = multaPorDia;
  }

  @Transactional
  public Emprestimo devolverEmprestimo(Long emprestimoId, Long membroId) {
    Emprestimo emprestimo = emprestimoRepository.buscarParaAtualizacao(emprestimoId)
        .orElseThrow(() -> new RecursoNaoEncontradoException("Empréstimo com ID " + emprestimoId + " não encontrado."));
    AcessoBiblioteca.exigirTitular(membroId, emprestimo.getUsuario().getId());
    // Serializa a devolução com a checagem de disponibilidade para reserva do título.
    livroRepository.buscarParaAtualizacao(emprestimo.getExemplar().getLivro().getId()).orElseThrow();
    emprestimo.registrarDevolucao(LocalDate.now(relogioDaBiblioteca));

    long diasDeAtraso = emprestimo.diasDeAtraso();
    if (diasDeAtraso > 0) {
      BigDecimal valor = multaPorDia.multiply(BigDecimal.valueOf(diasDeAtraso));
      multaRepository.save(new Multa(false, valor, emprestimo.getUsuario(), emprestimo));
    }
    return emprestimo;
  }
}
