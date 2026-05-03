-- ============================================================
-- Oaxis Frete - Script de criacao do banco de dados
-- PostgreSQL 14+
--
-- AUTENTICACAO
--   Transportadoras : email + senha  (tabela transportadora)
--   Motoristas      : CPF   + senha  (tabela motorista)
--
-- Usuario administrador:
--   Email : administrador@oaxis
--   Senha : 1234  (BCrypt cost 10)
-- ============================================================

CREATE EXTENSION IF NOT EXISTS "uuid-ossp";
CREATE EXTENSION IF NOT EXISTS "pgcrypto";

-- ============================================================
-- TIPOS ENUMERADOS
-- ============================================================

CREATE TYPE status_transportadora AS ENUM (
    'ATIVO', 'INATIVO', 'SUSPENSO', 'AGUARDANDO_CONFIRMACAO'
);

CREATE TYPE status_motorista AS ENUM (
    'AGUARDANDO', 'APROVADO', 'VERIFICADO', 'BLOQUEADO',
    'REJEITADO', 'SUSPENSO', 'CANCELADO'
);

CREATE TYPE tipo_veiculo AS ENUM (
    'CAVALO_MECANICO', 'TRUCK', 'TOCO', 'VUC',
    'CARRETA', 'BITREM', 'RODOTREM', 'FIORINO', 'VAN'
);

CREATE TYPE tipo_carroceria AS ENUM (
    'BAU', 'SIDER', 'GRADE_BAIXA', 'GRANELEIRO', 'PRANCHA',
    'TANQUE', 'REFRIGERADO', 'CARGA_SECA', 'PORTA_CONTAINER'
);

CREATE TYPE status_frete AS ENUM (
    'RASCUNHO', 'PUBLICADO', 'ACEITO', 'CANCELADO', 'FINALIZADO'
);

CREATE TYPE status_assinatura AS ENUM (
    'ATIVA', 'INATIVA', 'CANCELADA', 'INADIMPLENTE'
);

CREATE TYPE status_fatura AS ENUM (
    'PENDENTE', 'PAGO', 'VENCIDO', 'CANCELADO'
);

CREATE TYPE finalidade_codigo AS ENUM (
    'CONFIRMACAO_EMAIL', 'RECUPERACAO_SENHA'
);

-- ============================================================
-- TABELAS
-- ============================================================

-- 1. PLANO
CREATE TABLE plano (
    ID_CODIGO UUID            PRIMARY KEY DEFAULT uuid_generate_v4(),
    NOME            VARCHAR(100)    NOT NULL,
    DESCRICAO       TEXT,
    PRECO_MENSAL    NUMERIC(10,2)   NOT NULL DEFAULT 0,
    ATIVO           BOOLEAN         NOT NULL DEFAULT TRUE,
    CRIADO_EM       TIMESTAMP       NOT NULL DEFAULT NOW(),
    ATUALIZADO_EM   TIMESTAMP       NOT NULL DEFAULT NOW()
);

-- 2. TRANSPORTADORA (autenticacao por email + senha)
--    IS_ADMIN = TRUE identifica o usuario administrador da plataforma
CREATE TABLE transportadora (
    ID_CODIGO UUID            PRIMARY KEY DEFAULT uuid_generate_v4(),
    CNPJ            VARCHAR(18)             UNIQUE NOT NULL,
    RAZAO_SOCIAL    VARCHAR(255)            NOT NULL,
    NOME_FANTASIA   VARCHAR(255),
    EMAIL           VARCHAR(255)            UNIQUE NOT NULL,
    WHATSAPP        VARCHAR(20),
    SENHA_HASH      VARCHAR(255)            NOT NULL,
    IS_ADMIN        BOOLEAN                 NOT NULL DEFAULT FALSE,
    PLANO_ID        UUID                    REFERENCES plano(ID_CODIGO),
    STATUS          VARCHAR(40)             NOT NULL DEFAULT 'AGUARDANDO_CONFIRMACAO',
    CRIADO_EM       TIMESTAMP               NOT NULL DEFAULT NOW(),
    ATUALIZADO_EM   TIMESTAMP               NOT NULL DEFAULT NOW(),
    EXCLUIDO_EM     TIMESTAMP
);

