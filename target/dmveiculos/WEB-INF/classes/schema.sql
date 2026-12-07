-- Estrutura usada pela aplicação (executada automaticamente na inicialização).
-- Para criar manualmente, use o arquivo schema.sql da raiz do projeto.

CREATE TABLE IF NOT EXISTS usuarios (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    nome          VARCHAR(100) NOT NULL,
    email         VARCHAR(100) NOT NULL UNIQUE,
    senha         VARCHAR(255) NOT NULL,
    cpf           VARCHAR(18),
    telefone      VARCHAR(20),
    perfil        ENUM('ADMIN','LOCADOR','CLIENTE') NOT NULL,
    data_criacao  TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS veiculos (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    locador_id    INT NOT NULL,
    marca         VARCHAR(50)  NOT NULL,
    modelo        VARCHAR(100) NOT NULL,
    ano           INT NOT NULL,
    categoria     VARCHAR(30)  NOT NULL,
    cambio        VARCHAR(20)  NOT NULL,
    combustivel   VARCHAR(20)  NOT NULL,
    lugares       INT NOT NULL DEFAULT 5,
    placa         VARCHAR(10),
    preco_diaria  DECIMAL(10,2) NOT NULL,
    descricao     TEXT,
    imagem_url    VARCHAR(500),
    imagem        LONGBLOB,
    imagem_tipo   VARCHAR(50),
    ativo         BOOLEAN NOT NULL DEFAULT TRUE,
    data_criacao  TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_veiculo_locador FOREIGN KEY (locador_id) REFERENCES usuarios(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS locacoes (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    veiculo_id    INT NOT NULL,
    cliente_id    INT NOT NULL,
    data_inicio   DATE NOT NULL,
    data_fim      DATE NOT NULL,
    valor_total   DECIMAL(10,2) NOT NULL,
    status        ENUM('CONFIRMADA','CANCELADA','FINALIZADA') NOT NULL DEFAULT 'CONFIRMADA',
    data_criacao  TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_locacao_veiculo FOREIGN KEY (veiculo_id) REFERENCES veiculos(id) ON DELETE CASCADE,
    CONSTRAINT fk_locacao_cliente FOREIGN KEY (cliente_id) REFERENCES usuarios(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
