-- V9: consolida tipos legados FIORINO (MINIVAN) e VAN em VUC (LIGHT_TRUCK)
DO $$
BEGIN
    IF EXISTS (
        SELECT 1 FROM information_schema.columns
        WHERE table_name = 'frete' AND column_name = 'tipo_veiculo_necessario'
    ) THEN
        UPDATE frete
        SET tipo_veiculo_necessario = 'VUC'
        WHERE tipo_veiculo_necessario IN ('FIORINO', 'VAN');
    END IF;

    IF EXISTS (
        SELECT 1 FROM information_schema.columns
        WHERE table_name = 'veiculo' AND column_name = 'tipo_veiculo'
    ) THEN
        UPDATE veiculo
        SET tipo_veiculo = 'VUC'
        WHERE tipo_veiculo IN ('FIORINO', 'VAN');
    END IF;
END $$;
