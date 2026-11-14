package br.edu.infnet.backend.application.dto.livro;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public class LivroDeleteRequest {
  @NotNull
  @Min(value = 0)
  private Long usuarioId;
  @NotNull
  @Min(value = 0)
  private Long livroId;
}
