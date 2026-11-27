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
