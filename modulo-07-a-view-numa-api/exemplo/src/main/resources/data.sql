-- O data.sql não passa pelo construtor nem pelos valores iniciais dos atributos do Java:
-- se data_cadastro não for informada aqui, a coluna fica vazia (null).
INSERT INTO produto (nome, preco, custo, data_cadastro) VALUES ('Teclado', 150.0, 90.0, CURRENT_TIMESTAMP);
INSERT INTO produto (nome, preco, custo, data_cadastro) VALUES ('Mouse', 80.0, 45.0, CURRENT_TIMESTAMP);
INSERT INTO produto (nome, preco, custo, data_cadastro) VALUES ('Monitor', 900.0, 700.0, CURRENT_TIMESTAMP);
