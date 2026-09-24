-- Todas as colunas informadas: o data.sql não passa pelos valores iniciais do Java
INSERT INTO usuario (nome, email, senha, data_criacao, ativo) VALUES ('Ana Souza', 'ana@escola.com', 'ana12345', CURRENT_TIMESTAMP, true);
INSERT INTO usuario (nome, email, senha, data_criacao, ativo) VALUES ('Bruno Lima', 'bruno@escola.com', 'bruno123', CURRENT_TIMESTAMP, false);
