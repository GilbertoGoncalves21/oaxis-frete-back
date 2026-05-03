ALTER TABLE frete
    ADD COLUMN localizacao_origem VARCHAR(150),
    ADD COLUMN localizacao_destino VARCHAR(150);

UPDATE frete
SET localizacao_origem = cidade_origem || ' - ' || estado_origem,
    localizacao_destino = cidade_destino || ' - ' || estado_destino;

ALTER TABLE frete
    ALTER COLUMN localizacao_origem SET NOT NULL,
    ALTER COLUMN localizacao_destino SET NOT NULL;

DROP INDEX IF EXISTS idx_frete_estado_origem;
DROP INDEX IF EXISTS idx_frete_estado_destino;

CREATE INDEX idx_frete_localizacao_origem ON frete(localizacao_origem);
CREATE INDEX idx_frete_localizacao_destino ON frete(localizacao_destino);

ALTER TABLE frete
    DROP COLUMN estado_origem,
    DROP COLUMN cidade_origem,
    DROP COLUMN estado_destino,
    DROP COLUMN cidade_destino;
