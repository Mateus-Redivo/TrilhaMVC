-- Carga inicial: roda toda vez que a API sobe, depois que o Hibernate cria as tabelas
-- (por causa do spring.jpa.defer-datasource-initialization=true).
-- O id não é informado: o banco numera 1, 2, 3, e o próximo POST recebe o 4.
INSERT INTO produto (nome, preco) VALUES ('Teclado', 150.0);
INSERT INTO produto (nome, preco) VALUES ('Mouse', 80.0);
INSERT INTO produto (nome, preco) VALUES ('Monitor', 900.0);
