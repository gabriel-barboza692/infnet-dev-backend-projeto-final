ALTER TABLE exemplar ADD CONSTRAINT unique_exemplar_patrimonio UNIQUE (codigo_de_patrimonio);
ALTER TABLE usuario ADD CONSTRAINT unique_usuario_matricula UNIQUE (matricula);

UPDATE usuario u
   SET situacao = 'PENDENTE'
 WHERE situacao = 'ATIVO'
   AND EXISTS (
     SELECT 1 FROM usuario_grupo ug JOIN grupo g ON g.id = ug.grupo_id
      WHERE ug.usuario_id = u.id AND g.nome_grupo = 'LEITOR'
   )
   AND NOT EXISTS (
     SELECT 1 FROM usuario_grupo ug JOIN grupo g ON g.id = ug.grupo_id
      WHERE ug.usuario_id = u.id AND g.nome_grupo IN ('ADMINISTRADOR', 'BIBLIOTECARIO')
   );

ALTER TABLE reserva ADD COLUMN situacao varchar(10) NOT NULL DEFAULT 'ATIVA'
  CHECK (situacao IN ('ATIVA', 'ATENDIDA', 'CANCELADA'));

-- Preserva o histórico e mantém ativa a primeira reserva de cada membro por livro.
WITH reservas_ordenadas AS (
  SELECT id, row_number() OVER (PARTITION BY usuario_id, livro_id ORDER BY data_da_reserva, id) AS ordem
    FROM reserva
)
UPDATE reserva r
   SET situacao = 'CANCELADA'
  FROM reservas_ordenadas o
 WHERE r.id = o.id AND o.ordem > 1;

CREATE UNIQUE INDEX unique_reserva_ativa_membro_livro ON reserva(usuario_id, livro_id)
  WHERE situacao = 'ATIVA';

CREATE INDEX idx_exemplar_livro ON exemplar(livro_id);
