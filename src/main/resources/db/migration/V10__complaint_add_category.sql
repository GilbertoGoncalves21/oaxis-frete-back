-- V10: adiciona categoria à reclamação (RECLAMACAO|SUGESTAO|DUVIDA|BUG)
DO $$
BEGIN
    IF EXISTS (SELECT 1 FROM information_schema.tables WHERE table_name = 'reclamacao')
       AND NOT EXISTS (
           SELECT 1 FROM information_schema.columns
           WHERE table_name = 'reclamacao' AND column_name = 'categoria'
       ) THEN
        ALTER TABLE reclamacao
            ADD COLUMN categoria VARCHAR(20) NOT NULL DEFAULT 'RECLAMACAO';

        ALTER TABLE reclamacao
            ADD CONSTRAINT chk_reclamacao_categoria
                CHECK (categoria IN ('RECLAMACAO', 'SUGESTAO', 'DUVIDA', 'BUG'));
    END IF;
END $$;

CREATE INDEX IF NOT EXISTS idx_reclamacao_categoria ON reclamacao(categoria);
