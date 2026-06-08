CREATE TABLE IF NOT EXISTS ponto_encontro (
    id VARCHAR(255) PRIMARY KEY,
    igual_ao_inicio_da_rota BOOLEAN DEFAULT FALSE,
    nome_local VARCHAR(255) NOT NULL,
    latitude NUMERIC(10, 7) NOT NULL,
    longitude NUMERIC(10, 7) NOT NULL,
    endereco_id VARCHAR(255),
    criado_em TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    atualizado_em TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

ALTER TABLE rota ADD COLUMN IF NOT EXISTS ponto_encontro_id VARCHAR(255);
ALTER TABLE rota ADD CONSTRAINT fk_rota_ponto_encontro FOREIGN KEY (ponto_encontro_id) REFERENCES ponto_encontro(id);
ALTER TABLE ponto_encontro ADD CONSTRAINT fk_ponto_encontro_endereco FOREIGN KEY (endereco_id) REFERENCES endereco(id);

-- Índices para performance: consulta por rota e endereço (requisito de performance)
CREATE INDEX IF NOT EXISTS idx_ponto_encontro_rota ON ponto_encontro(id);
CREATE INDEX IF NOT EXISTS idx_ponto_encontro_endereco_id ON ponto_encontro(endereco_id);