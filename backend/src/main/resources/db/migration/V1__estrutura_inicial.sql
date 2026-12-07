CREATE TABLE organizacao (id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY, nome varchar(120) NOT NULL);
CREATE TABLE usuario (
 id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY, organizacao_id bigint NOT NULL REFERENCES organizacao(id),
 nome varchar(120) NOT NULL, email varchar(254) NOT NULL UNIQUE, senha_hash varchar(255) NOT NULL,
 perfil varchar(30) NOT NULL CHECK (perfil IN ('CUIDADOR','CUIDADOR_RESPONSAVEL','CONTRATANTE')),
 cor char(7) CHECK (cor ~ '^#[0-9A-Fa-f]{6}$'), ativo boolean NOT NULL DEFAULT true,
 UNIQUE (organizacao_id,id)
);
CREATE TABLE escala (
 id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY, organizacao_id bigint NOT NULL REFERENCES organizacao(id),
 mes date NOT NULL CHECK (EXTRACT(DAY FROM mes)=1), publicada boolean NOT NULL DEFAULT false,
 UNIQUE (organizacao_id,mes), UNIQUE(organizacao_id,id)
);
CREATE TABLE plantao (
 id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY, organizacao_id bigint NOT NULL,
 escala_id bigint NOT NULL, cuidador_id bigint NOT NULL, inicio timestamptz NOT NULL, fim timestamptz NOT NULL,
 situacao varchar(30) NOT NULL CHECK (situacao IN ('PENDENTE','CONFIRMADO','RECUSADO')),
 motivo_recusa varchar(500), versao bigint NOT NULL DEFAULT 0,
 CHECK(fim > inicio), CHECK(situacao <> 'RECUSADO' OR (motivo_recusa IS NOT NULL AND length(trim(motivo_recusa)) > 0)),
 FOREIGN KEY(organizacao_id,escala_id) REFERENCES escala(organizacao_id,id),
 FOREIGN KEY(organizacao_id,cuidador_id) REFERENCES usuario(organizacao_id,id),
 UNIQUE(organizacao_id,id)
);
CREATE INDEX idx_plantao_escala ON plantao(organizacao_id,escala_id,inicio);
CREATE TABLE evento_auditoria (
 id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY, organizacao_id bigint NOT NULL,
 autor_id bigint NOT NULL, escala_id bigint NOT NULL, plantao_id bigint,
 instante timestamptz NOT NULL DEFAULT now(), tipo varchar(40) NOT NULL,
 anterior jsonb, novo jsonb NOT NULL,
 FOREIGN KEY(organizacao_id,autor_id) REFERENCES usuario(organizacao_id,id),
 FOREIGN KEY(organizacao_id,escala_id) REFERENCES escala(organizacao_id,id),
 FOREIGN KEY(organizacao_id,plantao_id) REFERENCES plantao(organizacao_id,id)
);
CREATE FUNCTION impedir_mutacao_auditoria() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN RAISE EXCEPTION 'Histórico de auditoria é imutável'; END;
$$;
CREATE TRIGGER auditoria_imutavel BEFORE UPDATE OR DELETE ON evento_auditoria
FOR EACH ROW EXECUTE FUNCTION impedir_mutacao_auditoria();
