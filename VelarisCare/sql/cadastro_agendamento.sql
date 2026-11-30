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