-- 3. MOTORISTA (autenticacao por CPF + senha)
CREATE TABLE motorista (
    ID_CODIGO UUID            PRIMARY KEY DEFAULT uuid_generate_v4(),
    CPF             VARCHAR(14)         UNIQUE NOT NULL,
    NOME_COMPLETO   VARCHAR(255)        NOT NULL,
    EMAIL           VARCHAR(255)        UNIQUE NOT NULL,
    WHATSAPP        VARCHAR(20),
    SENHA_HASH      VARCHAR(255)        NOT NULL,
    STATUS          VARCHAR(40)         NOT NULL DEFAULT 'AGUARDANDO',
    CRIADO_EM       TIMESTAMP           NOT NULL DEFAULT NOW(),
    ATUALIZADO_EM   TIMESTAMP           NOT NULL DEFAULT NOW(),
    EXCLUIDO_EM     TIMESTAMP
);

-- 4. VEICULO (dados do veiculo do motorista)
CREATE TABLE veiculo (
    ID_CODIGO UUID            PRIMARY KEY DEFAULT uuid_generate_v4(),
    MOTORISTA_ID    UUID            NOT NULL REFERENCES motorista(ID_CODIGO),
    TIPO_VEICULO    VARCHAR(40)     NOT NULL,
    TIPO_CARROCERIA VARCHAR(40),
    PLACA           VARCHAR(10)     UNIQUE NOT NULL,
    TEM_RASTREADOR  BOOLEAN         NOT NULL DEFAULT FALSE,
    CRIADO_EM       TIMESTAMP       NOT NULL DEFAULT NOW(),
    ATUALIZADO_EM   TIMESTAMP       NOT NULL DEFAULT NOW()
);

-- 5. CONTATO (contatos da transportadora)
CREATE TABLE contato (
    ID_CODIGO UUID            PRIMARY KEY DEFAULT uuid_generate_v4(),
    TRANSPORTADORA_ID   UUID            NOT NULL REFERENCES transportadora(ID_CODIGO),
    NOME                VARCHAR(255)    NOT NULL,
    WHATSAPP            VARCHAR(20)     NOT NULL,
    EMAIL               VARCHAR(255),
    CARGO               VARCHAR(100),
    CONTATO_PRINCIPAL   BOOLEAN         NOT NULL DEFAULT FALSE,
    CRIADO_EM           TIMESTAMP       NOT NULL DEFAULT NOW(),
    ATUALIZADO_EM       TIMESTAMP       NOT NULL DEFAULT NOW()
);

-- 6. FRETE
CREATE TABLE frete (
    ID_CODIGO UUID            PRIMARY KEY DEFAULT uuid_generate_v4(),
    CODIGO                          VARCHAR(50)     UNIQUE NOT NULL,
    TRANSPORTADORA_ID               UUID            NOT NULL REFERENCES transportadora(ID_CODIGO),

    -- Origem
    LOCALIZACAO_ORIGEM              VARCHAR(150)    NOT NULL,
    ENDERECO_COLETA                 VARCHAR(255),

    -- Destino
    LOCALIZACAO_DESTINO             VARCHAR(150)    NOT NULL,
    ENDERECO_ENTREGA                VARCHAR(255),

    -- Datas
    DATA_COLETA                     DATE,
    HORA_COLETA                     TIME,
    DATA_ENTREGA                    DATE,
    HORA_ENTREGA                    TIME,

    -- Carga
    TIPO_CARGA                      VARCHAR(100),
    DESCRICAO_CARGA                 TEXT,
    PESO_KG                         NUMERIC(10,2),
    VOLUME_M3                       NUMERIC(10,2),
    VALOR_MERCADORIA                NUMERIC(12,2),
    OBSERVACOES_CARGA               TEXT,

    -- Requisitos do motorista
    TIPO_VEICULO_NECESSARIO         VARCHAR(40),
    TIPO_CARROCERIA_NECESSARIA      VARCHAR(40),
    EXIGE_RASTREADOR                BOOLEAN         NOT NULL DEFAULT FALSE,
    EXIGE_MOTORISTA_VERIFICADO      BOOLEAN         NOT NULL DEFAULT FALSE,
    OBSERVACOES_MOTORISTA           TEXT,

    -- Valores
    VALOR_FRETE                     NUMERIC(12,2),
    NEGOCIAVEL                      BOOLEAN         NOT NULL DEFAULT FALSE,
    ADIANTAMENTO                    NUMERIC(12,2),
    SALDO                           NUMERIC(12,2),
    PEDAGIO_INCLUSO                 BOOLEAN         NOT NULL DEFAULT FALSE,
    FORMA_PAGAMENTO                 VARCHAR(50),

    -- Responsavel pelo frete
    NOME_RESPONSAVEL                VARCHAR(255),
    WHATSAPP_RESPONSAVEL            VARCHAR(20),
    EMAIL_RESPONSAVEL               VARCHAR(255),
    CARGO_RESPONSAVEL               VARCHAR(100),

    -- Status
    STATUS                          VARCHAR(40)     NOT NULL DEFAULT 'RASCUNHO',
    PUBLICADO_EM                    TIMESTAMP,
    FINALIZADO_EM                   TIMESTAMP,
    CRIADO_EM                       TIMESTAMP       NOT NULL DEFAULT NOW(),
    ATUALIZADO_EM                   TIMESTAMP       NOT NULL DEFAULT NOW(),
    EXCLUIDO_EM                     TIMESTAMP
);

