-- Console do H2: http://localhost:8080/h2-console
-- JDBC URL: jdbc:h2:mem:acervo | usuário: sa | senha: em branco
-- Rode um comando de cada vez. As mensagens podem aparecer em português.

-- ===== EDITORA =====
INSERT INTO EDITORA (NOME, CIDADE) VALUES ('Companhia das Letras', 'Sao Paulo');
-- funciona
INSERT INTO EDITORA (NOME, CIDADE) VALUES ('Rocco', 'Rio de Janeiro');
-- funciona
INSERT INTO EDITORA (NOME) VALUES ('Todavia');
-- funciona (cidade é opcional)
INSERT INTO EDITORA (NOME) VALUES ('Companhia das Letras');
-- erro: Unique index or primary key violation (nome é único)
INSERT INTO EDITORA (CIDADE) VALUES ('Curitiba');
-- erro: NULL not allowed for column "NOME"

-- ===== AUTOR =====
INSERT INTO AUTOR (NOME, NACIONALIDADE, ANO_NASCIMENTO) VALUES ('Machado de Assis', 'Brasileira', 1839);
-- funciona
INSERT INTO AUTOR (NOME, NACIONALIDADE, ANO_NASCIMENTO) VALUES ('Clarice Lispector', 'Brasileira', 1920);
-- funciona
INSERT INTO AUTOR (NOME) VALUES ('Autor Desconhecido da Doacao');
-- funciona (nacionalidade e ano são opcionais)
INSERT INTO AUTOR (NACIONALIDADE) VALUES ('Portuguesa');
-- erro: NULL not allowed for column "NOME"
INSERT INTO AUTOR (NOME, NACIONALIDADE) VALUES ('Fulano', 'Uma nacionalidade com mais de cinquenta caracteres, com certeza');
-- erro: Value too long for column "NACIONALIDADE ..."

-- ===== LIVRO =====
INSERT INTO LIVRO (TITULO, ISBN, ANO_PUBLICACAO, NUMERO_PAGINAS) VALUES ('Dom Casmurro', '9788535910667', 1899, 256);
-- funciona
INSERT INTO LIVRO (TITULO, ISBN, ANO_PUBLICACAO, NUMERO_PAGINAS) VALUES ('A Hora da Estrela', '9788532508120', 1977, 88);
-- funciona
INSERT INTO LIVRO (TITULO, ISBN) VALUES ('Livro de Doacao Antiga', '0000000000001');
-- funciona (ano e páginas opcionais; o zero da frente do ISBN foi preservado)
INSERT INTO LIVRO (TITULO, ISBN) VALUES ('Outro Titulo', '9788535910667');
-- erro: Unique index or primary key violation (isbn é único)
INSERT INTO LIVRO (ISBN) VALUES ('9780000000002');
-- erro: NULL not allowed for column "TITULO"
INSERT INTO LIVRO (TITULO) VALUES ('Sem ISBN');
-- erro: NULL not allowed for column "ISBN"
INSERT INTO LIVRO (TITULO, ISBN) VALUES ('ISBN Comprido', '97885359106670');
-- erro: Value too long for column "ISBN ..." (14 caracteres)

-- ===== CONFERÊNCIA =====
SELECT * FROM EDITORA;
-- 3 linhas
SELECT * FROM AUTOR;
-- 3 linhas
SELECT * FROM LIVRO;
-- 3 linhas
