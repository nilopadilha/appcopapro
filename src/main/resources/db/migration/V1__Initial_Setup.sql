CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

CREATE TABLE usuarios (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    nome VARCHAR(255) NOT NULL,
    email VARCHAR(255) UNIQUE NOT NULL,
    senha VARCHAR(255) NOT NULL,
    saldo_moedas DECIMAL(10, 2) DEFAULT 0.0,
    criado_em TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE selecoes (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    nome VARCHAR(100) NOT NULL,
    codigo VARCHAR(3) UNIQUE NOT NULL,
    grupo VARCHAR(1) NOT NULL
);

CREATE TABLE jogadores_cards (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    selecao_id UUID NOT NULL,
    nome VARCHAR(255) NOT NULL,
    codigo_visual VARCHAR(10) NOT NULL, -- Ex: BRA14
    tipo_card VARCHAR(50) NOT NULL, -- REGULAR, DESTAQUE, REVELACAO
    esta_ativo BOOLEAN NOT NULL DEFAULT true,
    imagem_url VARCHAR(1024),
    criado_em TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_jogador_selecao FOREIGN KEY (selecao_id) REFERENCES selecoes(id)
);

CREATE TABLE pacotes_comprados (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    usuario_id UUID NOT NULL,
    metodo_pagamento VARCHAR(50) NOT NULL, -- PIX, CREDIT_CARD, DEBIT_CARD
    quantidade_pacotes INT NOT NULL,
    valor_total DECIMAL(10,2) NOT NULL,
    criado_em TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_pacote_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios(id)
);

CREATE TABLE usuarios_albuns (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    usuario_id UUID NOT NULL,
    jogador_card_id UUID NOT NULL,
    status VARCHAR(50) NOT NULL, -- COLADA, REPETIDA, HISTORICA
    quantidade INT DEFAULT 1,
    adquirido_em TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_album_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios(id),
    CONSTRAINT fk_album_card FOREIGN KEY (jogador_card_id) REFERENCES jogadores_cards(id),
    CONSTRAINT uk_usuario_card_status UNIQUE (usuario_id, jogador_card_id, status)
);

CREATE TABLE propostas_troca (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    usuario_proponente_id UUID NOT NULL,
    usuario_recebedor_id UUID, -- Pode ser null se for uma proposta pública no início
    status VARCHAR(50) NOT NULL, -- PENDENTE, ACEITA, RECUSADA, CANCELADA
    criado_em TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    atualizado_em TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_proposta_proponente FOREIGN KEY (usuario_proponente_id) REFERENCES usuarios(id),
    CONSTRAINT fk_proposta_recebedor FOREIGN KEY (usuario_recebedor_id) REFERENCES usuarios(id)
);

CREATE TABLE itens_proposta_troca (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    proposta_troca_id UUID NOT NULL,
    jogador_card_id UUID NOT NULL,
    direcao VARCHAR(20) NOT NULL, -- OFERECIDA, SOLICITADA
    CONSTRAINT fk_item_proposta FOREIGN KEY (proposta_troca_id) REFERENCES propostas_troca(id),
    CONSTRAINT fk_item_card FOREIGN KEY (jogador_card_id) REFERENCES jogadores_cards(id)
);
