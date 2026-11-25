-- =============================================
-- PROJETO INTEGRADOR - VELARIS PET CARE
-- Cadastro de estabelecimentos
-- Banco de dados: PostgreSQL
-- =============================================

-- Criar o banco separadamente, caso ainda nao exista:
-- CREATE DATABASE velariscare;

-- Executar os comandos abaixo no banco velariscare.

-- =============================================
-- TABELA ESTABELECIMENTO
-- =============================================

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

-- =============================================
-- VALIDACAO DAS CATEGORIAS
-- =============================================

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

-- =============================================
-- IMPEDIR NOMES DUPLICADOS
-- Ignora maiusculas, minusculas e espacos
-- no inicio e no final do nome.
-- =============================================

CREATE UNIQUE INDEX uq_nome_estabelecimento
ON estabelecimento (LOWER(TRIM(nome)));

-- =============================================
-- TABELA DE FOTOGRAFIAS
-- =============================================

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

-- =============================================
-- CONSULTA DE ESTABELECIMENTOS
-- =============================================

SELECT * FROM estabelecimento;

-- =============================================
-- CONSULTA DAS FOTOGRAFIAS ARMAZENADAS
-- Exibe o tamanho de cada fotografia em bytes.
-- =============================================

SELECT
    id_fotografia,
    id_estabelecimento,
    cardinality(fotografias) AS quantidade_posicoes,
    octet_length(fotografias[1]) AS foto_principal,
    octet_length(fotografias[2]) AS foto_2,
    octet_length(fotografias[3]) AS foto_3,
    octet_length(fotografias[4]) AS foto_4
FROM fotografia_estabelecimento;

-- =============================================
-- CONSULTA DAS DUAS TABELAS
-- =============================================

SELECT
    e.id_estabelecimento,
    e.nome,
    e.categoria,
    octet_length(f.fotografias[1]) AS foto_principal,
    octet_length(f.fotografias[2]) AS foto_2,
    octet_length(f.fotografias[3]) AS foto_3,
    octet_length(f.fotografias[4]) AS foto_4
FROM estabelecimento e
LEFT JOIN fotografia_estabelecimento f
    ON e.id_estabelecimento = f.id_estabelecimento;
