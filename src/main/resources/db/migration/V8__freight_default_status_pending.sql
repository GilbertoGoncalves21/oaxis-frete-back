-- V8: altera o status padrão de novos fretes para PENDENTE (idempotente)
DO $$
BEGIN
    IF EXISTS (
        SELECT 1 FROM information_schema.columns
        WHERE table_name = 'frete' AND column_name = 'status'
    ) AND (
        SELECT column_default
        FROM information_schema.columns
        WHERE table_name = 'frete' AND column_name = 'status'
    ) IS DISTINCT FROM '''PENDENTE'''::text THEN
        ALTER TABLE frete
            ALTER COLUMN status SET DEFAULT 'PENDENTE';
    END IF;
END $$;
