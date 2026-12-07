Aqui estão os SQLS utilizados para criar o banco de dados

0) O banco precisa estar criado antes de tudo então crie primeiro o banco.
CREATE DATABASE canilsystem;


1) Schemas organizados por área do negócio
CREATE SCHEMA IF NOT EXISTS acesso;     -- autenticação do sistema
CREATE SCHEMA IF NOT EXISTS vendas;     -- clientes, cachorros e vendas
CREATE SCHEMA IF NOT EXISTS logistica;  -- entregas e ocorrências
CREATE SCHEMA IF NOT EXISTS compras;    -- fornecedores e despesas
CREATE SCHEMA IF NOT EXISTS estoque;    -- insumos e movimentações

-- ---------------------- ACESSO ----------------------
CREATE TABLE acesso.usuario (
    id_usuario SERIAL PRIMARY KEY,
    login VARCHAR(30) NOT NULL UNIQUE,
    senha_hash VARCHAR(255) NOT NULL
);

-- ---------------------- VENDAS ----------------------
CREATE TABLE vendas.cliente (
    id_cliente SERIAL PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    cpf CHAR(11) NOT NULL UNIQUE,
    telefone VARCHAR(15) NOT NULL,
    cep CHAR(8) NOT NULL,
    logradouro VARCHAR(100) NOT NULL,
    numero VARCHAR(10) NOT NULL,
    complemento VARCHAR(50),
    bairro VARCHAR(60) NOT NULL,
    cidade VARCHAR(60) NOT NULL,
    uf CHAR(2) NOT NULL
);

CREATE TABLE vendas.cachorro (
    id_cachorro SERIAL PRIMARY KEY,
    nome VARCHAR(50),
    raca VARCHAR(50) NOT NULL,
    data_nascimento DATE NOT NULL,
    linhagem_pedigree VARCHAR(100),
    custo_aquisicao NUMERIC(10,2),
    status VARCHAR(20) NOT NULL DEFAULT 'disponivel',
    CONSTRAINT ck_cachorro_status CHECK (status IN ('disponivel', 'vendido', 'em_treinamento'))
);

CREATE TABLE vendas.venda (
    id_venda SERIAL PRIMARY KEY,
    id_cliente INTEGER NOT NULL,
    data_venda DATE NOT NULL DEFAULT CURRENT_DATE,
    valor_total NUMERIC(10,2) NOT NULL,
    forma_pagamento VARCHAR(20) NOT NULL,
    CONSTRAINT fk_venda_cliente FOREIGN KEY (id_cliente) REFERENCES vendas.cliente (id_cliente)
);

-- ---------------------- LOGÍSTICA (entrega) ----------------------
CREATE TABLE logistica.entrega (
    id_entrega SERIAL PRIMARY KEY,
    id_venda INTEGER NOT NULL,
    endereco_entrega VARCHAR(250) NOT NULL,
    data_entrega DATE NOT NULL,
    custo_transporte NUMERIC(10,2) DEFAULT 0,
    status VARCHAR(15) NOT NULL DEFAULT 'pendente',
    CONSTRAINT fk_entrega_venda FOREIGN KEY (id_venda) REFERENCES vendas.venda (id_venda),
    CONSTRAINT ck_entrega_status CHECK (status IN ('pendente', 'em_rota', 'entregue'))
);

-- ---------------------- VENDAS (itens) ----------------------
CREATE TABLE vendas.item_venda (
    id_item_venda SERIAL PRIMARY KEY,
    id_venda INTEGER NOT NULL,
    tipo_item VARCHAR(10) NOT NULL,
    id_cachorro INTEGER UNIQUE,
    id_entrega INTEGER UNIQUE,
    valor_unitario NUMERIC(10,2) NOT NULL,
    CONSTRAINT fk_item_venda_venda FOREIGN KEY (id_venda) REFERENCES vendas.venda (id_venda),
    CONSTRAINT fk_item_venda_cachorro FOREIGN KEY (id_cachorro) REFERENCES vendas.cachorro (id_cachorro),
    CONSTRAINT fk_item_venda_entrega FOREIGN KEY (id_entrega) REFERENCES logistica.entrega (id_entrega),
    CONSTRAINT ck_item_venda_tipo CHECK (
        (tipo_item = 'cachorro' AND id_cachorro IS NOT NULL AND id_entrega IS NULL)
        OR
        (tipo_item = 'entrega' AND id_entrega IS NOT NULL AND id_cachorro IS NULL)
    )
);

