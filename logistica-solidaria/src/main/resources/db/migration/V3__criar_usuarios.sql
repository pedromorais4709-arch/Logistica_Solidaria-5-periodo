CREATE TABLE usuarios (
    id BIGSERIAL PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    telefone VARCHAR(20) NOT NULL,
    email VARCHAR(150) NOT NULL,
    tipo VARCHAR(30) NOT NULL,
    senha_hash VARCHAR(100) NOT NULL,
    data_cadastro TIMESTAMP NOT NULL,
    CONSTRAINT uk_usuarios_email UNIQUE (email)
);
