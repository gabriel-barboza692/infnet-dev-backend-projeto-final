CREATE TABLE grupo(
  id serial primary key,
  nome_grupo varchar(100) not null unique,

  check (
    nome_grupo in (
      'ADMINISTRADOR','BIBLIOTECARIO','LEITOR'
    )
  )
);

INSERT INTO grupo (nome_grupo) values
  ('ADMINISTRADOR'),
  ('BIBLIOTECARIO'),
  ('LEITOR');