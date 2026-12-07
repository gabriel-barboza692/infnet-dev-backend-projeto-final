ALTER TABLE usuario ADD COLUMN situacao varchar(10) NOT NULL DEFAULT 'ATIVO'
  CHECK (situacao IN ('PENDENTE', 'ATIVO', 'INATIVO'));

ALTER TABLE exemplar ADD COLUMN bloqueado_para_uso boolean NOT NULL DEFAULT false;

CREATE UNIQUE INDEX unique_exemplar_emprestimo_ativo ON emprestimo(exemplar_id)
  WHERE data_efetiva_de_devolucao IS NULL;

CREATE INDEX idx_emprestimo_ativo_usuario ON emprestimo(usuario_id)
  WHERE data_efetiva_de_devolucao IS NULL;

ALTER TABLE multa ADD CONSTRAINT unique_multa_emprestimo UNIQUE (emprestimo_id);

CREATE TABLE solicitacao_circulacao (
  id bigserial PRIMARY KEY,
  tipo varchar(10) NOT NULL,
  situacao varchar(10) NOT NULL CHECK (situacao IN ('PENDENTE', 'APROVADA', 'RECUSADA')),
  membro_id integer NOT NULL REFERENCES usuario(id),
  exemplar_id integer REFERENCES exemplar(id),
  emprestimo_id integer REFERENCES emprestimo(id),
  CONSTRAINT check_solicitacao_circulacao_alvo CHECK (
    (tipo = 'EMPRESTIMO' AND exemplar_id IS NOT NULL AND ((situacao = 'APROVADA') = (emprestimo_id IS NOT NULL)))
    OR (tipo = 'DEVOLUCAO' AND exemplar_id IS NULL AND emprestimo_id IS NOT NULL)
  )
);

CREATE INDEX idx_solicitacao_circulacao_membro ON solicitacao_circulacao(membro_id, id);
