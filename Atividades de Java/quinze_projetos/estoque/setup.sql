-- =========================================================
-- Gerenciador de Estoque - script de criação do banco
-- Rode UMA vez no MySQL Workbench (logado como root).
-- =========================================================

CREATE DATABASE IF NOT EXISTS estoque_db;
USE estoque_db;

CREATE TABLE IF NOT EXISTS categorias (
    id_categoria INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(60) NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS produtos (
    id_produto INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(120) NOT NULL,
    preco DECIMAL(10,2) NOT NULL CHECK (preco >= 0),
    quantidade INT NOT NULL DEFAULT 0 CHECK (quantidade >= 0),
    estoque_minimo INT NOT NULL DEFAULT 0,
    id_categoria INT,
    CONSTRAINT fk_produtos_categorias FOREIGN KEY (id_categoria)
        REFERENCES categorias(id_categoria) ON DELETE SET NULL
);

CREATE TABLE IF NOT EXISTS movimentacoes (
    id_movimentacao INT AUTO_INCREMENT PRIMARY KEY,
    id_produto INT NOT NULL,
    tipo ENUM('ENTRADA', 'SAIDA') NOT NULL,
    quantidade INT NOT NULL,
    data_hora DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_mov_produtos FOREIGN KEY (id_produto)
        REFERENCES produtos(id_produto) ON DELETE CASCADE
);

-- Usuário só para este programa (melhor que usar o root no código).
-- A senha precisa ser a mesma que está em db.properties.
CREATE USER IF NOT EXISTS 'estoque_app'@'localhost' IDENTIFIED BY 'JVwuAlGcWjCKJAmo';
GRANT SELECT, INSERT, UPDATE, DELETE ON estoque_db.* TO 'estoque_app'@'localhost';

-- Dados de exemplo (um mercadinho de bairro)
INSERT IGNORE INTO categorias (id_categoria, nome) VALUES
    (1, 'Bebidas'), (2, 'Mercearia'), (3, 'Limpeza');

INSERT IGNORE INTO produtos (id_produto, nome, preco, quantidade, estoque_minimo, id_categoria) VALUES
    (1, 'Refrigerante 2L', 9.99, 24, 10, 1),
    (2, 'Água mineral 500ml', 2.50, 5, 12, 1),
    (3, 'Arroz 5kg', 27.90, 15, 5, 2),
    (4, 'Feijão 1kg', 8.49, 3, 6, 2),
    (5, 'Detergente 500ml', 2.99, 30, 10, 3);

-- As tabelas de vendas (versão desktop) estão em vendas.sql.
