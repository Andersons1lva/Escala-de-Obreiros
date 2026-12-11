-- =====================================================================
-- SCRIPT DE SCHEMA COMPLETO E UNIFICADO DO BANCO DE DADOS - GESOB
-- =====================================================================
-- Instruções: Em um novo projeto Supabase, basta colar todo este script
-- no SQL Editor e clicar em RUN. O banco inteiro será configurado em 3s!
-- =====================================================================

-- 1. TABELA DE IGREJAS (Multi-Tenancy)
CREATE TABLE IF NOT EXISTS igrejas (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    nome TEXT NOT NULL,
    codigo_licenca TEXT UNIQUE NOT NULL,
    codigo_convite_obreiro TEXT UNIQUE NOT NULL,
    status_assinatura TEXT DEFAULT 'ATIVO',
    data_vencimento DATE,
    created_at TIMESTAMPTZ DEFAULT now()
);

-- 2. TABELA DE USUÁRIOS (Gestores e Obreiros)
CREATE TABLE IF NOT EXISTS usuarios (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    nome TEXT NOT NULL,
    email TEXT UNIQUE NOT NULL,
    password TEXT NOT NULL,
    role TEXT NOT NULL DEFAULT 'OBREIRO', -- 'GESTOR' ou 'OBREIRO'
    igreja_id UUID REFERENCES igrejas(id) ON DELETE CASCADE,
    created_at TIMESTAMPTZ DEFAULT now()
);

-- 3. TABELA DE ESCALAS (Cultos / Eventos)
CREATE TABLE IF NOT EXISTS escalas (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    data DATE NOT NULL,
    horario TEXT NOT NULL DEFAULT '19:00',
    titulo TEXT NOT NULL,
    local TEXT DEFAULT 'Templo Principal',
    igreja_id UUID REFERENCES igrejas(id) ON DELETE CASCADE,
    created_at TIMESTAMPTZ DEFAULT now()
);

-- 4. TABELA DE ITENS DE ESCALA (Funções e Designação de Obreiros)
CREATE TABLE IF NOT EXISTS itens_escala (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    escala_id UUID REFERENCES escalas(id) ON DELETE CASCADE,
    nome_funcao TEXT NOT NULL,
    usuario_id UUID REFERENCES usuarios(id) ON DELETE SET NULL,
    status_presenca TEXT NOT NULL DEFAULT 'PENDENTE', -- 'PENDENTE', 'CONFIRMADO', 'IMPEDIDO'
    created_at TIMESTAMPTZ DEFAULT now()
);

-- 5. TABELA DE NOTIFICAÇÕES (Central de Avisos)
CREATE TABLE IF NOT EXISTS notificacoes (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    igreja_id UUID REFERENCES igrejas(id) ON DELETE CASCADE,
    usuario_id_destino UUID REFERENCES usuarios(id) ON DELETE CASCADE,
    role_destino TEXT DEFAULT 'GESTOR', -- 'GESTOR' ou 'OBREIRO'
    titulo TEXT NOT NULL,
    mensagem TEXT NOT NULL,
    tipo TEXT NOT NULL DEFAULT 'INFO', -- 'CONFIRMACAO', 'IMPEDIMENTO', 'NOVA_ESCALA'
    lida BOOLEAN NOT NULL DEFAULT false,
    created_at TIMESTAMPTZ DEFAULT now()
);

-- =====================================================================
-- 🔐 HABILITAÇÃO E POLÍTICAS DE SEGURANÇA (RLS - ROW LEVEL SECURITY)
-- =====================================================================

ALTER TABLE igrejas ENABLE ROW LEVEL SECURITY;
ALTER TABLE usuarios ENABLE ROW LEVEL SECURITY;
ALTER TABLE escalas ENABLE ROW LEVEL SECURITY;
ALTER TABLE itens_escala ENABLE ROW LEVEL SECURITY;
ALTER TABLE notificacoes ENABLE ROW LEVEL SECURITY;

-- Políticas de Acesso Total Permissivo para o App GESOB
CREATE POLICY "Permitir tudo em igrejas" ON igrejas FOR ALL USING (true) WITH CHECK (true);
CREATE POLICY "Permitir tudo em usuarios" ON usuarios FOR ALL USING (true) WITH CHECK (true);
CREATE POLICY "Permitir tudo em escalas" ON escalas FOR ALL USING (true) WITH CHECK (true);
CREATE POLICY "Permitir tudo em itens_escala" ON itens_escala FOR ALL USING (true) WITH CHECK (true);
CREATE POLICY "Permitir tudo em notificacoes" ON notificacoes FOR ALL USING (true) WITH CHECK (true);

-- =====================================================================
-- 🚀 ÍNDICES DE ALTA PERFORMANCE (PostgreSQL Database Indexing)
-- =====================================================================

CREATE INDEX IF NOT EXISTS idx_escalas_igreja_id ON escalas(igreja_id);
CREATE INDEX IF NOT EXISTS idx_escalas_data ON escalas(data);
CREATE INDEX IF NOT EXISTS idx_itens_escala_escala_id ON itens_escala(escala_id);
CREATE INDEX IF NOT EXISTS idx_itens_escala_usuario_id ON itens_escala(usuario_id);
CREATE INDEX IF NOT EXISTS idx_notificacoes_igreja_id ON notificacoes(igreja_id);
