package br.edu.infnet.backend.application.service.emprestimo;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.edu.infnet.backend.application.dto.emprestimo.EmprestimoResponse;
import br.edu.infnet.backend.application.service.AcessoBiblioteca;
import br.edu.infnet.backend.domain.entity.Emprestimo;
import br.edu.infnet.backend.domain.entity.Usuario;
import br.edu.infnet.backend.domain.exception.RecursoNaoEncontradoException;
import br.edu.infnet.backend.domain.repository.EmprestimoRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ConsultarEmprestimoService {
  private final EmprestimoRepository emprestimoRepository;
  private final AcessoBiblioteca acessoBiblioteca;

  public List<EmprestimoResponse> listar(Long usuarioId) {
    Usuario usuario = acessoBiblioteca.buscarUsuarioAutenticado(usuarioId);
    List<Emprestimo> emprestimos = usuario.podeAdministrarBiblioteca()
        ? emprestimoRepository.findAllByOrderByIdDesc()
        : emprestimoRepository.findByUsuario_IdOrderByIdDesc(usuarioId);
    return emprestimos.stream().map(EmprestimoResponse::de).toList();
  }

  public EmprestimoResponse consultar(Long usuarioId, Long emprestimoId) {
    Usuario usuario = acessoBiblioteca.buscarUsuarioAutenticado(usuarioId);
    Emprestimo emprestimo = emprestimoRepository.findById(emprestimoId)
        .orElseThrow(() -> new RecursoNaoEncontradoException("Empréstimo com ID " + emprestimoId + " não encontrado."));
    if (!usuario.podeAdministrarBiblioteca()) {
      AcessoBiblioteca.exigirTitular(usuarioId, emprestimo.getUsuario().getId());
    }
    return EmprestimoResponse.de(emprestimo);
  }
}