-- 7. FRETE_CONTATO_ADICIONAL (contatos adicionais do frete)
CREATE TABLE frete_contato_adicional (
    ID_CODIGO UUID            PRIMARY KEY DEFAULT uuid_generate_v4(),
    FRETE_ID    UUID            NOT NULL REFERENCES frete(ID_CODIGO) ON DELETE CASCADE,
    NOME        VARCHAR(255)    NOT NULL,
    WHATSAPP    VARCHAR(20)     NOT NULL,
    EMAIL       VARCHAR(255),
    CARGO       VARCHAR(100),
    CRIADO_EM   TIMESTAMP       NOT NULL DEFAULT NOW()
);

-- 8. FRETE_MOTORISTA (vinculo motorista-frete criado manualmente pela transportadora)
CREATE TABLE frete_motorista (
    ID_CODIGO UUID            PRIMARY KEY DEFAULT uuid_generate_v4(),
    FRETE_ID        UUID        NOT NULL REFERENCES frete(ID_CODIGO) ON DELETE CASCADE,
    MOTORISTA_ID    UUID        NOT NULL REFERENCES motorista(ID_CODIGO),
    CRIADO_EM       TIMESTAMP   NOT NULL DEFAULT NOW(),
    UNIQUE (FRETE_ID, MOTORISTA_ID)
);

-- 9. CODIGO_VERIFICACAO (confirmacao de email e recuperacao de senha)
CREATE TABLE codigo_verificacao (
    ID_CODIGO UUID            PRIMARY KEY DEFAULT uuid_generate_v4(),
    TIPO_ENTIDADE   VARCHAR(20)         NOT NULL,   -- 'TRANSPORTADORA' ou 'MOTORISTA'
    ENTIDADE_ID     UUID                NOT NULL,
    CODIGO          VARCHAR(10)         NOT NULL,
    FINALIDADE      VARCHAR(40)         NOT NULL,
    UTILIZADO       BOOLEAN             NOT NULL DEFAULT FALSE,
    EXPIRA_EM       TIMESTAMP           NOT NULL,
    CRIADO_EM       TIMESTAMP           NOT NULL DEFAULT NOW()
);

-- 10. ASSINATURA (plano contratado pela transportadora)
CREATE TABLE assinatura (
    ID_CODIGO UUID            PRIMARY KEY DEFAULT uuid_generate_v4(),
    TRANSPORTADORA_ID   UUID                NOT NULL REFERENCES transportadora(ID_CODIGO),
    PLANO_ID            UUID                NOT NULL REFERENCES plano(ID_CODIGO),
    STATUS              VARCHAR(40)         NOT NULL DEFAULT 'ATIVA',
    INICIADO_EM         TIMESTAMP           NOT NULL DEFAULT NOW(),
    EXPIRA_EM           TIMESTAMP,
    CRIADO_EM           TIMESTAMP           NOT NULL DEFAULT NOW(),
    ATUALIZADO_EM       TIMESTAMP           NOT NULL DEFAULT NOW()
);

