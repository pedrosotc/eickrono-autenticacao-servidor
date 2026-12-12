-- Ponte idempotente entre o histórico legado (até V43) e o histórico compacto (até V13).
-- Também repara ambientes compactos onde a V1 recebeu baseline e V5/V6 atingiram o schema canônico.

CREATE TABLE IF NOT EXISTS autenticacao.pendencias_integracao_produto (
    id uuid PRIMARY KEY,
    cliente_ecossistema_id bigint NOT NULL
        REFERENCES catalogo.clientes_ecossistema (id),
    tipo_operacao varchar(64) NOT NULL,
    uri_endpoint varchar(512) NOT NULL,
    metodo_http varchar(16) NOT NULL,
    payload_json jsonb NOT NULL,
    idempotency_key varchar(255) NOT NULL,
    versao_contrato varchar(32) NOT NULL,
    cadastro_id uuid,
    pessoa_id_central bigint,
    perfil_sistema_id uuid,
    identificador_publico_sistema varchar(255),
    status_pendencia varchar(32) NOT NULL,
    tentativas_realizadas integer NOT NULL DEFAULT 0,
    ultima_tentativa_em timestamptz,
    proxima_tentativa_em timestamptz NOT NULL,
    codigo_ultimo_erro varchar(128),
    mensagem_ultimo_erro varchar(2000),
    processando_por_instancia varchar(255),
    processando_desde timestamptz,
    criado_em timestamptz NOT NULL,
    atualizado_em timestamptz NOT NULL,
    CONSTRAINT uq_pendencia_integracao_produto_idempotency
        UNIQUE (cliente_ecossistema_id, idempotency_key),
    CONSTRAINT ck_pendencia_integracao_produto_metodo_http
        CHECK (metodo_http IN ('POST', 'PUT', 'PATCH', 'DELETE'))
);

CREATE INDEX IF NOT EXISTS idx_pendencias_integracao_produto_status_proxima
    ON autenticacao.pendencias_integracao_produto (status_pendencia, proxima_tentativa_em);

CREATE INDEX IF NOT EXISTS idx_pendencias_integracao_produto_cliente
    ON autenticacao.pendencias_integracao_produto (cliente_ecossistema_id);

CREATE INDEX IF NOT EXISTS idx_pendencias_integracao_produto_cadastro
    ON autenticacao.pendencias_integracao_produto (cadastro_id);

CREATE TABLE IF NOT EXISTS autenticacao.parametros_scheduler_integracao_produto (
    id smallint PRIMARY KEY DEFAULT 1,
    habilitado boolean NOT NULL DEFAULT true,
    tempo_entre_tentativas_segundos integer NOT NULL,
    quantidade_maxima_tentativas integer NOT NULL,
    quantidade_maxima_itens_por_ciclo integer NOT NULL,
    timeout_sondagem_millis integer NOT NULL,
    timeout_entrega_millis integer NOT NULL,
    criado_em timestamptz NOT NULL,
    atualizado_em timestamptz NOT NULL,
    CONSTRAINT ck_parametros_scheduler_integracao_produto_singleton
        CHECK (id = 1)
);

INSERT INTO autenticacao.parametros_scheduler_integracao_produto (
    id,
    habilitado,
    tempo_entre_tentativas_segundos,
    quantidade_maxima_tentativas,
    quantidade_maxima_itens_por_ciclo,
    timeout_sondagem_millis,
    timeout_entrega_millis,
    criado_em,
    atualizado_em
) VALUES (
    1,
    true,
    300,
    10,
    50,
    3000,
    10000,
    NOW(),
    NOW()
)
ON CONFLICT (id) DO NOTHING;

CREATE TABLE IF NOT EXISTS autenticacao.controles_integracao_produto (
    id bigserial PRIMARY KEY,
    cliente_ecossistema_id bigint NOT NULL
        REFERENCES catalogo.clientes_ecossistema (id),
    escritas_internas_habilitadas boolean NOT NULL DEFAULT true,
    produto_em_manutencao boolean NOT NULL DEFAULT false,
    inicio_manutencao timestamptz,
    fim_manutencao timestamptz,
    motivo_manutencao varchar(512),
    tempo_entre_tentativas_segundos_override integer,
    quantidade_maxima_tentativas_override integer,
    timeout_sondagem_millis_override integer,
    timeout_entrega_millis_override integer,
    criado_em timestamptz NOT NULL,
    atualizado_em timestamptz NOT NULL,
    CONSTRAINT uq_controles_integracao_produto_cliente
        UNIQUE (cliente_ecossistema_id)
);

INSERT INTO autenticacao.controles_integracao_produto (
    cliente_ecossistema_id,
    escritas_internas_habilitadas,
    produto_em_manutencao,
    inicio_manutencao,
    fim_manutencao,
    motivo_manutencao,
    tempo_entre_tentativas_segundos_override,
    quantidade_maxima_tentativas_override,
    timeout_sondagem_millis_override,
    timeout_entrega_millis_override,
    criado_em,
    atualizado_em
)
SELECT
    c.id,
    true,
    false,
    NULL,
    NULL,
    NULL,
    NULL,
    NULL,
    NULL,
    NULL,
    NOW(),
    NOW()
FROM catalogo.clientes_ecossistema c
WHERE c.ativo = true
ON CONFLICT (cliente_ecossistema_id) DO NOTHING;

