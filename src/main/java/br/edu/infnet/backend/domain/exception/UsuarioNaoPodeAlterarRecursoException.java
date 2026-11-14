package br.edu.infnet.backend.domain.exception;

public class UsuarioNaoPodeAlterarRecursoException extends RuntimeException {
  public UsuarioNaoPodeAlterarRecursoException(String message) {
    super(message);
  }
}