-- 11. FATURA (historico de faturas da assinatura)
CREATE TABLE fatura (
    ID_CODIGO UUID            PRIMARY KEY DEFAULT uuid_generate_v4(),
    ASSINATURA_ID       UUID            NOT NULL REFERENCES assinatura(ID_CODIGO),
    VALOR               NUMERIC(10,2)   NOT NULL,
    PERIODO_REFERENCIA  VARCHAR(20),    -- ex: '2026-05'
    DATA_VENCIMENTO     DATE,
    PAGO_EM             TIMESTAMP,
    URL_FATURA          VARCHAR(500),
    STATUS              VARCHAR(40)     NOT NULL DEFAULT 'PENDENTE',
    CRIADO_EM           TIMESTAMP       NOT NULL DEFAULT NOW()
);

-- 12. SOLICITACAO_CANCELAMENTO (cancelamento de conta por transportadora ou motorista)
CREATE TABLE solicitacao_cancelamento (
    ID_CODIGO UUID            PRIMARY KEY DEFAULT uuid_generate_v4(),
    TIPO_ENTIDADE   VARCHAR(20) NOT NULL,   -- 'TRANSPORTADORA' ou 'MOTORISTA'
    ENTIDADE_ID     UUID        NOT NULL,
    MOTIVO          TEXT,
    CRIADO_EM       TIMESTAMP   NOT NULL DEFAULT NOW()
);

-- 13. RECLAMACAO (reclamacoes abertas por transportadora ou motorista)
CREATE TABLE reclamacao (
    ID_CODIGO UUID            PRIMARY KEY DEFAULT uuid_generate_v4(),
    TIPO_RECLAMANTE   VARCHAR(20)  NOT NULL, -- 'TRANSPORTADORA' ou 'MOTORISTA'
    RECLAMANTE_ID     UUID         NOT NULL,
    ASSUNTO           VARCHAR(140) NOT NULL,
    MENSAGEM          TEXT         NOT NULL,
    STATUS            VARCHAR(20)  NOT NULL DEFAULT 'ABERTA',
    RESPOSTA_ADMIN    TEXT,
    RESPONDIDA_EM     TIMESTAMP,
    RESPONDIDA_POR_ID UUID         REFERENCES transportadora(ID_CODIGO),
    CRIADO_EM         TIMESTAMP    NOT NULL DEFAULT NOW(),
    ATUALIZADO_EM     TIMESTAMP    NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_reclamacao_tipo_reclamante CHECK (TIPO_RECLAMANTE IN ('TRANSPORTADORA', 'MOTORISTA')),
    CONSTRAINT chk_reclamacao_status CHECK (STATUS IN ('ABERTA', 'RESPONDIDA'))
);

-- ============================================================
-- INDICES
-- ============================================================

CREATE INDEX idx_transportadora_email       ON transportadora(EMAIL);
CREATE INDEX idx_transportadora_cnpj        ON transportadora(CNPJ);
CREATE INDEX idx_transportadora_status      ON transportadora(STATUS);

CREATE INDEX idx_motorista_cpf              ON motorista(CPF);
CREATE INDEX idx_motorista_status           ON motorista(STATUS);

CREATE INDEX idx_veiculo_placa              ON veiculo(PLACA);
CREATE INDEX idx_veiculo_motorista          ON veiculo(MOTORISTA_ID);

CREATE INDEX idx_contato_transportadora     ON contato(TRANSPORTADORA_ID);

CREATE INDEX idx_frete_codigo               ON frete(CODIGO);
CREATE INDEX idx_frete_status               ON frete(STATUS);
CREATE INDEX idx_frete_transportadora       ON frete(TRANSPORTADORA_ID);
CREATE INDEX idx_frete_localizacao_origem   ON frete(LOCALIZACAO_ORIGEM);
CREATE INDEX idx_frete_localizacao_destino  ON frete(LOCALIZACAO_DESTINO);
CREATE INDEX idx_frete_data_coleta          ON frete(DATA_COLETA);

CREATE INDEX idx_frete_motorista_frete      ON frete_motorista(FRETE_ID);
CREATE INDEX idx_frete_motorista_motorista  ON frete_motorista(MOTORISTA_ID);

