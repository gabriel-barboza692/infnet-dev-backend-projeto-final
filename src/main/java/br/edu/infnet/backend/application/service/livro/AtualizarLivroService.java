package br.edu.infnet.backend.application.service.livro;

import org.springframework.stereotype.Service;

import br.edu.infnet.backend.application.dto.livro.LivroAtualizarRequest;
import br.edu.infnet.backend.application.dto.livro.LivroAtualizarResponse;
import br.edu.infnet.backend.domain.entity.Livro;
import br.edu.infnet.backend.domain.entity.Usuario;
import br.edu.infnet.backend.domain.exception.RecursoNaoEncontradoException;
import br.edu.infnet.backend.domain.exception.UsuarioNaoPodeAlterarRecursoException;
import br.edu.infnet.backend.domain.repository.LivroRepository;
import br.edu.infnet.backend.domain.repository.UserRepository;
import br.edu.infnet.backend.domain.vo.AutorVO;
import br.edu.infnet.backend.domain.vo.ISBNVO;
import lombok.AllArgsConstructor;

@AllArgsConstructor
@Service
public class AtualizarLivroService {
  private final UserRepository userRepository;
  private final LivroRepository livroRepository;

  public LivroAtualizarResponse atualizar(LivroAtualizarRequest request) {
    podeAtualizarLivro(request.getUsuarioId());
    Livro livro = findLivroById(request.getLivroId());
    ISBNVO isbnvo = new ISBNVO(request.getIsbn());
    AutorVO autorVO = new AutorVO(request.getAutor());
    livro.setAutor(autorVO);
    livro.setIsbn(isbnvo);
    livro.setTitulo(request.getTitulo());
    livroRepository.save(livro);
    LivroAtualizarResponse livroAtualizarResponse = new LivroAtualizarResponse(livro.getId(), livro.getTitulo(),
        livro.getAutor().nome(), livro.getIsbn().value());
    return livroAtualizarResponse;
  }

  private Livro findLivroById(Long livroId) {
    return livroRepository.findById(livroId)
        .orElseThrow(() -> new RecursoNaoEncontradoException("Livro com id: " + livroId + " não foi encontrado"));
  }

  private void podeAtualizarLivro(Long usuarioId) {
    Usuario usuario = userRepository.findById(usuarioId).orElseThrow(() -> new RecursoNaoEncontradoException(
        "Usuario com id: " + usuarioId + " não encontrado"));
    if (!Livro.podeAlterarLivro(usuario)) {
      throw new UsuarioNaoPodeAlterarRecursoException("Usuário não possui permissão para criar um novo livro");
    }
  }
}
