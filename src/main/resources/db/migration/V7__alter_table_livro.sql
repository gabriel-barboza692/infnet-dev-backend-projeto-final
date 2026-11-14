ALTER TABLE livro
  ADD CONSTRAINT unique_livro_isbn UNIQUE(isbn);