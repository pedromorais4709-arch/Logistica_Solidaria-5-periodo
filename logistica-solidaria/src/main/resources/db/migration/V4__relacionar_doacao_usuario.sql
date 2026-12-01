-- Cada doação passa a pertencer ao usuário (doador) que a cadastrou.
-- A coluna é opcional para não quebrar doações antigas, criadas antes do login existir.
ALTER TABLE doacoes ADD COLUMN usuario_id BIGINT;

ALTER TABLE doacoes
    ADD CONSTRAINT fk_doacoes_usuario
    FOREIGN KEY (usuario_id) REFERENCES usuarios (id);

CREATE INDEX idx_doacoes_usuario ON doacoes (usuario_id);

-- Endereço (opcional) editável na tela de perfil
ALTER TABLE usuarios ADD COLUMN endereco VARCHAR(150);
