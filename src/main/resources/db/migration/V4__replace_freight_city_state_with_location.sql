-- V4: substitui colunas cidade/estado por localizacao em frete (idempotente)

ALTER TABLE frete
    ADD COLUMN IF NOT EXISTS localizacao_origem VARCHAR(150),
    ADD COLUMN IF NOT EXISTS localizacao_destino VARCHAR(150);

DO $$
BEGIN
    IF EXISTS (
        SELECT 1 FROM information_schema.columns
        WHERE table_name = 'frete' AND column_name = 'cidade_origem'
    ) THEN
        UPDATE frete
        SET localizacao_origem  = COALESCE(localizacao_origem,  cidade_origem  || ' - ' || estado_origem),
            localizacao_destino = COALESCE(localizacao_destino, cidade_destino || ' - ' || estado_destino)
        WHERE cidade_origem IS NOT NULL;
    END IF;
END $$;

DO $$
BEGIN
    IF EXISTS (
        SELECT 1 FROM information_schema.columns
        WHERE table_name = 'frete' AND column_name = 'localizacao_origem' AND is_nullable = 'YES'
    ) THEN
        ALTER TABLE frete ALTER COLUMN localizacao_origem SET NOT NULL;
    END IF;

    IF EXISTS (
        SELECT 1 FROM information_schema.columns
        WHERE table_name = 'frete' AND column_name = 'localizacao_destino' AND is_nullable = 'YES'
    ) THEN
        ALTER TABLE frete ALTER COLUMN localizacao_destino SET NOT NULL;
    END IF;
END $$;

DROP INDEX IF EXISTS idx_frete_estado_origem;
DROP INDEX IF EXISTS idx_frete_estado_destino;

CREATE INDEX IF NOT EXISTS idx_frete_localizacao_origem ON frete(localizacao_origem);
CREATE INDEX IF NOT EXISTS idx_frete_localizacao_destino ON frete(localizacao_destino);

ALTER TABLE frete
    DROP COLUMN IF EXISTS estado_origem,
    DROP COLUMN IF EXISTS cidade_origem,
    DROP COLUMN IF EXISTS estado_destino,
    DROP COLUMN IF EXISTS cidade_destino;
