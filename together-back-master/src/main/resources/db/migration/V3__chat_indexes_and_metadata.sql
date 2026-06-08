ALTER TABLE mensagem_chat
    ADD COLUMN IF NOT EXISTS metadata JSONB;

CREATE INDEX IF NOT EXISTS idx_mensagem_rota_data
    ON mensagem_chat (rota_id, data_envio ASC);

CREATE INDEX IF NOT EXISTS idx_mensagem_remetente
    ON mensagem_chat (remetente_id)
    WHERE remetente_id IS NOT NULL;

CREATE INDEX IF NOT EXISTS idx_mensagem_tipo
    ON mensagem_chat (tipo);

CREATE INDEX IF NOT EXISTS idx_mensagem_metadata
    ON mensagem_chat USING GIN (metadata)
    WHERE metadata IS NOT NULL;