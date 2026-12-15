-- Só para rodar a API SEM Docker, usando o MySQL instalado no seu PC.
-- (Com Docker isso não é necessário: o docker-compose cria tudo.)
-- Rode no MySQL Workbench logado como root.
-- A senha precisa ser a mesma do DB_SENHA no arquivo .env.

CREATE DATABASE IF NOT EXISTS mercadinho_api;
CREATE USER IF NOT EXISTS 'mercadinho'@'localhost' IDENTIFIED BY 'GmRYmmG5AcqNHbmwxsFt';
-- ALL: a API cria e ajusta as próprias tabelas (ddl-auto=update)
GRANT ALL PRIVILEGES ON mercadinho_api.* TO 'mercadinho'@'localhost';
