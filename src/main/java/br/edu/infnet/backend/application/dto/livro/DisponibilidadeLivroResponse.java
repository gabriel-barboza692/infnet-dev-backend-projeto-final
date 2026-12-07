package br.edu.infnet.backend.application.dto.livro;

public record DisponibilidadeLivroResponse(Long livroId, long total, long disponiveis, long emprestados, long inaptos) {
}
