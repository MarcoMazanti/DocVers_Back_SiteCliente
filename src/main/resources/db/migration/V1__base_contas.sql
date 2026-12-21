CREATE TABLE IF NOT EXISTS endereco (
    id BIGSERIAL PRIMARY KEY,
    cep VARCHAR(255),
    logradouro VARCHAR(255),
    numero VARCHAR(255),
    complemento VARCHAR(255),
    bairro VARCHAR(255),
    cidade VARCHAR(255),
    uf VARCHAR(2)
);

CREATE TABLE IF NOT EXISTS instituicao (
    id BIGSERIAL PRIMARY KEY,
    id_matriz BIGINT NOT NULL,
    id_endereco BIGINT,
    cnpj VARCHAR(14) NOT NULL UNIQUE,
    email_institucional VARCHAR(255) NOT NULL,
    telefone VARCHAR(255),
    nome_fantasia VARCHAR(255),
    razao_social VARCHAR(255),
    client_id VARCHAR(255) UNIQUE,
    client_secret VARCHAR(255),
    situacao VARCHAR(255)
);

CREATE TABLE IF NOT EXISTS plano (
    id BIGSERIAL PRIMARY KEY,
    codigo VARCHAR(255) UNIQUE,
    nome VARCHAR(255),
    descricao VARCHAR(255),
    ativo BOOLEAN NOT NULL,
    ordem INTEGER NOT NULL,
    preco_mensal NUMERIC(19,2),
    preco_anual NUMERIC(19,2),
    preco_polo_adicional NUMERIC(19,2),
    polos_incluidos INTEGER NOT NULL,
    armazenamento_gb BIGINT NOT NULL,
    chamadas_api_mes BIGINT NOT NULL
);

CREATE TABLE IF NOT EXISTS contrato (
    id BIGSERIAL PRIMARY KEY,
    codigo_publico UUID NOT NULL UNIQUE,
    id_instituicao BIGINT,
    id_plano BIGINT,
    status VARCHAR(255),
    ciclo VARCHAR(255),
    data_inicio DATE,
    data_fim DATE,
    renovacao_automatica BOOLEAN NOT NULL,
    valor_base NUMERIC(19,2),
    valor_polo_adicional NUMERIC(19,2),
    polos_adicionais INTEGER NOT NULL,
    limite_polos INTEGER NOT NULL,
    limite_armazenamento_gb BIGINT NOT NULL,
    limite_chamadas_api_mes BIGINT NOT NULL,
    criado_em TIMESTAMP,
    cancelado_em TIMESTAMP,
    motivo_cancelamento VARCHAR(255)
);

CREATE TABLE IF NOT EXISTS usuario (
    id BIGSERIAL PRIMARY KEY,
    id_instituicao BIGINT,
    nome VARCHAR(255),
    email VARCHAR(255) NOT NULL UNIQUE,
    telefone VARCHAR(255),
    senha_hash VARCHAR(255) NOT NULL,
    situacao VARCHAR(255),
    email_verificado BOOLEAN NOT NULL,
    criado_em TIMESTAMP,
    ultimo_login_em TIMESTAMP
);

CREATE TABLE IF NOT EXISTS sessao (
    id UUID PRIMARY KEY,
    token_hash VARCHAR(64) NOT NULL UNIQUE,
    id_usuario BIGINT NOT NULL,
    criado_em TIMESTAMP NOT NULL,
    expira_em TIMESTAMP NOT NULL,
    revogada_em TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_sessao_token_hash ON sessao(token_hash);
