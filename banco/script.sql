-- =====================================================================
--  E.D.E Sistema - ERP da JC Materiais de Construção
--  Script de criação do banco (MySQL 8+) com dados de exemplo.
--  Como usar: abra no MySQL Workbench (ou phpMyAdmin do XAMPP) e execute tudo.
--  ATENÇÃO: apaga e recria o banco erp_jc.
-- =====================================================================

SET NAMES utf8mb4;

DROP DATABASE IF EXISTS erp_jc;
CREATE DATABASE erp_jc CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE erp_jc;

-- ---------------------------------------------------------------------
-- Usuários do sistema (senha guardada como hash SHA-256)
-- ---------------------------------------------------------------------
CREATE TABLE usuario (
    id      INT AUTO_INCREMENT PRIMARY KEY,
    login   VARCHAR(30)  NOT NULL UNIQUE,
    senha   CHAR(64)     NOT NULL,
    nome    VARCHAR(100) NOT NULL,
    perfil  VARCHAR(20)  NOT NULL DEFAULT 'VENDEDOR'
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- Clientes (pessoa física ou jurídica)
-- ---------------------------------------------------------------------
CREATE TABLE cliente (
    id             INT AUTO_INCREMENT PRIMARY KEY,
    tipo_pessoa    CHAR(1)       NOT NULL DEFAULT 'F',   -- F = física, J = jurídica
    nome           VARCHAR(120)  NOT NULL,
    cpf_cnpj       VARCHAR(18)   NOT NULL UNIQUE,
    rg_ie          VARCHAR(20),
    telefone       VARCHAR(20),
    email          VARCHAR(120),
    cep            VARCHAR(9),
    logradouro     VARCHAR(120),
    numero         VARCHAR(10),
    complemento    VARCHAR(60),
    bairro         VARCHAR(60),
    cidade         VARCHAR(60),
    uf             CHAR(2),
    limite_credito DECIMAL(12,2) NOT NULL DEFAULT 0,
    ativo          BOOLEAN       NOT NULL DEFAULT TRUE,
    data_cadastro  DATE          NOT NULL
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- Fornecedores
-- ---------------------------------------------------------------------
CREATE TABLE fornecedor (
    id                 INT AUTO_INCREMENT PRIMARY KEY,
    razao_social       VARCHAR(120) NOT NULL,
    nome_fantasia      VARCHAR(120),
    cnpj               VARCHAR(18)  NOT NULL UNIQUE,
    inscricao_estadual VARCHAR(20),
    telefone           VARCHAR(20),
    email              VARCHAR(120),
    contato            VARCHAR(60),
    cep                VARCHAR(9),
    logradouro         VARCHAR(120),
    numero             VARCHAR(10),
    complemento        VARCHAR(60),
    bairro             VARCHAR(60),
    cidade             VARCHAR(60),
    uf                 CHAR(2),
    ativo              BOOLEAN      NOT NULL DEFAULT TRUE
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- Produtos (unidade e categoria são os nomes dos enums do Java)
-- ---------------------------------------------------------------------
CREATE TABLE produto (
    id             INT AUTO_INCREMENT PRIMARY KEY,
    codigo         VARCHAR(20)   NOT NULL UNIQUE,
    descricao      VARCHAR(150)  NOT NULL,
    unidade        VARCHAR(5)    NOT NULL,
    categoria      VARCHAR(30)   NOT NULL,
    id_fornecedor  INT,
    preco_custo    DECIMAL(12,2) NOT NULL DEFAULT 0,
    preco_venda    DECIMAL(12,2) NOT NULL DEFAULT 0,
    estoque        DECIMAL(12,3) NOT NULL DEFAULT 0,
    estoque_minimo DECIMAL(12,3) NOT NULL DEFAULT 0,
    ativo          BOOLEAN       NOT NULL DEFAULT TRUE,
    CONSTRAINT fk_produto_fornecedor FOREIGN KEY (id_fornecedor) REFERENCES fornecedor(id)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- Pedidos de venda e seus itens
-- ---------------------------------------------------------------------
CREATE TABLE pedido (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    id_cliente      INT,                                   -- NULL = consumidor final
    data_emissao    DATETIME      NOT NULL,
    forma_pagamento VARCHAR(20)   NOT NULL,
    desconto        DECIMAL(12,2) NOT NULL DEFAULT 0,
    valor_total     DECIMAL(12,2) NOT NULL DEFAULT 0,
    status          VARCHAR(15)   NOT NULL DEFAULT 'ABERTO',
    observacao      VARCHAR(255),
    CONSTRAINT fk_pedido_cliente FOREIGN KEY (id_cliente) REFERENCES cliente(id)
) ENGINE=InnoDB;

CREATE TABLE pedido_item (
    id                  INT AUTO_INCREMENT PRIMARY KEY,
    id_pedido           INT           NOT NULL,
    id_produto          INT           NOT NULL,
    quantidade          DECIMAL(12,3) NOT NULL,
    preco_unitario      DECIMAL(12,2) NOT NULL,
    percentual_desconto DECIMAL(5,2)  NOT NULL DEFAULT 0,
    CONSTRAINT fk_item_pedido  FOREIGN KEY (id_pedido)  REFERENCES pedido(id) ON DELETE CASCADE,
    CONSTRAINT fk_item_produto FOREIGN KEY (id_produto) REFERENCES produto(id)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- Nota fiscal (simulada: só é "impressa", não vai para a SEFAZ)
-- ---------------------------------------------------------------------
CREATE TABLE nota_fiscal (
    id           INT AUTO_INCREMENT PRIMARY KEY,
    numero       INT           NOT NULL,
    serie        INT           NOT NULL DEFAULT 1,
    id_pedido    INT           NOT NULL UNIQUE,
    data_emissao DATETIME      NOT NULL,
    valor_total  DECIMAL(12,2) NOT NULL,
    status       VARCHAR(15)   NOT NULL DEFAULT 'EMITIDA',
    CONSTRAINT uk_nota_numero UNIQUE (serie, numero),
    CONSTRAINT fk_nota_pedido FOREIGN KEY (id_pedido) REFERENCES pedido(id)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- Entrada de mercadoria (compra de fornecedor)
-- ---------------------------------------------------------------------
CREATE TABLE entrada_estoque (
    id             INT AUTO_INCREMENT PRIMARY KEY,
    id_produto     INT           NOT NULL,
    id_fornecedor  INT,
    quantidade     DECIMAL(12,3) NOT NULL,
    custo_unitario DECIMAL(12,2) NOT NULL,
    data           DATETIME      NOT NULL,
    CONSTRAINT fk_entrada_produto    FOREIGN KEY (id_produto)    REFERENCES produto(id),
    CONSTRAINT fk_entrada_fornecedor FOREIGN KEY (id_fornecedor) REFERENCES fornecedor(id)
) ENGINE=InnoDB;

-- =====================================================================
--  DADOS DE EXEMPLO (fictícios)
-- =====================================================================

-- Usuários: admin / admin  e  vendedor / 1234
INSERT INTO usuario (login, senha, nome, perfil) VALUES
('admin',    '8c6976e5b5410415bde908bd4dee15dfb167a9c873fc4bb8a81f6f2ab448a918', 'Clodoaldo Vitorino Pereira', 'ADMINISTRADOR'),
('vendedor', '03ac674216f3e15c761ee1a5e255f067953623c8b388b4459e13f978d7c846f4', 'Vendedor do Balcão',         'VENDEDOR');

INSERT INTO fornecedor (razao_social, nome_fantasia, cnpj, inscricao_estadual, telefone, email, contato, cep, logradouro, numero, bairro, cidade, uf) VALUES
('Cimentos Serra Azul Ltda',            'Serra Azul',      '75.749.118/0001-16', '254.123.456', '(47) 3311-2200', 'vendas@serraazul.com.br',   'Marcos',   '89201-000', 'Rodovia BR-101',        'km 32', 'Distrito Industrial', 'Joinville',  'SC'),
('Tubos e Conexões Rio Claro S.A.',     'Rio Claro Tubos', '62.527.601/0001-04', '255.987.111', '(47) 3422-8800', 'comercial@rioclaro.ind.br', 'Patrícia', '89251-000', 'Rua das Indústrias',    '800',   'Centro',              'Jaraguá do Sul', 'SC'),
('Distribuidora Elétrica Faísca Ltda',  'Faísca Elétrica', '89.555.979/0001-78', '256.456.789', '(41) 3030-4545', 'pedidos@faisca.com.br',     'Rogério',  '80010-000', 'Av. Sete de Setembro',  '1500',  'Centro',              'Curitiba',   'PR'),
('Tintas Arco-Íris Indústria Ltda',     'Arco-Íris Tintas','71.147.104/0001-71', '257.321.654', '(47) 3355-9090', 'vendas@arcoiris.com.br',    'Juliana',  '89010-000', 'Rua XV de Novembro',    '2210',  'Itoupava',            'Blumenau',   'SC'),
('Madeireira e Ferragens Pinhal Ltda',  'Pinhal',          '97.465.075/0001-80', '258.741.852', '(47) 3644-1212', 'contato@pinhal.com.br',     'Seu Arno', '89460-000', 'Estrada Geral',         's/n',   'Interior',            'Canoinhas',  'SC');

INSERT INTO cliente (tipo_pessoa, nome, cpf_cnpj, rg_ie, telefone, email, cep, logradouro, numero, bairro, cidade, uf, limite_credito, data_cadastro) VALUES
('F', 'João Batista Ferreira',          '526.018.159-06', '4.512.333',  '(47) 99911-2233', 'joao.ferreira@email.com',  '89201-100', 'Rua das Palmeiras',     '120',  'Centro',      'Joinville',      'SC', 2000.00, '2026-03-02'),
('F', 'Maria Aparecida Souza',          '083.016.613-05', '5.123.987',  '(47) 99822-4455', 'maria.souza@email.com',    '89202-200', 'Rua Blumenau',          '455',  'América',     'Joinville',      'SC', 1500.00, '2026-03-15'),
('F', 'Carlos Eduardo Lima',            '186.091.390-34', '3.998.112',  '(47) 99733-6677', NULL,                       '89251-300', 'Rua Reinoldo Rau',      '78',   'Centro',      'Jaraguá do Sul', 'SC', 0.00,    '2026-04-01'),
('F', 'Ana Paula Rodrigues',            '996.030.824-30', '6.001.554',  '(47) 99644-8899', 'anapaula@email.com',       '89010-400', 'Rua Amazonas',          '1020', 'Garcia',      'Blumenau',       'SC', 3000.00, '2026-04-20'),
('F', 'Pedro Henrique Schmitt',         '628.194.821-12', '4.777.210',  '(47) 99555-1010', NULL,                       '89201-500', 'Rua Dona Francisca',    '3300', 'Saguaçu',     'Joinville',      'SC', 500.00,  '2026-05-05'),
('F', 'Luciana Kreutzfeld',             '993.518.190-19', '5.432.876',  '(47) 99466-2020', 'luciana.k@email.com',      '89251-600', 'Rua Joinville',         '900',  'Vila Lalau',  'Jaraguá do Sul', 'SC', 1000.00, '2026-06-11'),
('F', 'Roberto Carlos da Silva',        '937.865.797-41', '2.876.543',  '(47) 99377-3030', NULL,                       '89460-700', 'Rua Vidal Ramos',       '45',   'Centro',      'Canoinhas',      'SC', 0.00,    '2026-07-19'),
('F', 'Fernanda Oliveira Costa',        '543.231.948-97', '6.210.998',  '(47) 99288-4040', 'fernanda.costa@email.com', '89010-800', 'Rua Sete de Setembro',  '610',  'Centro',      'Blumenau',       'SC', 2500.00, '2026-08-23'),
('J', 'Construtora Alicerce Forte Ltda','29.170.342/0001-31', '259.111.222','(47) 3433-5050', 'compras@alicerceforte.com.br','89201-900','Av. Getúlio Vargas','1500', 'Anita Garibaldi','Joinville',     'SC', 20000.00,'2026-02-10'),
('J', 'Reformas Casa Nova ME',          '36.671.276/0001-49', '259.333.444','(47) 3277-6060', 'contato@casanova.com.br',  '89251-950', 'Rua Marechal Deodoro',  '330',  'Centro',      'Jaraguá do Sul', 'SC', 8000.00, '2026-05-28');

-- Produtos: o estoque já considera as vendas de exemplo mais abaixo
INSERT INTO produto (codigo, descricao, unidade, categoria, id_fornecedor, preco_custo, preco_venda, estoque, estoque_minimo) VALUES
('1001', 'Cimento CP II 50kg',                         'SC',  'CIMENTO_ARGAMASSA',   1, 28.50,  36.90, 110,  40),
('1002', 'Argamassa AC-I interna 20kg',                'SC',  'CIMENTO_ARGAMASSA',   1, 12.80,  18.50, 60,   20),
('1003', 'Argamassa AC-III 20kg',                      'SC',  'CIMENTO_ARGAMASSA',   1, 24.90,  34.90, 15,   15),
('1004', 'Cal hidratada 20kg',                         'SC',  'CIMENTO_ARGAMASSA',   1, 11.00,  16.90, 35,   10),
('1005', 'Rejunte flexível cinza 1kg',                 'KG',  'CIMENTO_ARGAMASSA',   1, 4.20,   7.50,  48,   20),
('2001', 'Areia média lavada',                         'M3',  'BASICO',              NULL, 85.00, 130.00, 12.5, 5),
('2002', 'Brita 1',                                    'M3',  'BASICO',              NULL, 95.00, 145.00, 8,    5),
('2003', 'Tijolo cerâmico 6 furos 9x14x19',            'MIL', 'BASICO',              NULL, 650.00, 890.00, 4.5, 2),
('2004', 'Bloco de concreto 14x19x39',                 'UN',  'BASICO',              NULL, 3.10,  4.60,  320,  200),
('3001', 'Tubo PVC soldável 25mm 6m',                  'PC',  'HIDRAULICA',          2, 14.90,  22.90, 70,   30),
('3002', 'Tubo PVC esgoto 100mm 6m',                   'PC',  'HIDRAULICA',          2, 42.00,  62.90, 18,   10),
('3003', 'Joelho 90° soldável 25mm',                   'UN',  'HIDRAULICA',          2, 0.80,   1.90,  240,  100),
('3004', 'Registro de gaveta 3/4"',                    'UN',  'HIDRAULICA',          2, 29.00,  45.90, 9,    10),
('3005', 'Caixa d''água polietileno 1000L',            'UN',  'HIDRAULICA',          2, 390.00, 549.00, 4,   2),
('4001', 'Cabo flexível 2,5mm rolo 100m',              'UN',  'ELETRICA',            3, 165.00, 239.00, 12,  5),
('4002', 'Disjuntor monopolar 20A',                    'UN',  'ELETRICA',            3, 9.50,   16.90, 45,   20),
('4003', 'Tomada 2P+T 10A com placa',                  'UN',  'ELETRICA',            3, 6.80,   12.90, 80,   30),
('4004', 'Eletroduto corrugado 3/4" rolo 50m',         'UN',  'ELETRICA',            3, 48.00,  72.90, 3,    5),
('5001', 'Tinta acrílica branco neve 18L',             'L',   'TINTAS',              4, 189.00, 279.00, 14,  6),
('5002', 'Massa corrida PVA 25kg',                     'UN',  'TINTAS',              4, 39.00,  59.90, 20,   8),
('5003', 'Rolo de lã 23cm',                            'UN',  'TINTAS',              4, 12.00,  21.90, 25,   10),
('5004', 'Selador acrílico 18L',                       'L',   'TINTAS',              4, 99.00,  149.00, 2,   4),
('6001', 'Martelo unha 27mm cabo de madeira',          'UN',  'FERRAMENTAS',         5, 22.00,  36.90, 15,   5),
('6002', 'Colher de pedreiro 8"',                      'UN',  'FERRAMENTAS',         5, 14.00,  24.90, 18,   6),
('6003', 'Carrinho de mão 60L pneu com câmara',        'UN',  'FERRAMENTAS',         5, 189.00, 289.00, 6,   3),
('7001', 'Tábua de pinus 30cm x 3m',                   'PC',  'MADEIRA',             5, 24.00,  38.00, 40,   15),
('7002', 'Caibro de eucalipto 5x5cm 3m',               'PC',  'MADEIRA',             5, 11.00,  18.50, 60,   20),
('8001', 'Prego 18x27 com cabeça',                     'KG',  'FERRAGENS',           5, 13.50,  21.90, 25,   10),
('8002', 'Vergalhão CA-50 3/8" 12m',                   'PC',  'FERRAGENS',           5, 39.00,  56.90, 50,   20),
('9001', 'Piso cerâmico 60x60 acetinado',              'M2',  'PISOS_REVESTIMENTOS', NULL, 32.00, 49.90, 85,   40),
('9002', 'Vaso sanitário com caixa acoplada',          'UN',  'LOUCAS_METAIS',       NULL, 310.00, 469.00, 3,   2);

-- Pedidos de exemplo: três faturados (com nota) e um em aberto.
-- Os do crediário aparecem em Contas a receber (3 parcelas de 30 dias).
INSERT INTO pedido (id_cliente, data_emissao, forma_pagamento, desconto, valor_total, status, observacao) VALUES
(4,  '2026-08-20 10:05:00', 'CREDIARIO',  0.00,  601.80, 'FATURADO', NULL),
(10, '2026-09-28 16:20:00', 'CREDIARIO', 45.00, 2300.00, 'FATURADO', 'Reforma do banheiro - cliente retira'),
(1,  '2026-11-03 09:15:00', 'PIX',        5.00,  290.10, 'FATURADO', NULL),
(9,  '2026-11-05 14:40:00', 'CREDIARIO',  0.00, 1480.00, 'ABERTO',   'Entregar na obra da Rua das Acácias');

INSERT INTO pedido_item (id_pedido, id_produto, quantidade, preco_unitario, percentual_desconto) VALUES
(1, 19, 2,  279.00, 0),      -- 2 tintas acrílicas 18L      = 558,00
(1, 21, 2,   21.90, 0),      -- 2 rolos de lã               =  43,80  (total 601,80)
(2, 30, 40,  49.90, 0),      -- 40 m² de piso 60x60         = 1.996,00
(2, 3,  10,  34.90, 0),      -- 10 sacos de AC-III          =   349,00 (2.345,00 - 45,00 = 2.300,00)
(3, 1,  5,   36.90, 0),      -- 5 sacos de cimento          = 184,50
(3, 10, 4,   22.90, 0),      -- 4 tubos PVC 25mm            =  91,60
(3, 12, 10,   1.90, 0),      -- 10 joelhos                  =  19,00  (295,10 - 5,00 = 290,10)
(4, 1,  20,  36.90, 0),      -- 20 sacos de cimento         = 738,00
(4, 6,  3,  130.00, 0),      -- 3 m³ de areia               = 390,00
(4, 7,  1,  145.00, 0),      -- 1 m³ de brita               = 145,00
(4, 9,  50,   4.60, 10);     -- 50 blocos com 10% desconto  = 207,00  (total 1.480,00)

INSERT INTO nota_fiscal (numero, serie, id_pedido, data_emissao, valor_total, status) VALUES
(1, 1, 1, '2026-08-20 10:10:00',  601.80, 'EMITIDA'),
(2, 1, 2, '2026-09-28 16:30:00', 2300.00, 'EMITIDA'),
(3, 1, 3, '2026-11-03 09:20:00',  290.10, 'EMITIDA');

INSERT INTO entrada_estoque (id_produto, id_fornecedor, quantidade, custo_unitario, data) VALUES
(1,  1, 100, 28.50, '2026-11-01 08:00:00'),
(10, 2, 50,  14.90, '2026-11-01 10:30:00'),
(19, 4, 10, 189.00, '2026-11-02 15:00:00');
