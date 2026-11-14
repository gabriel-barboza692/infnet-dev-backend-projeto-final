package br.edu.infnet.backend.application.dto.livro;

import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class LivroCreateResponse {
  private Long id;
  @Size(min = 5)
  private String titulo;
  @Size(min = 5)
  private String autor;
  @Size(min = 5)
  private String isbn;
}
