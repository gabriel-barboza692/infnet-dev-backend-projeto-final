package br.edu.infnet.backend.application.service.livro;

import org.springframework.stereotype.Service;

import br.edu.infnet.backend.application.dto.livro.LivroDeleteRequest;
import br.edu.infnet.backend.domain.entity.Livro;
import br.edu.infnet.backend.domain.entity.Usuario;
import br.edu.infnet.backend.domain.exception.RecursoNaoEncontradoException;
import br.edu.infnet.backend.domain.exception.UsuarioNaoPodeAlterarRecursoException;
import br.edu.infnet.backend.domain.repository.LivroRepository;
import br.edu.infnet.backend.domain.repository.UserRepository;
import lombok.AllArgsConstructor;

@AllArgsConstructor
@Service
public class RemoverLivroService {
  private final UserRepository userRepository;
  private final LivroRepository livroRepository;

  public void remover(LivroDeleteRequest request) {
    podeRemoverLivro(request.getUsuarioId());
    Livro livro = findLivroById(request.getLivroId());
    livroRepository.delete(livro);
  }

  private Livro findLivroById(Long livroId) {
    return livroRepository.findById(livroId)
        .orElseThrow(() -> new RecursoNaoEncontradoException("Livro com id: " + livroId + " não foi encontrado"));
  }

  private void podeRemoverLivro(Long usuarioId) {
    Usuario usuario = userRepository.findById(usuarioId).orElseThrow(() -> new RecursoNaoEncontradoException(
        "Usuario com id: " + usuarioId + " não encontrado"));
    if (!Livro.podeAlterarLivro(usuario)) {
      throw new UsuarioNaoPodeAlterarRecursoException("Usuário não possui permissão para criar um novo livro");
    }
  }
}
