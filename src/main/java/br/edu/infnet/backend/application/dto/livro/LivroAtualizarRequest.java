package br.edu.infnet.backend.application.dto.livro;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public class LivroAtualizarRequest {
  @NotNull
  private Long usuarioId;
  @Min(1)
  @NotNull
  private Long livroId;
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
