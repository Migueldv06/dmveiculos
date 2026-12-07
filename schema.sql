-- ==============================================================
--  DM Veículos - Locadora de Veículos
--  Script MANUAL do banco de dados (MySQL 8).
--
--  Observação: NÃO é obrigatório rodar este arquivo! A aplicação cria
--  o banco, as tabelas e os dados de exemplo sozinha ao iniciar.
--  Use este script se quiser recriar tudo do zero pelo Workbench:
--      mysql -u root -p < schema.sql
--
--  Logins de exemplo:
--      admin@dmveiculos.com     / admin123    (ADMIN)
--      locador@dmveiculos.com   / locador123  (LOCADOR)
--      autoprime@dmveiculos.com / locador123  (LOCADOR)
--      cliente@gmail.com        / cliente123  (CLIENTE)
--      maria@gmail.com          / cliente123  (CLIENTE)
--  As senhas ficam gravadas com hash SHA-256 + salt (formato salt$hash).
-- ==============================================================

CREATE DATABASE IF NOT EXISTS dmveiculos CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE dmveiculos;

DROP TABLE IF EXISTS locacoes;
DROP TABLE IF EXISTS veiculos;
DROP TABLE IF EXISTS usuarios;
CREATE TABLE usuarios (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    nome          VARCHAR(100) NOT NULL,
    email         VARCHAR(100) NOT NULL UNIQUE,
    senha         VARCHAR(255) NOT NULL,
    cpf           VARCHAR(18),
    telefone      VARCHAR(20),
    perfil        ENUM('ADMIN','LOCADOR','CLIENTE') NOT NULL,
    data_criacao  TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE veiculos (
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

CREATE TABLE locacoes (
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

-- ---------------------------------------------------------- dados de exemplo

INSERT INTO usuarios (id, nome, email, senha, cpf, telefone, perfil) VALUES
(1, 'Administrador Geral', 'admin@dmveiculos.com',     'j5eovTEvAvSW1zVl$571cd42e68d754f09a97dac2680d07d5d4b174f156a224f062761eec04d496cf', NULL, '(11) 4000-0000', 'ADMIN'),
(2, 'Locadora Central',    'locador@dmveiculos.com',   'EwTXU0/mnnLTzJM0$e5dfa137f519fd7a7484d77effaed242fef5e57f0ac8aa800bc497216c3b9615', '12.345.678/0001-90', '(11) 3333-1000', 'LOCADOR'),
(3, 'AutoPrime Veículos',  'autoprime@dmveiculos.com', 'iNPaah/6v6J/rpyS$f6c1760f10f51bff5902852640bf8dfff940336ae9b63be3f6cb953070bfa154', '98.765.432/0001-10', '(11) 3333-2000', 'LOCADOR'),
(4, 'João da Silva',       'cliente@gmail.com',        '09SUEXrq/OapclXV$8cf55a332b753c7a0df032d775a2b92c576ff6581a020bac2acad77f5969fc63', '123.456.789-00', '(11) 98888-7777', 'CLIENTE'),
(5, 'Maria Oliveira',      'maria@gmail.com',          'ZC6J5fR/toqBP2+v$900f6a44a2f8cae93809d1c84dd1a704bdd781c3392f2179252ca2253b51054b', '987.654.321-00', '(11) 97777-6666', 'CLIENTE');

INSERT INTO veiculos (id, locador_id, marca, modelo, ano, categoria, cambio, combustivel, lugares, placa, preco_diaria, descricao, imagem_url) VALUES
(1,  2, 'Toyota',     'Corolla XEi 2.0',     2023, 'Sedan',     'Automático', 'Flex',     5, 'BRA2E19', 210.00, 'Sedã confortável e econômico, com central multimídia, câmera de ré e piloto automático.', 'img/carros/sedan-prata.svg'),
(2,  2, 'Jeep',       'Renegade Longitude',  2022, 'SUV',       'Automático', 'Flex',     5, 'JEP4R22', 250.00, 'SUV robusto para cidade e estrada, porta-malas de 320 L e controle de tração.', 'img/carros/suv-vermelho.svg'),
(3,  2, 'Chevrolet',  'Onix 1.0 Turbo',      2024, 'Hatch',     'Manual',     'Flex',     5, 'ONX1T24', 130.00, 'Hatch moderno e muito econômico, ideal para o dia a dia na cidade.', 'img/carros/hatch-branco.svg'),
(4,  2, 'Fiat',       'Mobi Like',           2024, 'Hatch',     'Manual',     'Flex',     5, 'MOB1L24',  95.00, 'O mais em conta da frota. Pequeno, fácil de estacionar e econômico.', 'img/carros/hatch-vermelho.svg'),
(5,  2, 'Fiat',       'Toro Volcano Diesel', 2023, 'Picape',    'Automático', 'Diesel',   5, 'TOR0V23', 320.00, 'Picape com tração 4x4, caçamba ampla e muito conforto para viagens.', 'img/carros/picape-branco.svg'),
(6,  3, 'Honda',      'Civic Touring',       2022, 'Sedan',     'Automático', 'Gasolina', 5, 'CVC7T22', 280.00, 'Sedã esportivo com motor turbo, bancos de couro e pacote completo de segurança.', 'img/carros/sedan-preto.svg'),
(7,  3, 'Volkswagen', 'T-Cross Highline',    2023, 'SUV',       'Automático', 'Flex',     5, 'TCR0S23', 230.00, 'SUV compacto com painel digital, teto solar e ótimo espaço interno.', 'img/carros/suv-cinza.svg'),
(8,  3, 'Hyundai',    'HB20 Comfort',        2023, 'Hatch',     'Manual',     'Flex',     5, 'HBV2C23', 120.00, 'Hatch espaçoso, com ar-condicionado, direção elétrica e multimídia.', 'img/carros/hatch-azul.svg'),
(9,  3, 'Toyota',     'Hilux SRV 4x4',       2022, 'Picape',    'Automático', 'Diesel',   5, 'HLX4S22', 390.00, 'Picape valente para qualquer terreno, com tração 4x4 e grande capacidade de carga.', 'img/carros/picape-prata.svg'),
(10, 3, 'Ford',       'Mustang GT V8',       2021, 'Esportivo', 'Automático', 'Gasolina', 4, 'MST8G21', 850.00, 'Esportivo clássico com motor V8 de 483 cv. Para ocasiões especiais!', 'img/carros/esportivo-amarelo.svg'),
(11, 3, 'Chevrolet',  'Spin Premier',        2023, 'Minivan',   'Automático', 'Flex',     7, 'SPN7P23', 190.00, 'Minivan de 7 lugares, perfeita para viagens em família.', 'img/carros/minivan-verde.svg');

-- João alugou o Corolla por 4 diárias, começando daqui a 3 dias
INSERT INTO locacoes (veiculo_id, cliente_id, data_inicio, data_fim, valor_total, status) VALUES
(1, 4, CURDATE() + INTERVAL 3 DAY, CURDATE() + INTERVAL 7 DAY, 840.00, 'CONFIRMADA');
