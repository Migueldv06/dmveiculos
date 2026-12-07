CREATE DATABASE IF NOT EXISTS dmveiculos;
USE dmveiculos;

DROP TABLE IF EXISTS locacoes;
DROP TABLE IF EXISTS veiculos;
DROP TABLE IF EXISTS usuarios;

-- Tabela de Usuários com 3 níveis de acesso (ADMIN, LOCADOR, CLIENTE)
CREATE TABLE usuarios (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    senha VARCHAR(255) NOT NULL,
    perfil ENUM('ADMIN', 'LOCADOR', 'CLIENTE') NOT NULL,
    data_criacao TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Tabela de Veículos pertencentes a um Locador
CREATE TABLE veiculos (
    id INT AUTO_INCREMENT PRIMARY KEY,
    modelo VARCHAR(100) NOT NULL,
    marca VARCHAR(50) NOT NULL,
    categoria VARCHAR(50) NOT NULL, -- ex: SUV, Sedan, Hatch, Esportivo
    preco_diaria DECIMAL(10,2) NOT NULL,
    imagem_url VARCHAR(500) NOT NULL,
    disponivel BOOLEAN DEFAULT TRUE,
    locador_id INT NOT NULL,
    FOREIGN KEY (locador_id) REFERENCES usuarios(id) ON DELETE CASCADE
);

-- Tabela de Locações realizadas por Clientes
CREATE TABLE locacoes (
    id INT AUTO_INCREMENT PRIMARY KEY,
    veiculo_id INT NOT NULL,
    cliente_id INT NOT NULL,
    data_inicio DATE NOT NULL,
    data_fim DATE NOT NULL,
    valor_total DECIMAL(10,2) NOT NULL,
    status ENUM('PENDENTE', 'CONFIRMADA', 'CANCELADA', 'FINALIZADA') DEFAULT 'CONFIRMADA',
    FOREIGN KEY (veiculo_id) REFERENCES veiculos(id),
    FOREIGN KEY (cliente_id) REFERENCES usuarios(id)
);

-- Inserção de dados iniciais (Seed)
INSERT INTO usuarios (nome, email, senha, perfil) VALUES 
('Administrador Geral', 'admin@dmveiculos.com', 'admin123', 'ADMIN'),
('Locadora Central', 'locador@dmveiculos.com', 'locador123', 'LOCADOR'),
('João Cliente', 'cliente@gmail.com', 'cliente123', 'CLIENTE');

INSERT INTO veiculos (modelo, marca, categoria, preco_diaria, imagem_url, disponivel, locador_id) VALUES
('Corolla 2.0', 'Toyota', 'Sedan', 210.00, 'https://images.unsplash.com/photo-1621007947382-bb3c3994e3fb?w=800', TRUE, 2),
('Renegade Flex', 'Jeep', 'SUV', 250.00, 'https://images.unsplash.com/photo-1533473359331-0135ef1b58bf?w=800', TRUE, 2),
('Onix 1.0 Turbo', 'Chevrolet', 'Hatch', 130.00, 'https://images.unsplash.com/photo-1552519507-da3b142c6e3d?w=800', TRUE, 2);