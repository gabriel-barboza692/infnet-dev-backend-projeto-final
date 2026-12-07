package br.edu.infnet.backend.domain.entity;

import java.util.Collection;
import java.util.List;
import java.util.Set;

import org.jspecify.annotations.Nullable;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import br.edu.infnet.backend.domain.enums.NomeGrupo;
import br.edu.infnet.backend.domain.enums.SituacaoCadastro;
import br.edu.infnet.backend.domain.enums.TipoUsuario;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "usuario")
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Usuario implements UserDetails {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @EqualsAndHashCode.Include
  private Long id;

  @Column(name = "nome", nullable = false)
  private String nome;

  @Enumerated(EnumType.STRING)
  @Column(name = "tipo_usuario", nullable = false)
  private TipoUsuario tipoUsuario;

  @Column(name = "matricula", nullable = false)
  private String matricula;

  @Column(name = "email", unique = true, nullable = false)
  private String email;

  @Column(name = "password", nullable = false)
  private String password;

  @Builder.Default
  @Enumerated(EnumType.STRING)
  @Column(name = "situacao", nullable = false)
  private SituacaoCadastro situacao = SituacaoCadastro.ATIVO;

  public boolean cadastroValido() {
    return situacao == SituacaoCadastro.ATIVO;
  }

  public boolean podeAdministrarBiblioteca() {
    return grupos != null && grupos.stream()
        .map(Grupo::getNomeGrupo)
        .anyMatch(grupo -> grupo == NomeGrupo.ADMINISTRADOR || grupo == NomeGrupo.BIBLIOTECARIO);
  }

  @Override
  public Collection<? extends GrantedAuthority> getAuthorities() {
    return List.of();
  }

  @Override
  public @Nullable String getPassword() {
    return password;
  }

  @Override
  public String getUsername() {
    return email;
  }

  @Override
  public boolean isAccountNonExpired() {
    return true;
  }

  @Override
  public boolean isAccountNonLocked() {
    return true;
  }

  @Override
  public boolean isCredentialsNonExpired() {
    return true;
  }

  @Override
  public boolean isEnabled() {
    return situacao != SituacaoCadastro.INATIVO;
  }

  @ManyToMany
  @JoinTable(joinColumns = @JoinColumn(name = "usuario_id"), inverseJoinColumns = @JoinColumn(name = "grupo_id"), name = "usuario_grupo")
  private Set<Grupo> grupos;

}
