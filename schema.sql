-- Script de criação do banco de dados para Locadora de Veículos
CREATE DATABASE IF NOT EXISTS dmveiculos;
USE dmveiculos;

-- 1. Tabela de Marcas (deve vir antes de veiculos)
CREATE TABLE IF NOT EXISTS marcas (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(50) UNIQUE NOT NULL,
    nacionalidade VARCHAR(50) NOT NULL
);

-- 2. Tabela de Locadores (deve vir antes de veiculos para referenciar a FK)
CREATE TABLE IF NOT EXISTS locador (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    login VARCHAR(50) UNIQUE NOT NULL,
    senha VARCHAR(100) NOT NULL,
    telefone VARCHAR(20) NOT NULL
);

-- 3. Tabela de Veículos (com identificação do locador)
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

-- 4. Tabela de Administradores
CREATE TABLE IF NOT EXISTS admin (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    login VARCHAR(50) UNIQUE NOT NULL,
    senha VARCHAR(100) NOT NULL
);

-- 5. Tabela de Clientes
CREATE TABLE IF NOT EXISTS clientes (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    cpf VARCHAR(14) UNIQUE NOT NULL,
    cnh VARCHAR(20) UNIQUE NOT NULL,
    login VARCHAR(50) UNIQUE NOT NULL,
    senha VARCHAR(100) NOT NULL,
    telefone VARCHAR(20) NOT NULL
);

-- ==========================================
-- Dados de Exemplo para Teste Inicial
-- ==========================================

-- Inserindo Marcas
INSERT INTO marcas (nome, nacionalidade) VALUES
('Honda', 'Japonesa'),
('Toyota', 'Japonesa');

-- Inserindo Locadores primeiro para poder associar aos veículos
INSERT INTO locador (nome, login, senha, telefone) VALUES
('Carlos Oliveira', 'carlos.locador', 'senha123', '(11) 91111-2222'),
('Ana Souza', 'ana.locador', 'senha123', '(11) 93333-4444');

-- Inserindo Veículos (vinculados a marca_id e locador_id)
INSERT INTO veiculos (modelo, marca, locador_id, placa, ano, cambio, cor, valor_diaria, status) VALUES
('Civic', 1, 1, 'ABC-1234', 2022, 'Automático', 'Preto', 180.00, 'DISPONIVEL'),
('Corolla', 2, 2, 'XYZ-5678', 2023, 'Automático', 'Prata', 200.00, 'DISPONIVEL');

-- Inserindo Clientes
INSERT INTO clientes (nome, cpf, cnh, login, senha, telefone) VALUES
('Eduardo Silva', '111.222.333-44', '12345678900', 'eduardo.silva', 'senha123', '(11) 98888-7777'),
('Miguel Oliveira', '555.666.777-88', '09876543211', 'miguel.oliveira', 'senha123', '(11) 97777-6666');