CREATE INDEX idx_codigo_verificacao_entidade ON codigo_verificacao(TIPO_ENTIDADE, ENTIDADE_ID);

CREATE INDEX idx_assinatura_transportadora  ON assinatura(TRANSPORTADORA_ID);
CREATE INDEX idx_fatura_assinatura          ON fatura(ASSINATURA_ID);

CREATE INDEX idx_reclamacao_reclamante      ON reclamacao(TIPO_RECLAMANTE, RECLAMANTE_ID);
CREATE INDEX idx_reclamacao_status          ON reclamacao(STATUS);
CREATE INDEX idx_reclamacao_criado_em       ON reclamacao(CRIADO_EM DESC);

-- ============================================================
-- DADOS INICIAIS
-- ============================================================

INSERT INTO plano (ID_CODIGO, NOME, DESCRICAO, PRECO_MENSAL, ATIVO)
VALUES
    (
        'a0000000-0000-0000-0000-000000000001',
        'Enterprise',
        'Plano interno para administracao Oaxis - sem limites.',
        0.00,
        TRUE
    ),
    (
        'a0000000-0000-0000-0000-000000000002',
        'Transportadora',
        'Plano padrao para transportadoras.',
        99.90,
        TRUE
    ),
    (
        'a0000000-0000-0000-0000-000000000003',
        'Motorista',
        'Plano padrao para motoristas.',
        0.00,
        TRUE
    );

-- Administrador Oaxis (IS_ADMIN = TRUE)
-- Email : administrador@oaxis
-- Senha : 1234  (BCrypt cost 10)
INSERT INTO transportadora (
    ID_CODIGO, CNPJ, RAZAO_SOCIAL, NOME_FANTASIA,
    EMAIL, WHATSAPP, SENHA_HASH,
    IS_ADMIN, PLANO_ID, STATUS
) VALUES (
    'b0000000-0000-0000-0000-000000000001',
    '00.000.000/0001-00',
    'Oaxis Tecnologia Ltda',
    'Oaxis',
    'administrador@oaxis',
    NULL,
    '$2a$10$aSk0jG6fi2OoG2JE/WalGeYp0y3f1aPj70KTs3xIGfQIKb2AzYeHO',
    TRUE,
    'a0000000-0000-0000-0000-000000000001',
    'ATIVO'
);

-- Transportadora de teste
-- Email : transportadora@oaxis
-- Senha : 1234  (BCrypt cost 10)
INSERT INTO transportadora (
    ID_CODIGO, CNPJ, RAZAO_SOCIAL, NOME_FANTASIA,
    EMAIL, WHATSAPP, SENHA_HASH,
    IS_ADMIN, PLANO_ID, STATUS
) VALUES (
    'b0000000-0000-0000-0000-000000000002',
    '11.111.111/0001-11',
    'Transportadora Oaxis Ltda',
    'Transportadora Oaxis',
    'transportadora@oaxis',
    '+5511999990001',
    '$2a$10$aSk0jG6fi2OoG2JE/WalGeYp0y3f1aPj70KTs3xIGfQIKb2AzYeHO',
    FALSE,
    'a0000000-0000-0000-0000-000000000002',
    'ATIVO'
);

-- Motorista de teste
-- CPF   : 12345678909
-- Senha : 1234  (BCrypt cost 10)
INSERT INTO motorista (
    ID_CODIGO, CPF, NOME_COMPLETO, EMAIL, WHATSAPP,
    SENHA_HASH, STATUS
) VALUES (
    'c0000000-0000-0000-0000-000000000001',
    '12345678909',
    'Motorista Oaxis',
    'motorista@oaxis',
    '+5511988880001',
    '$2a$10$aSk0jG6fi2OoG2JE/WalGeYp0y3f1aPj70KTs3xIGfQIKb2AzYeHO',
    'APROVADO'
);

INSERT INTO veiculo (
    ID_CODIGO, MOTORISTA_ID, TIPO_VEICULO, TIPO_CARROCERIA,
    PLACA, TEM_RASTREADOR
) VALUES (
    'd0000000-0000-0000-0000-000000000001',
    'c0000000-0000-0000-0000-000000000001',
    'TRUCK',
    'BAU',
    'OAX1S23',
    TRUE
);
