package br.edu.infnet.backend.domain.exception;

public class ValorDuplicadoException extends RuntimeException {
  public ValorDuplicadoException(Throwable cause) {
    super("Já existe um registro com um dos valores únicos informados.", cause);
  }
}
