package br.edu.infnet.backend.application.dto.livro;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public class LivroAtualizarRequest {
  @Size(min = 5, max = 100)
  @NotBlank
  private String titulo;
  @Size(min = 5, max = 100)
  @NotBlank(message = "Autor não pode possuir nome nulo ou vazio")
  private String autor;
  @NotBlank(message = "ISBN não pode estar vazio")
  @Pattern(regexp = "[0-9]{13}", message = "ISBN deve conter exatamente 13 dígitos numéricos")
  private String isbn;
}
