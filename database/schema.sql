DROP TABLE IF EXISTS solicitacoes_entrevista CASCADE;
DROP TABLE IF EXISTS submissoes_desafios CASCADE;
DROP TABLE IF EXISTS vagas_competencias CASCADE;
DROP TABLE IF EXISTS vagas CASCADE;
DROP TABLE IF EXISTS talento_competencias CASCADE;
DROP TABLE IF EXISTS desafios CASCADE;
DROP TABLE IF EXISTS trilhas CASCADE;
DROP TABLE IF EXISTS talentos CASCADE;
DROP TABLE IF EXISTS recrutadores CASCADE;

CREATE TABLE talentos (
    id SERIAL PRIMARY KEY,
    codigo_anonimo VARCHAR(50) UNIQUE NOT NULL,
    nome_completo VARCHAR(150) NOT NULL,
    email VARCHAR(150) UNIQUE NOT NULL,
    municipio VARCHAR(100) NOT NULL,
    nivel_xp INTEGER DEFAULT 0,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE trilhas (
    id SERIAL PRIMARY KEY,
    titulo VARCHAR(100) NOT NULL,
    categoria VARCHAR(50) NOT NULL,
    descricao TEXT
);

CREATE TABLE desafios (
    id SERIAL PRIMARY KEY,
    trilha_id INTEGER REFERENCES trilhas(id) ON DELETE CASCADE,
    titulo VARCHAR(150) NOT NULL,
    nivel_dificuldade INTEGER CHECK (nivel_dificuldade BETWEEN 1 AND 5),
    xp_recompensa INTEGER NOT NULL,
    descricao TEXT
);

CREATE TABLE talento_competencias (
    id SERIAL PRIMARY KEY,
    talento_id INTEGER REFERENCES talentos(id) ON DELETE CASCADE,
    nome_competencia VARCHAR(100) NOT NULL,
    categoria VARCHAR(50) NOT NULL,
    proficiencia INTEGER CHECK (proficiencia BETWEEN 0 AND 100),
    UNIQUE(talento_id, nome_competencia)
);

CREATE TABLE recrutadores (
    id SERIAL PRIMARY KEY,
    nome_empresa VARCHAR(150) NOT NULL,
    responsavel VARCHAR(100) NOT NULL,
    email VARCHAR(150) UNIQUE NOT NULL
);

CREATE TABLE vagas (
    id SERIAL PRIMARY KEY,
    recrutador_id INTEGER REFERENCES recrutadores(id) ON DELETE CASCADE,
    titulo_cargo VARCHAR(150) NOT NULL,
    municipio VARCHAR(100) NOT NULL,
    modalidade VARCHAR(50) NOT NULL,
    status VARCHAR(30) DEFAULT 'ATIVA',
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE vagas_competencias (
    id SERIAL PRIMARY KEY,
    vaga_id INTEGER REFERENCES vagas(id) ON DELETE CASCADE,
    nome_competencia VARCHAR(100) NOT NULL,
    peso_exigido INTEGER CHECK (peso_exigido BETWEEN 1 AND 100)
);

CREATE TABLE submissoes_desafios (
    id SERIAL PRIMARY KEY,
    talento_id INTEGER REFERENCES talentos(id) ON DELETE CASCADE,
    desafio_id INTEGER REFERENCES desafios(id) ON DELETE CASCADE,
    url_entrega VARCHAR(255) NOT NULL,
    status VARCHAR(30) DEFAULT 'PENDENTE',
    data_submissao TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE solicitacoes_entrevista (
    id SERIAL PRIMARY KEY,
    vaga_id INTEGER REFERENCES vagas(id) ON DELETE CASCADE,
    talento_codigo VARCHAR(50) NOT NULL,
    recrutador_id INTEGER REFERENCES recrutadores(id) ON DELETE CASCADE,
    status VARCHAR(30) DEFAULT 'AGENDADA',
    data_solicitacao TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);-- =========================================================
-- Identidade e acesso (ADR 0004): uma credencial por usuário.
-- TALENTO nasce de cadastro público; RECRUTADOR só por convite do admin;
-- ADMIN só por bootstrap/script. Senha nunca em texto: só hash BCrypt.
-- =========================================================
CREATE TABLE IF NOT EXISTS usuarios (
    id SERIAL PRIMARY KEY,
    email VARCHAR(150) UNIQUE NOT NULL,
    senha_hash VARCHAR(100) NOT NULL,
    papel VARCHAR(20) NOT NULL,
    ativo BOOLEAN NOT NULL DEFAULT TRUE,
    pendente BOOLEAN NOT NULL DEFAULT FALSE,
    trocar_senha BOOLEAN NOT NULL DEFAULT FALSE,
    talento_id INTEGER REFERENCES talentos(id) ON DELETE CASCADE,
    recrutador_id INTEGER REFERENCES recrutadores(id) ON DELETE CASCADE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_usuarios_email ON usuarios (LOWER(email));
CREATE INDEX IF NOT EXISTS idx_usuarios_recrutador ON usuarios (recrutador_id);

COMMIT;
