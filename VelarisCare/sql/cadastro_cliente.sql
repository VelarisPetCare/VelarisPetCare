-- ==================================================
-- VELARISPETCARE
-- CADASTRO DE CLIENTES
-- Executar depois de cadastro_estabelecimento.sql
-- ==================================================

CREATE TABLE cliente (

    id_cliente SERIAL,
    nome VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL,
    telefone VARCHAR(20) NOT NULL,

    -- Guarda "salt:hash" em Base64. A senha em si nunca é salva.
    senha_hash VARCHAR(255) NOT NULL,

    PRIMARY KEY (id_cliente)

);

-- Impedir e-mails duplicados
-- (ignora maiúsculas e espaços no começo e no fim)

CREATE UNIQUE INDEX uq_email_cliente
ON cliente (LOWER(TRIM(email)));
