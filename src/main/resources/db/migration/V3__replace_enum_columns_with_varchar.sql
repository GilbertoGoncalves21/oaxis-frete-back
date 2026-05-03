-- V3: converte colunas ENUM para VARCHAR(40) (idempotente)
-- Só executa cada ALTER se a coluna ainda não for do tipo character varying

DO $$
BEGIN
    IF EXISTS (
        SELECT 1 FROM information_schema.columns
        WHERE table_name = 'transportadora' AND column_name = 'status'
          AND data_type != 'character varying'
    ) THEN
        ALTER TABLE transportadora
            ALTER COLUMN status DROP DEFAULT,
            ALTER COLUMN status TYPE VARCHAR(40) USING status::text,
            ALTER COLUMN status SET DEFAULT 'AGUARDANDO_CONFIRMACAO';
    END IF;
END $$;

DO $$
BEGIN
    IF EXISTS (
        SELECT 1 FROM information_schema.columns
        WHERE table_name = 'motorista' AND column_name = 'status'
          AND data_type != 'character varying'
    ) THEN
        ALTER TABLE motorista
            ALTER COLUMN status DROP DEFAULT,
            ALTER COLUMN status TYPE VARCHAR(40) USING status::text,
            ALTER COLUMN status SET DEFAULT 'AGUARDANDO';
    END IF;
END $$;

DO $$
BEGIN
    IF EXISTS (
        SELECT 1 FROM information_schema.columns
        WHERE table_name = 'veiculo' AND column_name = 'tipo_veiculo'
          AND data_type != 'character varying'
    ) THEN
        ALTER TABLE veiculo
            ALTER COLUMN tipo_veiculo TYPE VARCHAR(40) USING tipo_veiculo::text,
            ALTER COLUMN tipo_carroceria TYPE VARCHAR(40) USING tipo_carroceria::text;
    END IF;
END $$;

DO $$
BEGIN
    IF EXISTS (
        SELECT 1 FROM information_schema.columns
        WHERE table_name = 'frete' AND column_name = 'status'
          AND data_type != 'character varying'
    ) THEN
        ALTER TABLE frete
            ALTER COLUMN tipo_veiculo_necessario TYPE VARCHAR(40) USING tipo_veiculo_necessario::text,
            ALTER COLUMN tipo_carroceria_necessaria TYPE VARCHAR(40) USING tipo_carroceria_necessaria::text,
            ALTER COLUMN status DROP DEFAULT,
            ALTER COLUMN status TYPE VARCHAR(40) USING status::text,
            ALTER COLUMN status SET DEFAULT 'RASCUNHO';
    END IF;
END $$;

DO $$
BEGIN
    IF EXISTS (
        SELECT 1 FROM information_schema.columns
        WHERE table_name = 'codigo_verificacao' AND column_name = 'finalidade'
          AND data_type != 'character varying'
    ) THEN
        ALTER TABLE codigo_verificacao
            ALTER COLUMN finalidade TYPE VARCHAR(40) USING finalidade::text;
    END IF;
END $$;

DO $$
BEGIN
    IF EXISTS (
        SELECT 1 FROM information_schema.columns
        WHERE table_name = 'assinatura' AND column_name = 'status'
          AND data_type != 'character varying'
    ) THEN
        ALTER TABLE assinatura
            ALTER COLUMN status DROP DEFAULT,
            ALTER COLUMN status TYPE VARCHAR(40) USING status::text,
            ALTER COLUMN status SET DEFAULT 'ATIVA';
    END IF;
END $$;

DO $$
BEGIN
    IF EXISTS (
        SELECT 1 FROM information_schema.columns
        WHERE table_name = 'fatura' AND column_name = 'status'
          AND data_type != 'character varying'
    ) THEN
        ALTER TABLE fatura
            ALTER COLUMN status DROP DEFAULT,
            ALTER COLUMN status TYPE VARCHAR(40) USING status::text,
            ALTER COLUMN status SET DEFAULT 'PENDENTE';
    END IF;
END $$;
