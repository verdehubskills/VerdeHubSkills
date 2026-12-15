-- Schema idempotente: roda a cada subida sem apagar dados existentes.

CREATE TABLE IF NOT EXISTS talentos (
    id SERIAL PRIMARY KEY,
    codigo_anonimo VARCHAR(50) UNIQUE NOT NULL,
    nome_completo VARCHAR(150) NOT NULL,
    email VARCHAR(150) UNIQUE NOT NULL,
    municipio VARCHAR(100) NOT NULL,
    nivel_xp INTEGER DEFAULT 0,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS trilhas (
    id SERIAL PRIMARY KEY,
    titulo VARCHAR(100) NOT NULL,
    categoria VARCHAR(50) NOT NULL,
    descricao TEXT
);

CREATE TABLE IF NOT EXISTS desafios (
    id SERIAL PRIMARY KEY,
    trilha_id INTEGER REFERENCES trilhas(id) ON DELETE CASCADE,
    titulo VARCHAR(150) NOT NULL,
    nivel_dificuldade INTEGER CHECK (nivel_dificuldade BETWEEN 1 AND 5),
    xp_recompensa INTEGER NOT NULL,
    descricao TEXT
);

CREATE TABLE IF NOT EXISTS talento_competencias (
    id SERIAL PRIMARY KEY,
    talento_id INTEGER REFERENCES talentos(id) ON DELETE CASCADE,
    nome_competencia VARCHAR(100) NOT NULL,
    categoria VARCHAR(50) NOT NULL,
    proficiencia INTEGER CHECK (proficiencia BETWEEN 0 AND 100),
    UNIQUE(talento_id, nome_competencia)
);

CREATE TABLE IF NOT EXISTS recrutadores (
    id SERIAL PRIMARY KEY,
    nome_empresa VARCHAR(150) NOT NULL,
    responsavel VARCHAR(100) NOT NULL,
    email VARCHAR(150) UNIQUE NOT NULL
);

CREATE TABLE IF NOT EXISTS vagas (
    id SERIAL PRIMARY KEY,
    recrutador_id INTEGER REFERENCES recrutadores(id) ON DELETE CASCADE,
    titulo_cargo VARCHAR(150) NOT NULL,
    municipio VARCHAR(100) NOT NULL,
    modalidade VARCHAR(50) NOT NULL,
    status VARCHAR(30) DEFAULT 'ATIVA',
    descricao TEXT,
    faixa_salarial VARCHAR(100),
    tipo_contrato VARCHAR(100),
    jornada VARCHAR(100),
    beneficios TEXT,
    prazo_candidatura DATE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

ALTER TABLE vagas ADD COLUMN IF NOT EXISTS descricao TEXT;
ALTER TABLE vagas ADD COLUMN IF NOT EXISTS faixa_salarial VARCHAR(100);
ALTER TABLE vagas ADD COLUMN IF NOT EXISTS tipo_contrato VARCHAR(100);
ALTER TABLE vagas ADD COLUMN IF NOT EXISTS jornada VARCHAR(100);
ALTER TABLE vagas ADD COLUMN IF NOT EXISTS beneficios TEXT;
ALTER TABLE vagas ADD COLUMN IF NOT EXISTS prazo_candidatura DATE;

CREATE TABLE IF NOT EXISTS vagas_competencias (
    id SERIAL PRIMARY KEY,
    vaga_id INTEGER REFERENCES vagas(id) ON DELETE CASCADE,
    nome_competencia VARCHAR(100) NOT NULL,
    peso_exigido INTEGER CHECK (peso_exigido BETWEEN 1 AND 100),
    UNIQUE(vaga_id, nome_competencia)
);

CREATE TABLE IF NOT EXISTS submissoes_desafios (
    id SERIAL PRIMARY KEY,
    talento_id INTEGER REFERENCES talentos(id) ON DELETE CASCADE,
    desafio_id INTEGER REFERENCES desafios(id) ON DELETE CASCADE,
    url_entrega VARCHAR(255) NOT NULL,
    status VARCHAR(30) DEFAULT 'PENDENTE',
    data_submissao TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    xp_creditado BOOLEAN NOT NULL DEFAULT FALSE
);
ALTER TABLE submissoes_desafios ADD COLUMN IF NOT EXISTS resumo TEXT;
ALTER TABLE submissoes_desafios ADD COLUMN IF NOT EXISTS nota_ia INTEGER;
ALTER TABLE submissoes_desafios ADD COLUMN IF NOT EXISTS feedback_ia TEXT;

CREATE TABLE IF NOT EXISTS solicitacoes_entrevista (
    id SERIAL PRIMARY KEY,
    vaga_id INTEGER REFERENCES vagas(id) ON DELETE CASCADE,
    talento_codigo VARCHAR(50) NOT NULL,
    recrutador_id INTEGER REFERENCES recrutadores(id) ON DELETE CASCADE,
    status VARCHAR(30) DEFAULT 'AGENDADA',
    data_solicitacao TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- =========================================================
-- Identidade e acesso (ADR 0004): uma credencial por usuário.
-- TALENTO nasce de cadastro público; RECRUTADOR só por convite do admin;
-- ADMIN só por bootstrap/script. Senha nunca em texto: só hash BCrypt.
-- =========================================================
CREATE TABLE IF NOT EXISTS usuarios (
    id SERIAL PRIMARY KEY,
    email VARCHAR(150) UNIQUE NOT NULL,
    cpf VARCHAR(11) UNIQUE,
    senha_hash VARCHAR(100) NOT NULL,
    papel VARCHAR(20) NOT NULL,
    ativo BOOLEAN NOT NULL DEFAULT TRUE,
    pendente BOOLEAN NOT NULL DEFAULT FALSE,
    trocar_senha BOOLEAN NOT NULL DEFAULT FALSE,
    talento_id INTEGER REFERENCES talentos(id) ON DELETE CASCADE,
    recrutador_id INTEGER REFERENCES recrutadores(id) ON DELETE CASCADE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

ALTER TABLE usuarios ADD COLUMN IF NOT EXISTS cpf VARCHAR(11);
CREATE UNIQUE INDEX IF NOT EXISTS idx_usuarios_cpf_unique ON usuarios (cpf) WHERE cpf IS NOT NULL;
CREATE INDEX IF NOT EXISTS idx_usuarios_email ON usuarios (LOWER(email));
CREATE INDEX IF NOT EXISTS idx_usuarios_recrutador ON usuarios (recrutador_id);

-- Códigos temporários de e-mail: guardamos somente hash, finalidade e validade.
CREATE TABLE IF NOT EXISTS email_verification_codes (
    id BIGSERIAL PRIMARY KEY,
    recipient_email VARCHAR(150) NOT NULL,
    user_id INTEGER REFERENCES usuarios(id) ON DELETE CASCADE,
    purpose VARCHAR(30) NOT NULL,
    code_hash VARCHAR(100) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    expires_at TIMESTAMP WITH TIME ZONE NOT NULL,
    attempts INTEGER NOT NULL DEFAULT 0,
    consumed_at TIMESTAMP WITH TIME ZONE
);
CREATE INDEX IF NOT EXISTS idx_email_verification_recipient_purpose_created
    ON email_verification_codes (recipient_email, purpose, created_at);

-- =========================================================
-- XP e competência comprovada (ADR 0005): o XP do talento só sobe por
-- entrega APROVADA, e cada aprovação grava a competência com a data.
-- =========================================================
CREATE TABLE IF NOT EXISTS talento_trilhas (
    id SERIAL PRIMARY KEY,
    talento_id INTEGER NOT NULL REFERENCES talentos(id) ON DELETE CASCADE,
    trilha_id INTEGER NOT NULL REFERENCES trilhas(id) ON DELETE CASCADE,
    concluida_em TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (talento_id, trilha_id)
);

ALTER TABLE talentos ADD COLUMN IF NOT EXISTS titulo_profissional VARCHAR(150);
ALTER TABLE talentos ADD COLUMN IF NOT EXISTS resumo VARCHAR(2000);
ALTER TABLE talentos ADD COLUMN IF NOT EXISTS experiencias VARCHAR(2000);
ALTER TABLE talentos ADD COLUMN IF NOT EXISTS formacao VARCHAR(2000);


-- Perfil completo do talento (dado pessoal: endereço, contato, foto) e moderação
ALTER TABLE talentos ADD COLUMN IF NOT EXISTS cep VARCHAR(9);
ALTER TABLE talentos ADD COLUMN IF NOT EXISTS logradouro VARCHAR(120);
ALTER TABLE talentos ADD COLUMN IF NOT EXISTS numero VARCHAR(20);
ALTER TABLE talentos ADD COLUMN IF NOT EXISTS complemento VARCHAR(120);
ALTER TABLE talentos ADD COLUMN IF NOT EXISTS bairro VARCHAR(80);
ALTER TABLE talentos ADD COLUMN IF NOT EXISTS estado VARCHAR(2);
ALTER TABLE talentos ADD COLUMN IF NOT EXISTS telefone VARCHAR(40);
ALTER TABLE talentos ADD COLUMN IF NOT EXISTS data_nascimento VARCHAR(10);
ALTER TABLE talentos ADD COLUMN IF NOT EXISTS genero VARCHAR(20);
ALTER TABLE talentos ADD COLUMN IF NOT EXISTS disponibilidade VARCHAR(60);
ALTER TABLE talentos ADD COLUMN IF NOT EXISTS area_profissional VARCHAR(80);
ALTER TABLE talentos ADD COLUMN IF NOT EXISTS foto_url TEXT;
ALTER TABLE talentos ADD COLUMN IF NOT EXISTS status_moderacao VARCHAR(20) DEFAULT 'PENDENTE';
ALTER TABLE talentos ADD COLUMN IF NOT EXISTS motivo_moderacao VARCHAR(255);

-- Contato da empresa recrutadora (dado pessoal do responsável)
ALTER TABLE recrutadores ADD COLUMN IF NOT EXISTS email_contato VARCHAR(150);
ALTER TABLE recrutadores ADD COLUMN IF NOT EXISTS telefone VARCHAR(40);
ALTER TABLE recrutadores ADD COLUMN IF NOT EXISTS cnpj VARCHAR(20);
ALTER TABLE recrutadores ADD COLUMN IF NOT EXISTS site VARCHAR(150);

CREATE INDEX IF NOT EXISTS idx_submissoes_talento ON submissoes_desafios (talento_id);
CREATE INDEX IF NOT EXISTS idx_talento_competencias_talento ON talento_competencias (talento_id);

-- =========================================================
-- LGPD (Lei 13.709/2018): registro de consentimento e trilha de auditoria
-- de tratamento. Dado pessoal só é tratado com base legal registrada.
-- =========================================================
CREATE TABLE IF NOT EXISTS consentimentos (
    id SERIAL PRIMARY KEY,
    usuario_id INTEGER NOT NULL REFERENCES usuarios(id) ON DELETE CASCADE,
    finalidade VARCHAR(60) NOT NULL,          -- ex.: TERMOS_E_PRIVACIDADE, MARKETING
    versao_documento VARCHAR(20) NOT NULL,    -- versão dos termos aceita
    aceito BOOLEAN NOT NULL DEFAULT TRUE,
    data_aceite TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    data_revogacao TIMESTAMP WITH TIME ZONE,
    ip_origem VARCHAR(45)
);

CREATE INDEX IF NOT EXISTS idx_consentimentos_usuario ON consentimentos (usuario_id);

CREATE TABLE IF NOT EXISTS auditoria_tratamento (
    id SERIAL PRIMARY KEY,
    usuario_id INTEGER,
    acao VARCHAR(40) NOT NULL,                -- CADASTRO, LOGIN, ALTERACAO_DADOS, EXCLUSAO, REVOGACAO...
    detalhe VARCHAR(255),
    data_evento TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_auditoria_usuario ON auditoria_tratamento (usuario_id);

-- LGPD: o titular pediu exclusão; a conta fica inativa até o admin concluir.
ALTER TABLE usuarios ADD COLUMN IF NOT EXISTS exclusao_solicitada BOOLEAN DEFAULT FALSE;

-- Candidatura do talento a uma vaga (liga o site à triagem do recrutador).
CREATE TABLE IF NOT EXISTS candidaturas (
    id SERIAL PRIMARY KEY,
    talento_id INTEGER NOT NULL REFERENCES talentos(id) ON DELETE CASCADE,
    vaga_id INTEGER NOT NULL REFERENCES vagas(id) ON DELETE CASCADE,
    status VARCHAR(20) NOT NULL DEFAULT 'EM_ANALISE',
    data_candidatura TIMESTAMPTZ DEFAULT NOW(),
    entrevista_solicitada BOOLEAN NOT NULL DEFAULT FALSE,
    entrevista_em TIMESTAMPTZ,
    CONSTRAINT candidatura_unica UNIQUE (talento_id, vaga_id)
);
