-- Categorias primeiro: os produtos apontam para elas pela coluna categoria_id.
-- Na ordem inversa, o banco recusaria o produto: a categoria 1 ainda não existiria.
INSERT INTO categoria (nome) VALUES ('Teclados e mouses');
INSERT INTO categoria (nome) VALUES ('Imagem e som');
INSERT INTO categoria (nome) VALUES ('Cabos');
-- A categoria 4 fica sem produtos de propósito: é a que pode ser apagada.
INSERT INTO categoria (nome) VALUES ('Cadeiras');

INSERT INTO produto (nome, preco, custo, data_cadastro, categoria_id) VALUES ('Teclado', 150.0, 90.0, CURRENT_TIMESTAMP, 1);
INSERT INTO produto (nome, preco, custo, data_cadastro, categoria_id) VALUES ('Mouse', 80.0, 45.0, CURRENT_TIMESTAMP, 1);
INSERT INTO produto (nome, preco, custo, data_cadastro, categoria_id) VALUES ('Monitor', 900.0, 650.0, CURRENT_TIMESTAMP, 2);
INSERT INTO produto (nome, preco, custo, data_cadastro, categoria_id) VALUES ('Teclado Gamer', 350.0, 210.0, CURRENT_TIMESTAMP, 1);
INSERT INTO produto (nome, preco, custo, data_cadastro, categoria_id) VALUES ('Mousepad', 40.0, 15.0, CURRENT_TIMESTAMP, 1);
INSERT INTO produto (nome, preco, custo, data_cadastro, categoria_id) VALUES ('Headset', 220.0, 130.0, CURRENT_TIMESTAMP, 2);
INSERT INTO produto (nome, preco, custo, data_cadastro, categoria_id) VALUES ('Webcam', 190.0, 110.0, CURRENT_TIMESTAMP, 2);
INSERT INTO produto (nome, preco, custo, data_cadastro, categoria_id) VALUES ('Cabo HDMI', 30.0, 12.0, CURRENT_TIMESTAMP, 3);
