-- Atualiza ParticipacaoRota para registrar a confirmação do ponto de encontro
ALTER TABLE participacao_rota ADD COLUMN IF NOT EXISTS confirmou_ponto_encontro BOOLEAN DEFAULT FALSE;
ALTER TABLE participacao_rota ADD COLUMN IF NOT EXISTS confirmou_ponto_encontro_em TIMESTAMP WITH TIME ZONE;
ALTER TABLE participacao_rota ADD CONSTRAINT uk_participacao_rota_usuaria UNIQUE (rota_id, usuaria_id);

-- Cria a tabela de Convites
CREATE TABLE IF NOT EXISTS convite_rota (
    id VARCHAR(255) PRIMARY KEY,
    rota_id VARCHAR(255) NOT NULL,
    convidada_id VARCHAR(255) NOT NULL,
    convidada_por_id VARCHAR(255) NOT NULL,
    status VARCHAR(50) NOT NULL DEFAULT 'PENDENTE',
    criado_em TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    expira_em TIMESTAMP WITH TIME ZONE,
    respondido_em TIMESTAMP WITH TIME ZONE,
    CONSTRAINT fk_convite_rota FOREIGN KEY (rota_id) REFERENCES rota(id),
    CONSTRAINT fk_convite_convidada FOREIGN KEY (convidada_id) REFERENCES usuaria(id),
    CONSTRAINT fk_convite_autor FOREIGN KEY (convidada_por_id) REFERENCES usuaria(id),
    CONSTRAINT uk_convite_rota_convidada UNIQUE (rota_id, convidada_id)
);

-- Limite de participantes na Rota
ALTER TABLE rota ADD COLUMN IF NOT EXISTS limite_participantes INTEGER DEFAULT 4;

-- Índices de performance exigidos no escopo
CREATE INDEX IF NOT EXISTS idx_convite_convidada ON convite_rota(convidada_id);
CREATE INDEX IF NOT EXISTS idx_convite_status ON convite_rota(status);
CREATE INDEX IF NOT EXISTS idx_convite_expiracao ON convite_rota(expira_em);