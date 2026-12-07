-- Script de criação do banco de dados para Locadora de Veículos (com Imagens)
CREATE DATABASE IF NOT EXISTS dmveiculos;
USE dmveiculos;

-- 1. Tabela de Marcas
CREATE TABLE IF NOT EXISTS marcas (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(50) UNIQUE NOT NULL,
    nacionalidade VARCHAR(50) NOT NULL
);

-- 2. Tabela de Locadores (Atendentes/Proprietários)
CREATE TABLE IF NOT EXISTS locador (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    login VARCHAR(50) UNIQUE NOT NULL,
    senha VARCHAR(255) NOT NULL,
    telefone VARCHAR(20) NOT NULL
);

-- 3. Tabela de Veículos (associado à marca e ao locador)
CREATE TABLE IF NOT EXISTS veiculos (
    id INT AUTO_INCREMENT PRIMARY KEY,
    modelo VARCHAR(100) NOT NULL,
    marca INT NOT NULL,
    locador_id INT NOT NULL,
    placa VARCHAR(10) UNIQUE NOT NULL,
    ano INT NOT NULL,
    cambio ENUM('Manual', 'Automático') NOT NULL,
    cor VARCHAR(30) NOT NULL,
    valor_diaria DECIMAL(10,2) NOT NULL,
    status VARCHAR(20) DEFAULT 'DISPONIVEL',
    FOREIGN KEY (marca) REFERENCES marcas(id),
    FOREIGN KEY (locador_id) REFERENCES locador(id)
);

-- 4. Tabela de Imagens dos Veículos (Suporta múltiplas fotos por veículo)
CREATE TABLE IF NOT EXISTS veiculo_imagens (
    id INT AUTO_INCREMENT PRIMARY KEY,
    veiculo_id INT NOT NULL,
    caminho_imagem VARCHAR(255) NOT NULL,
    is_principal BOOLEAN DEFAULT FALSE,
    FOREIGN KEY (veiculo_id) REFERENCES veiculos(id) ON DELETE CASCADE
);

-- 5. Tabela de Administradores
CREATE TABLE IF NOT EXISTS admin (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    login VARCHAR(50) UNIQUE NOT NULL,
    senha VARCHAR(255) NOT NULL
);

-- 6. Tabela de Clientes
CREATE TABLE IF NOT EXISTS clientes (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    cpf VARCHAR(14) UNIQUE NOT NULL,
    cnh VARCHAR(20) UNIQUE NOT NULL,
    login VARCHAR(50) UNIQUE NOT NULL,
    senha VARCHAR(255) NOT NULL,
    telefone VARCHAR(20) NOT NULL
);

-- ==========================================
-- Dados de Exemplo para Teste Inicial
-- ==========================================

-- Inserindo Marcas
INSERT INTO marcas (nome, nacionalidade) VALUES
('Honda', 'Japonesa'),
('Toyota', 'Japonesa');

-- Inserindo Locadores
INSERT INTO locador (nome, login, senha, telefone) VALUES
('Carlos Oliveira', 'carlos.locador', 'senha123', '(11) 91111-2222'),
('Ana Souza', 'ana.locador', 'senha123', '(11) 93333-4444');

-- Inserindo Veículos
INSERT INTO veiculos (modelo, marca, locador_id, placa, ano, cambio, cor, valor_diaria, status) VALUES
('Civic', 1, 1, 'ABC-1234', 2022, 'Automático', 'Preto', 180.00, 'DISPONIVEL'),
('Corolla', 2, 2, 'XYZ-5678', 2023, 'Automático', 'Prata', 200.00, 'DISPONIVEL');

-- Inserindo Imagens para os Veículos de Teste
INSERT INTO veiculo_imagens (veiculo_id, caminho_imagem, is_principal) VALUES
(1, 'uploads/civic_frente.jpg', TRUE),
(1, 'uploads/civic_traseira.jpg', FALSE),
(2, 'uploads/corolla_frente.jpg', TRUE);

-- Inserindo Clientes
INSERT INTO clientes (nome, cpf, cnh, login, senha, telefone) VALUES
('Eduardo Silva', '111.222.333-44', '12345678900', 'eduardo.silva', 'senha123', '(11) 98888-7777'),
('Miguel Oliveira', '555.666.777-88', '09876543211', 'miguel.oliveira', 'senha123', '(11) 97777-6666');