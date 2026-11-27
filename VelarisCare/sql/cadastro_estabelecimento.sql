-- ==================================================
-- VELARISPETCARE
-- CADASTRO DE ESTABELECIMENTOS E FOTOGRAFIAS
-- Banco de dados: PostgreSQL (velariscare)
-- ==================================================

-- CREATE DATABASE velariscare;

-- Ordem de execução em um banco NOVO:
-- 1. cadastro_estabelecimento.sql
-- 2. cadastro_cliente.sql
-- 3. cadastro_agendamento.sql
-- 4. cadastro_avaliacao.sql
-- (ou rode só o velariscare.sql, que tem tudo junto)

-- ==================================================
-- TABELA ESTABELECIMENTO
-- ==================================================

CREATE TABLE estabelecimento (

    id_estabelecimento SERIAL,
    nome VARCHAR(100) NOT NULL,
    categoria VARCHAR(60) NOT NULL,
    bairro VARCHAR(80) NOT NULL,
    endereco VARCHAR(150) NOT NULL,
    telefone VARCHAR(20) NOT NULL,
    horario_funcionamento VARCHAR(100) NOT NULL,
    descricao TEXT NOT NULL,
    nome_solicitante VARCHAR(100),

    PRIMARY KEY (id_estabelecimento)

);

-- Só aceita as categorias que aparecem nas telas.
-- (Essa restrição já existe no banco de desenvolvimento.)

ALTER TABLE estabelecimento
ADD CONSTRAINT chk_categoria
CHECK (categoria IN (
    'Banho e Tosa',
    'Clínica Veterinária',
    'Hotel Pet',
    'Taxi Dog',
    'Vacinação',
    'Produtos Pet'
));

-- Impedir nomes de estabelecimentos duplicados
-- (ignora maiúsculas e espaços no começo e no fim)

CREATE UNIQUE INDEX uq_nome_estabelecimento
ON estabelecimento (LOWER(TRIM(nome)));


-- ==================================================
-- TABELA FOTOGRAFIA_ESTABELECIMENTO
-- Guarda as 4 fotos de cada estabelecimento em um array BYTEA[].
-- Posições sem foto ficam NULL.
-- ==================================================

CREATE TABLE fotografia_estabelecimento (

    id_fotografia SERIAL,
    id_estabelecimento INT NOT NULL UNIQUE,
    fotografias BYTEA[] NOT NULL,

    PRIMARY KEY (id_fotografia),

    FOREIGN KEY (id_estabelecimento)
        REFERENCES estabelecimento(id_estabelecimento)
        ON DELETE CASCADE,

    CHECK (cardinality(fotografias) = 4)

);
