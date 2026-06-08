CREATE EXTENSION IF NOT EXISTS unaccent;
CREATE EXTENSION IF NOT EXISTS pg_trgm;

CREATE INDEX IF NOT EXISTS idx_rota_nome_trgm
    ON rota
    USING gin (unaccent(lower(nome)) gin_trgm_ops);

CREATE INDEX IF NOT EXISTS idx_endereco_logradouro_trgm
    ON endereco
    USING gin (unaccent(lower(logradouro)) gin_trgm_ops);

CREATE INDEX IF NOT EXISTS idx_endereco_bairro_trgm
    ON endereco
    USING gin (unaccent(lower(bairro)) gin_trgm_ops);

CREATE INDEX IF NOT EXISTS idx_endereco_cidade_trgm
    ON endereco
    USING gin (unaccent(lower(cidade)) gin_trgm_ops);

CREATE INDEX IF NOT EXISTS idx_endereco_cep_trgm
    ON endereco
    USING gin (unaccent(lower(cep)) gin_trgm_ops);