-- ---------------------- COMPRAS ----------------------
CREATE TABLE compras.fornecedor (
    id_fornecedor SERIAL PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    telefone VARCHAR(15),
    email VARCHAR(100),
    tipo_fornecido VARCHAR(100) NOT NULL,
    CONSTRAINT ck_fornecedor_contato CHECK (telefone IS NOT NULL OR email IS NOT NULL)
);

CREATE TABLE compras.compra (
    id_compra SERIAL PRIMARY KEY,
    id_fornecedor INTEGER NOT NULL,
    categoria VARCHAR(30) NOT NULL,
    descricao VARCHAR(200),
    valor NUMERIC(10,2) NOT NULL,
    data_compra DATE NOT NULL DEFAULT CURRENT_DATE,
    CONSTRAINT fk_compra_fornecedor FOREIGN KEY (id_fornecedor) REFERENCES compras.fornecedor (id_fornecedor),
    CONSTRAINT ck_compra_categoria CHECK (categoria IN ('veterinario', 'racao_estoque', 'compra_cachorro', 'combustivel'))
);

-- ---------------------- ESTOQUE ----------------------
CREATE TABLE estoque.insumo (
    id_insumo SERIAL PRIMARY KEY,
    nome VARCHAR(80) NOT NULL,
    tipo VARCHAR(20) NOT NULL,
    unidade_medida VARCHAR(10) NOT NULL,
    quantidade_atual NUMERIC(10,2) NOT NULL DEFAULT 0,
    quantidade_minima NUMERIC(10,2) NOT NULL,
    CONSTRAINT ck_insumo_tipo CHECK (tipo IN ('racao', 'medicamento', 'limpeza')),
    CONSTRAINT ck_insumo_quantidade CHECK (quantidade_atual >= 0)
);

CREATE TABLE estoque.movimentacao_estoque (
    id_movimentacao SERIAL PRIMARY KEY,
    id_insumo INTEGER NOT NULL,
    id_compra INTEGER,
    tipo VARCHAR(7) NOT NULL,
    quantidade NUMERIC(10,2) NOT NULL,
    data_movimentacao TIMESTAMP NOT NULL DEFAULT NOW(),
    CONSTRAINT fk_mov_insumo FOREIGN KEY (id_insumo) REFERENCES estoque.insumo (id_insumo),
    CONSTRAINT fk_mov_compra FOREIGN KEY (id_compra) REFERENCES compras.compra (id_compra),
    CONSTRAINT ck_mov_tipo CHECK (tipo IN ('entrada', 'saida')),
    CONSTRAINT ck_mov_quantidade CHECK (quantidade > 0)
);

-- ---------------------- LOGÍSTICA (ocorrências) ----------------------
CREATE TABLE logistica.ocorrencia (
    id_ocorrencia SERIAL PRIMARY KEY,
    id_venda INTEGER,
    id_compra INTEGER,
    id_entrega INTEGER,
    descricao TEXT NOT NULL,
    data_ocorrencia TIMESTAMP NOT NULL DEFAULT NOW(),
    CONSTRAINT fk_ocorrencia_venda FOREIGN KEY (id_venda) REFERENCES vendas.venda (id_venda),
    CONSTRAINT fk_ocorrencia_compra FOREIGN KEY (id_compra) REFERENCES compras.compra (id_compra),
    CONSTRAINT fk_ocorrencia_entrega FOREIGN KEY (id_entrega) REFERENCES logistica.entrega (id_entrega),
    CONSTRAINT ck_ocorrencia_origem CHECK (
        id_venda IS NOT NULL OR id_compra IS NOT NULL OR id_entrega IS NOT NULL
    )
);


-- =====================================================
-- USUÁRIO DE ACESSO AO SISTEMA
-- Login: admin     Senha: admin123
-- A senha é guardada como hash SHA-256 em hexadecimal,
-- que é como o sistema (UsuarioDAO) confere o login.
-- =====================================================
INSERT INTO acesso.usuario (login, senha_hash)
VALUES ('admin', encode(sha256('admin123'::bytea), 'hex'));


