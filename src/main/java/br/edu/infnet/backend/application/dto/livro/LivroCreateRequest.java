package br.edu.infnet.backend.application.dto.livro;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class LivroCreateRequest {
  @NotNull
  private Long usuarioId;

  @Size(min = 5)
  @NotNull
  private String titulo;
  @Size(min = 5)
  @NotNull
  private String autor;
  @Size(min = 5)
  @NotNull
  private String isbn;
}
