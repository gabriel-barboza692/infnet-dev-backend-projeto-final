package br.edu.infnet.backend.domain.exception;

public class ConflitoDeRecursoException extends DomainException {
  public ConflitoDeRecursoException(String mensagem) {
    super(mensagem);
  }
}
