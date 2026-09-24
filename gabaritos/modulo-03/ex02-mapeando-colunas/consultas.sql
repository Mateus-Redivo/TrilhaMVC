-- Rode no console do H2: http://localhost:8080/h2-console
-- JDBC URL: jdbc:h2:mem:escola | usuário: sa | senha: em branco
-- Rode um comando de cada vez (selecione a linha e clique em Run Selected).
-- As mensagens podem aparecer em português, dependendo do idioma do seu sistema.

-- 1. Válido: funciona
INSERT INTO ALUNOS (NOME_COMPLETO, MATRICULA, EMAIL, ANO_INGRESSO) VALUES ('Ana Souza', '2025001', 'ana@escola.com', 2025);

-- 2. Matrícula repetida: Unique index or primary key violation (unique = true na matricula)
INSERT INTO ALUNOS (NOME_COMPLETO, MATRICULA, EMAIL, ANO_INGRESSO) VALUES ('Bruno Lima', '2025001', 'bruno@escola.com', 2025);

-- 3. Sem nome: NULL not allowed for column "NOME_COMPLETO" (nullable = false)
INSERT INTO ALUNOS (MATRICULA, ANO_INGRESSO) VALUES ('2025002', 2025);

-- 4. Matrícula com 11 caracteres: Value too long for column (length = 10)
INSERT INTO ALUNOS (NOME_COMPLETO, MATRICULA, ANO_INGRESSO) VALUES ('Carla Dias', '20250010001', 2025);

-- 5 e 6. Dois alunos sem e-mail: funcionam (NULL não conta como valor repetido)
INSERT INTO ALUNOS (NOME_COMPLETO, MATRICULA, ANO_INGRESSO) VALUES ('Davi Rocha', '2025003', 2024);
INSERT INTO ALUNOS (NOME_COMPLETO, MATRICULA, ANO_INGRESSO) VALUES ('Eva Nunes', '2025004', 2024);

-- 3 linhas: Ana, Davi e Eva. Os ids podem pular números: uma tentativa que falhou
-- pode ter "gastado" um número antes de ser recusada.
SELECT * FROM ALUNOS;

-- Extra: usar o nome do atributo Java em vez do nome da coluna dá Column "NOME" not found
-- INSERT INTO ALUNOS (NOME, MATRICULA, ANO_INGRESSO) VALUES ('Fabio', '2025005', 2025);
