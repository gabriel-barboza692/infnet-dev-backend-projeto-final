package br.edu.infnet.backend.domain.entity;

import br.edu.infnet.backend.domain.enums.NomeGrupo;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Entity(name = "livro")
@Table(name = "livro")
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Livro {
  @EqualsAndHashCode.Include
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false, length = 100)
  private String titulo;

  @Column(name = "autor", nullable = false, length = 100)
  private String autor;

  @Column(name = "isbn", nullable = false, length = 13, unique = true)
  private String isbn;

  public Livro(String titulo, String isbn, String autor) {
    this.titulo = titulo;
    this.isbn = isbn;
    this.autor = autor;
  }

  public static boolean podeAlterarLivro(Usuario usuario) {
    if (usuario.getGrupos().stream()
        .filter((u) -> u.getNomeGrupo() == NomeGrupo.ADMINISTRADOR || u.getNomeGrupo() == NomeGrupo.BIBLIOTECARIO)
        .toArray().length == 0) {
      return false;
    }
    return true;
  }

}
