ALTER TABLE transportadora
    ALTER COLUMN status DROP DEFAULT,
    ALTER COLUMN status TYPE VARCHAR(40) USING status::text,
    ALTER COLUMN status SET DEFAULT 'AGUARDANDO_CONFIRMACAO';

ALTER TABLE motorista
    ALTER COLUMN status DROP DEFAULT,
    ALTER COLUMN status TYPE VARCHAR(40) USING status::text,
    ALTER COLUMN status SET DEFAULT 'AGUARDANDO';

ALTER TABLE veiculo
    ALTER COLUMN tipo_veiculo TYPE VARCHAR(40) USING tipo_veiculo::text,
    ALTER COLUMN tipo_carroceria TYPE VARCHAR(40) USING tipo_carroceria::text;

ALTER TABLE frete
    ALTER COLUMN tipo_veiculo_necessario TYPE VARCHAR(40) USING tipo_veiculo_necessario::text,
    ALTER COLUMN tipo_carroceria_necessaria TYPE VARCHAR(40) USING tipo_carroceria_necessaria::text,
    ALTER COLUMN status DROP DEFAULT,
    ALTER COLUMN status TYPE VARCHAR(40) USING status::text,
    ALTER COLUMN status SET DEFAULT 'RASCUNHO';

ALTER TABLE codigo_verificacao
    ALTER COLUMN finalidade TYPE VARCHAR(40) USING finalidade::text;

ALTER TABLE assinatura
    ALTER COLUMN status DROP DEFAULT,
    ALTER COLUMN status TYPE VARCHAR(40) USING status::text,
    ALTER COLUMN status SET DEFAULT 'ATIVA';

ALTER TABLE fatura
    ALTER COLUMN status DROP DEFAULT,
    ALTER COLUMN status TYPE VARCHAR(40) USING status::text,
    ALTER COLUMN status SET DEFAULT 'PENDENTE';
