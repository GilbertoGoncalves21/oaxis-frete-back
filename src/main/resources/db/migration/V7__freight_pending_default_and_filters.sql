-- V7: ajusta status default de frete para PUBLICADO e cria índices de filtros (idempotente)

DO $$
BEGIN
    IF EXISTS (
        SELECT 1 FROM information_schema.columns
        WHERE table_name = 'frete' AND column_name = 'status'
    ) AND (
        SELECT column_default
        FROM information_schema.columns
        WHERE table_name = 'frete' AND column_name = 'status'
    ) IS DISTINCT FROM '''PUBLICADO'''::text THEN
        ALTER TABLE frete
            ALTER COLUMN status SET DEFAULT 'PUBLICADO';
    END IF;
END $$;

DO $$
BEGIN
    IF EXISTS (
        SELECT 1 FROM information_schema.columns
        WHERE table_name = 'frete' AND column_name = 'tipo_veiculo_necessario'
    ) THEN
        CREATE INDEX IF NOT EXISTS idx_frete_tipo_veiculo_necessario
            ON frete(tipo_veiculo_necessario);
    END IF;

    IF EXISTS (
        SELECT 1 FROM information_schema.columns
        WHERE table_name = 'frete' AND column_name = 'tipo_carroceria_necessaria'
    ) THEN
        CREATE INDEX IF NOT EXISTS idx_frete_tipo_carroceria_necessaria
            ON frete(tipo_carroceria_necessaria);
    END IF;

    IF EXISTS (
        SELECT 1 FROM information_schema.columns
        WHERE table_name = 'frete' AND column_name = 'exige_rastreador'
    ) THEN
        CREATE INDEX IF NOT EXISTS idx_frete_exige_rastreador
            ON frete(exige_rastreador);
    END IF;
END $$;