CREATE TABLE IF NOT EXISTS ${schemaLegado}.vinculos_organizacionais (
    id BIGSERIAL PRIMARY KEY,
    cadastro_id UUID NOT NULL UNIQUE,
    pessoa_id_perfil BIGINT NOT NULL,
    usuario_id_perfil VARCHAR(64) NOT NULL,
    organizacao_id VARCHAR(128) NOT NULL,
    nome_organizacao VARCHAR(255) NOT NULL,
    convite_codigo VARCHAR(128) NOT NULL,
    email_convidado VARCHAR(255),
    exige_conta_separada BOOLEAN NOT NULL DEFAULT TRUE,
    criado_em TIMESTAMP WITH TIME ZONE NOT NULL,
    atualizado_em TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE UNIQUE INDEX IF NOT EXISTS uk_vinculos_organizacionais_org_usuario
    ON ${schemaLegado}.vinculos_organizacionais (organizacao_id, usuario_id_perfil);

DO $$
DECLARE
    tabela TEXT;
    sequencia TEXT;
BEGIN
    FOREACH tabela IN ARRAY ARRAY[
        'auditoria_eventos_identidade',
        'perfis_identidade',
        'pessoas_formas_acesso',
        'pessoas_identidade'
    ] LOOP
        IF EXISTS (
            SELECT 1 FROM information_schema.columns
            WHERE table_schema = '${schemaLegado}'
              AND table_name = tabela
              AND column_name = 'id'
              AND data_type <> 'bigint'
        ) THEN
            EXECUTE format(
                'ALTER TABLE %I.%I ALTER COLUMN id TYPE BIGINT',
                '${schemaLegado}',
                tabela
            );
        END IF;

        sequencia := pg_get_serial_sequence(format('%I.%I', '${schemaLegado}', tabela), 'id');
        IF sequencia IS NOT NULL THEN
            EXECUTE format('ALTER SEQUENCE %s AS BIGINT', sequencia::regclass);
        END IF;
    END LOOP;
END $$;

DO $$
BEGIN
    IF '${schemaLegado}' <> 'autenticacao'
       AND to_regclass('autenticacao.vinculos_organizacionais') IS NOT NULL THEN
        EXECUTE 'INSERT INTO ${schemaLegado}.vinculos_organizacionais (
                     cadastro_id, pessoa_id_perfil, usuario_id_perfil,
                     organizacao_id, nome_organizacao, convite_codigo, email_convidado,
                     exige_conta_separada, criado_em, atualizado_em
                 )
                 SELECT cadastro_id, pessoa_id_perfil, usuario_id_perfil,
                        organizacao_id, nome_organizacao, convite_codigo, email_convidado,
                        exige_conta_separada, criado_em, atualizado_em
                 FROM autenticacao.vinculos_organizacionais
                 ON CONFLICT (cadastro_id) DO NOTHING';
    END IF;
END $$;

ALTER TABLE ${schemaLegado}.cadastros_conta
    ADD COLUMN IF NOT EXISTS protocolo_suporte VARCHAR(40);

UPDATE ${schemaLegado}.cadastros_conta
SET protocolo_suporte = 'CAD-' || UPPER(
        SUBSTRING(MD5(cadastro_id::TEXT), 1, 8) || '-' ||
        SUBSTRING(MD5(cadastro_id::TEXT), 9, 4) || '-' ||
        SUBSTRING(MD5(cadastro_id::TEXT), 13, 4) || '-' ||
        SUBSTRING(MD5(cadastro_id::TEXT), 17, 4) || '-' ||
        SUBSTRING(MD5(cadastro_id::TEXT), 21, 12)
    )
WHERE protocolo_suporte IS NULL;

ALTER TABLE ${schemaLegado}.cadastros_conta
    ALTER COLUMN protocolo_suporte SET NOT NULL;

CREATE UNIQUE INDEX IF NOT EXISTS uk_cadastros_conta_protocolo_suporte
    ON ${schemaLegado}.cadastros_conta (protocolo_suporte);

ALTER TABLE ${schemaLegado}.recuperacoes_senha
    ADD COLUMN IF NOT EXISTS protocolo_suporte VARCHAR(40);

UPDATE ${schemaLegado}.recuperacoes_senha
SET protocolo_suporte = 'REC-' || UPPER(
        SUBSTRING(MD5(fluxo_id::TEXT), 1, 8) || '-' ||
        SUBSTRING(MD5(fluxo_id::TEXT), 9, 4) || '-' ||
        SUBSTRING(MD5(fluxo_id::TEXT), 13, 4) || '-' ||
        SUBSTRING(MD5(fluxo_id::TEXT), 17, 4) || '-' ||
        SUBSTRING(MD5(fluxo_id::TEXT), 21, 12)
    )
WHERE protocolo_suporte IS NULL;

ALTER TABLE ${schemaLegado}.recuperacoes_senha
    ALTER COLUMN protocolo_suporte SET NOT NULL;

CREATE UNIQUE INDEX IF NOT EXISTS uk_recuperacoes_senha_protocolo_suporte
    ON ${schemaLegado}.recuperacoes_senha (protocolo_suporte);

-- A trilha compacta antiga adicionou estas colunas às tabelas canônicas, mas seus INSERTs não as preenchem.
DO $$
BEGIN
    IF EXISTS (
        SELECT 1 FROM information_schema.columns
        WHERE table_schema = 'autenticacao'
          AND table_name = 'cadastros_conta'
          AND column_name = 'protocolo_suporte'
    ) THEN
        ALTER TABLE autenticacao.cadastros_conta
            ALTER COLUMN protocolo_suporte DROP NOT NULL;
    END IF;

    IF EXISTS (
        SELECT 1 FROM information_schema.columns
        WHERE table_schema = 'autenticacao'
          AND table_name = 'recuperacoes_senha'
          AND column_name = 'protocolo_suporte'
    ) THEN
        ALTER TABLE autenticacao.recuperacoes_senha
            ALTER COLUMN protocolo_suporte DROP NOT NULL;
    END IF;
END $$;
