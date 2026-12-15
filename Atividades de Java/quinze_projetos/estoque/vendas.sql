-- =========================================================
-- Tabelas de VENDAS (usadas pela versão desktop)
-- Rode UMA vez no MySQL Workbench (logado como root),
-- depois do setup.sql.
-- =========================================================

USE estoque_db;

-- Uma venda = um cupom
CREATE TABLE IF NOT EXISTS vendas (
    id_venda INT AUTO_INCREMENT PRIMARY KEY,
    data_hora DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    forma_pagamento VARCHAR(20) NOT NULL,
    total DECIMAL(10,2) NOT NULL
);

-- Cada produto dentro da venda.
-- Guardamos o nome e o preço DO MOMENTO da venda: se o preço do produto
-- mudar amanhã (ou o produto for excluído), a venda antiga continua certa.
CREATE TABLE IF NOT EXISTS itens_venda (
    id_item INT AUTO_INCREMENT PRIMARY KEY,
    id_venda INT NOT NULL,
    id_produto INT NULL,
    nome_produto VARCHAR(120) NOT NULL,
    quantidade INT NOT NULL CHECK (quantidade > 0),
    preco_unitario DECIMAL(10,2) NOT NULL,
    CONSTRAINT fk_itens_vendas FOREIGN KEY (id_venda)
        REFERENCES vendas(id_venda) ON DELETE CASCADE,
    CONSTRAINT fk_itens_produtos FOREIGN KEY (id_produto)
        REFERENCES produtos(id_produto) ON DELETE SET NULL
);
