-- ==================================================
-- VELARISPETCARE - ESTRUTURA COMPLETA DO BANCO
-- Use este arquivo somente em um banco NOVO e vazio.
-- Em um banco que já tem as tabelas ele vai dar erro
-- ("relation already exists"), e isso é esperado.
--
-- Ele junta, nesta ordem:
-- 1. cadastro_estabelecimento.sql
-- 2. cadastro_cliente.sql
-- 3. cadastro_agendamento.sql
-- 4. cadastro_avaliacao.sql
-- ==================================================


-- >>>>> cadastro_estabelecimento.sql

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

-- >>>>> cadastro_cliente.sql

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

-- >>>>> cadastro_agendamento.sql

-- ==================================================
-- VELARISPETCARE
-- CADASTRO DE AGENDAMENTOS
-- Executar depois de cadastro_cliente.sql
-- ==================================================

CREATE TABLE agendamento (

    id_agendamento SERIAL,
    id_cliente INT NOT NULL,
    id_estabelecimento INT NOT NULL,
    data DATE NOT NULL,
    horario TIME NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDENTE',

    PRIMARY KEY (id_agendamento),

    FOREIGN KEY (id_cliente)
        REFERENCES cliente(id_cliente),

    FOREIGN KEY (id_estabelecimento)
        REFERENCES estabelecimento(id_estabelecimento),

    CHECK (status IN (
        'PENDENTE',
        'CONFIRMADO',
        'CONCLUIDO',
        'CANCELADO'
    ))

);

-- Impedir agendamentos ativos duplicados.
-- O cliente só pode ter UM agendamento PENDENTE ou CONFIRMADO
-- por estabelecimento. CONCLUIDO e CANCELADO não entram na regra.

CREATE UNIQUE INDEX uq_agendamento_ativo
ON agendamento (id_cliente, id_estabelecimento)
WHERE status IN ('PENDENTE', 'CONFIRMADO');


-- ==================================================
-- SOMENTE PARA TESTES NO BANCO DE DESENVOLVIMENTO
-- Ainda não existe login para o responsável do estabelecimento,
-- então o sistema não deixa o cliente confirmar ou concluir.
-- Para testar esses status, troque o 1 pelo ID do agendamento:
-- ==================================================

-- UPDATE agendamento SET status = 'CONFIRMADO' WHERE id_agendamento = 1;
-- UPDATE agendamento SET status = 'CONCLUIDO'  WHERE id_agendamento = 1;

-- >>>>> cadastro_avaliacao.sql

-- ==================================================
-- VELARISPETCARE
-- CADASTRO DE AVALIAÇÕES
-- Executar depois de cadastro_agendamento.sql
-- ==================================================

-- Cada avaliação pertence a UM agendamento.
-- O cliente e o estabelecimento são descobertos pelo agendamento,
-- por isso não repetimos id_cliente e id_estabelecimento aqui.

CREATE TABLE avaliacao (

    id_avaliacao SERIAL,

    -- UNIQUE: cada agendamento só pode ser avaliado uma vez
    id_agendamento INT NOT NULL UNIQUE,

    nota INT NOT NULL,
    comentario TEXT,
    data_avaliacao DATE NOT NULL DEFAULT CURRENT_DATE,

    PRIMARY KEY (id_avaliacao),

    FOREIGN KEY (id_agendamento)
        REFERENCES agendamento(id_agendamento),

    CHECK (nota BETWEEN 1 AND 5)

);

-- Consulta da média e da quantidade de avaliações por estabelecimento
-- (é a mesma ideia usada no AvaliacaoRepository):

-- SELECT a.id_estabelecimento, AVG(av.nota) AS media, COUNT(*) AS quantidade
-- FROM avaliacao av
-- INNER JOIN agendamento a ON av.id_agendamento = a.id_agendamento
-- GROUP BY a.id_estabelecimento;
