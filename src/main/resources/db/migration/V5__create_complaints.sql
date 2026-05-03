CREATE TABLE IF NOT EXISTS reclamacao (
    id_codigo UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    tipo_reclamante VARCHAR(20) NOT NULL,
    reclamante_id UUID NOT NULL,
    assunto VARCHAR(140) NOT NULL,
    mensagem TEXT NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'ABERTA',
    resposta_admin TEXT,
    respondida_em TIMESTAMP,
    respondida_por_id UUID REFERENCES transportadora(id_codigo),
    criado_em TIMESTAMP NOT NULL DEFAULT NOW(),
    atualizado_em TIMESTAMP NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_reclamacao_tipo_reclamante CHECK (tipo_reclamante IN ('TRANSPORTADORA', 'MOTORISTA')),
    CONSTRAINT chk_reclamacao_status CHECK (status IN ('ABERTA', 'RESPONDIDA'))
);

CREATE INDEX IF NOT EXISTS idx_reclamacao_reclamante ON reclamacao(tipo_reclamante, reclamante_id);
CREATE INDEX IF NOT EXISTS idx_reclamacao_status ON reclamacao(status);
CREATE INDEX IF NOT EXISTS idx_reclamacao_criado_em ON reclamacao(criado_em DESC);
