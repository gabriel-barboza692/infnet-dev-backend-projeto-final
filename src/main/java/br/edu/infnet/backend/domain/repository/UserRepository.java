package br.edu.infnet.backend.domain.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.security.core.userdetails.UserDetails;

import br.edu.infnet.backend.domain.entity.Usuario;
import br.edu.infnet.backend.domain.enums.NomeGrupo;
import br.edu.infnet.backend.domain.enums.SituacaoCadastro;
import jakarta.persistence.LockModeType;

public interface UserRepository extends JpaRepository<Usuario, Long> {

  Optional<UserDetails> findByEmail(String email);

  boolean existsByEmail(String email);

  boolean existsByMatricula(String matricula);

  @Query("SELECT u.situacao FROM Usuario u WHERE u.id = :id")
  Optional<SituacaoCadastro> buscarSituacao(@Param("id") Long id);

  @EntityGraph(attributePaths = "grupos")
  List<Usuario> findByGrupos_NomeGrupoOrderById(NomeGrupo grupo);

  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query("SELECT u FROM Usuario u WHERE u.id = :id")
  Optional<Usuario> buscarParaAtualizacao(@Param("id") Long id);
}
