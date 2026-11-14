CREATE TABLE usuario_grupo(
  id serial primary key,
  usuario_id integer not null references usuario(id),
  grupo_id integer not null references grupo(id),
  unique(usuario_id, grupo_id)
);