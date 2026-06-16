-- =========================================================================
-- 1. CRIAÇÃO E CONFIGURAÇÃO DO BANCO DE DADOS
-- =========================================================================
CREATE DATABASE IF NOT EXISTS `livraria_2026`
DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;

USE `livraria_2026`;

-- =========================================================================
-- 2. CRIAÇÃO DA ESTRUTURA DAS TABELAS
-- =========================================================================

CREATE TABLE `pricing_groups` (
  `id` int NOT NULL AUTO_INCREMENT,
  `name` varchar(100) NOT NULL,
  `profit_margin` decimal(5,2) NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `categories` (
  `id` int NOT NULL AUTO_INCREMENT,
  `name` varchar(100) NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `clients` (
  `id` int NOT NULL AUTO_INCREMENT,
  `client_code` varchar(20) NOT NULL,
  `gender` enum('MASCULINO','FEMININO','OUTRO') NOT NULL,
  `name` varchar(150) NOT NULL,
  `birth_date` date NOT NULL,
  `cpf` varchar(11) NOT NULL,
  `phone_type` enum('CELULAR','TELEFONE') NOT NULL,
  `phone_ddd` varchar(2) NOT NULL,
  `phone_number` varchar(10) NOT NULL,
  `email` varchar(150) NOT NULL,
  `password_hash` varchar(255) NOT NULL,
  `ranking` int DEFAULT '0',
  `status` tinyint(1) DEFAULT '1',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `client_code` (`client_code`),
  UNIQUE KEY `cpf` (`cpf`),
  UNIQUE KEY `email` (`email`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `addresses` (
  `id` int NOT NULL AUTO_INCREMENT,
  `client_id` int NOT NULL,
  `address_name` varchar(100) NOT NULL,
  `residence_type` varchar(50) NOT NULL,
  `street_type` varchar(50) NOT NULL,
  `street_name` varchar(150) NOT NULL,
  `number` varchar(10) NOT NULL,
  `neighborhood` varchar(100) NOT NULL,
  `zip_code` varchar(10) NOT NULL,
  `city` varchar(100) NOT NULL,
  `state` varchar(100) NOT NULL,
  `country` varchar(100) NOT NULL,
  `observations` text,
  `is_billing_address` tinyint(1) DEFAULT '1',
  `is_shipping_address` tinyint(1) DEFAULT '1',
  PRIMARY KEY (`id`),
  KEY `client_id` (`client_id`),
  CONSTRAINT `addresses_ibfk_1` FOREIGN KEY (`client_id`) REFERENCES `clients` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `books` (
  `id` int NOT NULL AUTO_INCREMENT,
  `code` varchar(50) NOT NULL,
  `title` varchar(255) NOT NULL,
  `author` varchar(255) NOT NULL,
  `publisher` varchar(100) NOT NULL,
  `published_year` varchar(4) NOT NULL,
  `edition` varchar(50) NOT NULL,
  `isbn` varchar(20) NOT NULL,
  `pages` int NOT NULL,
  `synopsis` text NOT NULL,
  `bar_code` varchar(50) NOT NULL,
  `height` decimal(10,2) NOT NULL,
  `width` decimal(10,2) NOT NULL,
  `weight` decimal(10,2) NOT NULL,
  `depth` decimal(10,2) NOT NULL,
  `status` enum('ACTIVE','INACTIVE','OUT_OF_MARKET') NOT NULL DEFAULT 'ACTIVE',
  `pricing_group_id` int NOT NULL,
  `status_justification` text,
  `status_category` varchar(100) DEFAULT NULL,
  `sale_price` decimal(10,2) DEFAULT '0.00',
  `image_url` varchar(255) DEFAULT '../assets/img defoult.jpg',
  PRIMARY KEY (`id`),
  UNIQUE KEY `code` (`code`),
  UNIQUE KEY `isbn` (`isbn`),
  KEY `fk_pricing_group` (`pricing_group_id`),
  CONSTRAINT `fk_pricing_group` FOREIGN KEY (`pricing_group_id`) REFERENCES `pricing_groups` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `books_categories` (
  `book_id` int NOT NULL,
  `category_id` int NOT NULL,
  PRIMARY KEY (`book_id`,`category_id`),
  KEY `fk_category` (`category_id`),
  CONSTRAINT `fk_book` FOREIGN KEY (`book_id`) REFERENCES `books` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_category` FOREIGN KEY (`category_id`) REFERENCES `categories` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `stock` (
  `id` int NOT NULL AUTO_INCREMENT,
  `book_id` int NOT NULL,
  `quantity` int NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `fk_stock_book` (`book_id`),
  CONSTRAINT `fk_stock_book` FOREIGN KEY (`book_id`) REFERENCES `books` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `stock_entries` (
  `id` int NOT NULL AUTO_INCREMENT,
  `book_id` int NOT NULL,
  `quantity` int NOT NULL,
  `cost_price` decimal(10,2) NOT NULL,
  `supplier` varchar(255) NOT NULL,
  `entry_date` datetime DEFAULT CURRENT_TIMESTAMP,
  `user_responsible` varchar(100) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `fk_entry_book` (`book_id`),
  CONSTRAINT `fk_entry_book` FOREIGN KEY (`book_id`) REFERENCES `books` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `credit_cards` (
  `id` int NOT NULL AUTO_INCREMENT,
  `client_id` int NOT NULL,
  `card_number` varchar(20) NOT NULL,
  `card_holder_name` varchar(150) NOT NULL,
  `card_brand` varchar(50) NOT NULL,
  `security_code` varchar(4) NOT NULL,
  `is_preferential` tinyint(1) DEFAULT '0',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `client_id` (`client_id`),
  CONSTRAINT `credit_cards_ibfk_1` FOREIGN KEY (`client_id`) REFERENCES `clients` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `coupons` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `code` varchar(50) NOT NULL,
  `value` decimal(10,2) NOT NULL,
  `type` varchar(20) NOT NULL,
  `status` varchar(20) NOT NULL,
  `expiration_date` timestamp NULL DEFAULT NULL,
  `client_id` int DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `id` (`id`),
  UNIQUE KEY `code` (`code`),
  KEY `fk_coupon_client` (`client_id`),
  CONSTRAINT `fk_coupon_client` FOREIGN KEY (`client_id`) REFERENCES `clients` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `orders` (
  `id` int NOT NULL AUTO_INCREMENT,
  `client_id` int NOT NULL,
  `address_id` int NOT NULL,
  `total_value` decimal(10,2) NOT NULL,
  `shipping_cost` decimal(10,2) NOT NULL,
  `status` varchar(50) NOT NULL,
  `order_date` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `fk_order_client` (`client_id`),
  KEY `fk_order_address` (`address_id`),
  CONSTRAINT `fk_order_address` FOREIGN KEY (`address_id`) REFERENCES `addresses` (`id`),
  CONSTRAINT `fk_order_client` FOREIGN KEY (`client_id`) REFERENCES `clients` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `order_items` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `order_id` int NOT NULL,
  `book_id` int NOT NULL,
  `quantity` int NOT NULL,
  `unit_price` decimal(10,2) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `id` (`id`),
  KEY `book_id` (`book_id`),
  CONSTRAINT `order_items_ibfk_1` FOREIGN KEY (`book_id`) REFERENCES `books` (`id`),
  CONSTRAINT `fk_order_items_order` FOREIGN KEY (`order_id`) REFERENCES `orders` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `payments` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `order_id` int NOT NULL,
  `credit_card_id` int DEFAULT NULL,
  `coupon_id` bigint unsigned DEFAULT NULL,
  `value_paid` decimal(10,2) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `id` (`id`),
  KEY `fk_payment_order` (`order_id`),
  KEY `fk_payment_coupon` (`coupon_id`),
  CONSTRAINT `fk_payment_coupon` FOREIGN KEY (`coupon_id`) REFERENCES `coupons` (`id`),
  CONSTRAINT `fk_payment_order` FOREIGN KEY (`order_id`) REFERENCES `orders` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `exchange_requests` (
  `id` int NOT NULL AUTO_INCREMENT,
  `order_id` int NOT NULL,
  `order_item_id` bigint unsigned NOT NULL,
  `quantity` int NOT NULL,
  `reason` text,
  `status` varchar(50) NOT NULL DEFAULT 'PENDENTE',
  `request_date` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `fk_exchange_order` (`order_id`),
  KEY `fk_exchange_item` (`order_item_id`),
  CONSTRAINT `fk_exchange_item` FOREIGN KEY (`order_item_id`) REFERENCES `order_items` (`id`),
  CONSTRAINT `fk_exchange_order` FOREIGN KEY (`order_id`) REFERENCES `orders` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `ai_feedbacks` (
  `id` int NOT NULL AUTO_INCREMENT,
  `client_id` int NOT NULL,
  `book_title` varchar(255) NOT NULL,
  `is_positive` tinyint(1) NOT NULL,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `fk_feedback_client` (`client_id`),
  CONSTRAINT `fk_feedback_client` FOREIGN KEY (`client_id`) REFERENCES `clients` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `cart_items` (
  `id` int NOT NULL AUTO_INCREMENT,
  `client_id` int NOT NULL,
  `book_id` int NOT NULL,
  `quantity` int NOT NULL,
  PRIMARY KEY (`id`),
  KEY `fk_cart_client` (`client_id`),
  KEY `fk_cart_book` (`book_id`),
  CONSTRAINT `fk_cart_book` FOREIGN KEY (`book_id`) REFERENCES `books` (`id`),
  CONSTRAINT `fk_cart_client` FOREIGN KEY (`client_id`) REFERENCES `clients` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `transactions` (
  `id` int NOT NULL AUTO_INCREMENT,
  `client_id` int NOT NULL,
  `transaction_date` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `product` varchar(150) NOT NULL,
  `description` text,
  `value` decimal(10,2) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `client_id` (`client_id`),
  CONSTRAINT `transactions_ibfk_1` FOREIGN KEY (`client_id`) REFERENCES `clients` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- =========================================================================
-- 3. INSERÇÃO DE DADOS MESTRES (BASE REQUERIDA)
-- =========================================================================

-- Grupos de Precificação
INSERT INTO `pricing_groups` (`id`, `name`, `profit_margin`) VALUES
(1, 'Margem Padrão Seminovos', 20.00),
(2, 'Margem Geral Lançamentos', 35.00),
(3, 'Margem Importados e Técnicos', 50.00);

-- Categorias de Livros
INSERT INTO `categories` (`id`, `name`) VALUES
(1, 'Literatura Clássica'),
(2, 'Suspense e Terror'),
(3, 'Tecnologia e Engenharia'),
(4, 'Ficção Fantástica'),
(5, 'Religião e Espiritualidade'),
(6, 'Ficção Científica'),
(7, 'Biografia e História'),
(8, 'Finanças e Negócios'),
(9, 'Desenvolvimento Pessoal'),
(10, 'Poesia e Drama');

-- Clientes
INSERT INTO `clients` (`id`, `client_code`, `gender`, `name`, `birth_date`, `cpf`, `phone_type`, `phone_ddd`, `phone_number`, `email`, `password_hash`, `ranking`, `status`) VALUES
(1, 'CLI202601', 'MASCULINO', 'Pedro Henrique Silva', '1995-04-12', '12345678901', 'CELULAR', '11', '988887777', 'pedro@email.com', '$2a$12$ExampleHash1...', 100, 1),
(2, 'CLI202602', 'FEMININO', 'Ana Clara Medeiros', '1998-11-23', '98765432100', 'CELULAR', '11', '977776666', 'ana@email.com', '$2a$12$ExampleHash2...', 150, 1),
(3, 'CLI202603', 'MASCULINO', 'Lucas Oliveira Ramos', '1990-07-08', '45678912344', 'CELULAR', '21', '966665555', 'lucas@email.com', '$2a$12$ExampleHash3...', 50, 1),
(4, 'CLI202604', 'FEMININO', 'Mariana Costa Souza', '2002-01-30', '32165498711', 'CELULAR', '19', '955554444', 'mariana@email.com', '$2a$12$ExampleHash4...', 0, 1),
(5, 'CLI202605', 'OUTRO', 'Alex Santos Luz', '1997-05-15', '78912345688', 'TELEFONE', '11', '40028922', 'alex@email.com', '$2a$12$ExampleHash5...', 200, 1);

-- Endereços dos Clientes
INSERT INTO `addresses` (`id`, `client_id`, `address_name`, `residence_type`, `street_type`, `street_name`, `number`, `neighborhood`, `zip_code`, `city`, `state`, `country`, `is_billing_address`, `is_shipping_address`) VALUES
(1, 1, 'Casa Residencial', 'Casa', 'Rua', 'Das Flores', '123', 'Centro', '08710-000', 'Mogi das Cruzes', 'São Paulo', 'Brasil', 1, 1),
(2, 2, 'Apartamento Trabalho', 'Apartamento', 'Avenida', 'Paulista', '1000', 'Bela Vista', '01311-100', 'São Paulo', 'São Paulo', 'Brasil', 1, 1),
(3, 3, 'Casa Praia', 'Casa', 'Alameda', 'Das Conchas', '45', 'Indaiá', '11665-000', 'Caraguatatuba', 'São Paulo', 'Brasil', 1, 1),
(4, 4, 'Entrega Padrão', 'Casa', 'Rua', 'Amazonas', '789', 'Bairro Alto', '13040-000', 'Campinas', 'São Paulo', 'Brasil', 1, 1),
(5, 5, 'Residência Principal', 'Apartamento', 'Rua', 'São João', '32', 'Centro', '01001-000', 'São Paulo', 'São Paulo', 'Brasil', 1, 1);

-- Cartões de Crédito
INSERT INTO `credit_cards` (`id`, `client_id`, `card_number`, `card_holder_name`, `card_brand`, `security_code`, `is_preferential`) VALUES
(1, 1, '4444555566667777', 'PEDRO H SILVA', 'VISA', '123', 1),
(2, 2, '5555666677778888', 'ANA C MEDEIROS', 'MASTERCARD', '456', 1),
(3, 3, '3333444455556666', 'LUCAS O RAMOS', 'ELO', '789', 1),
(4, 4, '6666777788889999', 'MARIANA C SOUZA', 'VISA', '012', 1),
(5, 5, '4999888877776666', 'ALEX S LUZ', 'AMEX', '345', 1);

-- Livros (30 Livros Obrigatórios)
INSERT INTO `books` (`id`, `code`, `title`, `author`, `publisher`, `published_year`, `edition`, `isbn`, `pages`, `synopsis`, `bar_code`, `height`, `width`, `weight`, `depth`, `status`, `pricing_group_id`, `sale_price`) VALUES
(1, 'LIV001', 'Dom Casmurro', 'Machado de Assis', 'Carambaia', '2019', '1ª', '9788569002529', 256, 'Clássico com os mistérios de Capitu.', 'BAR001', 21.00, 14.00, 350.00, 2.00, 'ACTIVE', 1, 45.50),
(2, 'LIV002', 'O Iluminado', 'Stephen King', 'Suma', '2012', '2ª', '9788581050485', 464, 'Terror no Hotel Overlook.', 'BAR002', 23.00, 16.00, 600.00, 3.50, 'ACTIVE', 2, 89.90),
(3, 'LIV003', 'Java Efetivo', 'Joshua Bloch', 'Alta Books', '2019', '3ª', '9788550804613', 400, 'Melhores práticas para desenvolvimento Java.', 'BAR003', 24.00, 17.00, 700.00, 3.00, 'ACTIVE', 3, 120.00),
(4, 'LIV004', 'Hábitos Atômicos', 'James Clear', 'Alta Life', '2019', '1ª', '9788550807560', 320, 'Pequenas mudanças, resultados extraordinários.', 'BAR004', 21.00, 14.00, 420.00, 2.00, 'ACTIVE', 2, 63.90),
(5, 'LIV005', 'O Poder do Hábito', 'Charles Duhigg', 'Objetiva', '2012', '1ª', '9788539004119', 408, 'Como os hábitos funcionam nas empresas e vidas.', 'BAR005', 23.00, 16.00, 550.00, 2.50, 'ACTIVE', 2, 59.90),
(6, 'LIV006', 'Memórias Póstumas de Brás Cubas', 'Machado de Assis', 'Antofágica', '2019', '1ª', '9788554122119', 448, 'Um defunto autor conta suas memórias.', 'BAR006', 22.00, 15.00, 500.00, 2.80, 'ACTIVE', 1, 49.90),
(7, 'LIV007', 'Refatoração', 'Martin Fowler', 'Bookman', '2020', '2ª', '9788582605271', 448, 'Aperfeiçoando o design de códigos existentes.', 'BAR007', 25.00, 18.00, 850.00, 3.20, 'ACTIVE', 3, 165.00),
(8, 'LIV008', 'O Hobbit', 'J.R.R. Tolkien', 'HarperCollins', '2019', '1ª', '9788595084742', 336, 'As aventuras de Bilbo Bolseiro na Terra-média.', 'BAR008', 21.00, 14.00, 480.00, 2.10, 'ACTIVE', 2, 54.90),
(9, 'LIV009', 'Clean Code', 'Robert C. Martin', 'Alta Books', '2009', '1ª', '9788576082675', 425, 'Guia de artesão para software limpo.', 'BAR009', 24.00, 17.00, 750.00, 3.00, 'ACTIVE', 3, 110.00),
(10, 'LIV010', 'Duna', 'Frank Herbert', 'Aleph', '2017', '2ª', '9788576573333', 680, 'A obra-prima da ficção científica.', 'BAR010', 23.00, 16.00, 900.00, 4.00, 'ACTIVE', 2, 99.00),
(11, 'LIV011', '1984', 'George Orwell', 'Companhia das Letras', '2009', '1ª', '9788535914849', 304, 'O terrível mundo do Grande Irmão.', 'BAR011', 21.00, 14.00, 380.00, 1.80, 'ACTIVE', 1, 39.90),
(12, 'LIV012', 'Pai Rico, Pai Pobre', 'Robert Kiyosaki', 'Alta Books', '2017', '20ª', '9788550801483', 336, 'Educação financeira que os ricos ensinam.', 'BAR012', 23.00, 16.00, 450.00, 2.00, 'ACTIVE', 2, 49.90),
(13, 'LIV013', 'O Senhor dos Anéis', 'J.R.R. Tolkien', 'HarperCollins', '2019', '1ª', '9788595086357', 1210, 'A grande jornada para destruir o Um Anel.', 'BAR013', 23.00, 16.00, 1400.00, 6.50, 'ACTIVE', 2, 149.90),
(14, 'LIV014', 'Drácula', 'Bram Stoker', 'DarkSide', '2018', '1ª', '9788594541291', 576, 'O clássico definitivo dos vampiros.', 'BAR014', 22.00, 15.00, 800.00, 3.80, 'ACTIVE', 2, 79.90),
(15, 'LIV015', 'Arquitetura Limpa', 'Robert C. Martin', 'Alta Books', '2019', '1ª', '9788550804606', 432, 'Estrutura e design de software para sucesso.', 'BAR015', 24.00, 17.00, 780.00, 3.10, 'ACTIVE', 3, 115.00),
(16, 'LIV016', 'Sapiens', 'Yuval Noah Harari', 'L&PM', '2015', '1ª', '9788525432186', 464, 'Uma breve história da humanidade.', 'BAR016', 21.00, 14.00, 520.00, 2.50, 'ACTIVE', 2, 69.90),
(17, 'LIV017', 'O Homem mais Rico da Babilônia', 'George S Clason', 'HarperCollins', '2017', '1ª', '9788595081536', 160, 'Segredos milenares do sucesso financeiro.', 'BAR017', 21.00, 14.00, 220.00, 1.20, 'ACTIVE', 1, 29.90),
(18, 'LIV018', 'Neuromancer', 'William Gibson', 'Aleph', '2016', '5ª', '9788576573005', 320, 'O romance cyberpunk que previu a Matrix.', 'BAR018', 23.00, 16.00, 460.00, 2.00, 'ACTIVE', 2, 59.90),
(19, 'LIV019', 'Frankenstein', 'Mary Shelley', 'DarkSide', '2017', '1ª', '9788594540454', 304, 'O monstro criado em laboratório e seu criador.', 'BAR019', 22.00, 15.00, 650.00, 2.50, 'ACTIVE', 2, 64.90),
(20, 'LIV020', 'O Cortiço', 'Aluísio Azevedo', 'Martin Claret', '2013', '1ª', '9788572329385', 250, 'Crônica naturalista do cotidiano carioca.', 'BAR020', 18.00, 12.00, 280.00, 1.50, 'ACTIVE', 1, 24.90),
(21, 'LIV021', 'Guia do Mochileiro das Galáxias', 'Douglas Adams', 'Arqueiro', '2020', '1ª', '9788580419597', 208, 'Aventuras absurdas pelo espaço sideral.', 'BAR021', 21.00, 14.00, 310.00, 1.50, 'ACTIVE', 2, 39.90),
(22, 'LIV022', 'Rápido e Devagar', 'Daniel Kahneman', 'Objetiva', '2012', '1ª', '9788539003839', 608, 'As duas formas do cérebro pensar.', 'BAR022', 23.00, 16.00, 780.00, 3.80, 'ACTIVE', 2, 79.90),
(23, 'LIV023', 'Grande Sertão: Veredas', 'João Guimarães Rosa', 'Companhia de Bolso', '2019', '1ª', '9788535932683', 560, 'O monólogo épico de Riobaldo.', 'BAR023', 18.00, 12.00, 490.00, 3.00, 'ACTIVE', 1, 42.00),
(24, 'LIV024', 'O Codificador Limpo', 'Robert C. Martin', 'Alta Books', '2012', '1ª', '9788576086475', 244, 'Código de conduta para programadores.', 'BAR024', 24.00, 17.00, 420.00, 1.80, 'ACTIVE', 3, 95.00),
(25, 'LIV025', 'Mitologia Nórdica', 'Neil Gaiman', 'Intrínseca', '2017', '1ª', '9788551001110', 288, 'Os mitos de Odin, Thor e Loki recontados.', 'BAR025', 21.00, 14.00, 400.00, 2.00, 'ACTIVE', 2, 49.90),
(26, 'LIV026', 'A Arte da Guerra', 'Sun Tzu', 'Principis', '2019', '1ª', '9788594318046', 96, 'Tratado militar clássico sobre estratégias.', 'BAR026', 21.00, 14.00, 150.00, 0.80, 'ACTIVE', 1, 15.90),
(27, 'LIV027', 'Fundação', 'Isaac Asimov', 'Aleph', '2015', '2ª', '9788576572527', 320, 'O império galáctico e a psico-história.', 'BAR027', 23.00, 16.00, 470.00, 2.20, 'ACTIVE', 2, 62.00),
(28, 'LIV028', 'Antologia Poética', 'Carlos Drummond de Andrade', 'Companhia das Letras', '2012', '1ª', '9788535921847', 280, 'Grandes poemas do mestre modernista.', 'BAR028', 21.00, 14.00, 340.00, 1.60, 'ACTIVE', 1, 38.00),
(29, 'LIV029', 'Mais Esperto que o Diabo', 'Napoleon Hill', 'CDG', '2014', '1ª', '9788568014004', 200, 'Livre-se das armadilhas da própria mente.', 'BAR029', 23.00, 15.00, 300.00, 1.50, 'ACTIVE', 2, 44.90),
(30, 'LIV030', 'O Nome do Vento', 'Patrick Rothfuss', 'Arqueiro', '2009', '1ª', '9788599296493', 656, 'A crônica do matador de reis Kvothe.', 'BAR030', 23.00, 16.00, 850.00, 4.20, 'ACTIVE', 2, 74.90);

-- Vínculo Livros x Categorias (N para N)
INSERT INTO `books_categories` (`book_id`, `category_id`) VALUES
(1, 1),  (6, 1),  (20, 1), (23, 1), -- Clássicos
(2, 2),  (14, 2), (19, 2),          -- Terror
(3, 3),  (7, 3),  (9, 3),  (15, 3), (24, 3), -- Tecnologia
(8, 4),  (13, 4), (25, 4), (30, 4), -- Fantasia
(10, 6), (11, 6), (18, 6), (27, 6), -- Ficção Científica
(16, 7), (26, 7),                   -- História
(12, 8), (17, 8),                   -- Finanças
(4, 9),  (5, 9),  (22, 9), (29, 9), -- Desenvolvimento Pessoal
(28, 10);                           -- Poesia

-- Estoque Inicial Robusto (Alimentado para suportar as 300 vendas)
INSERT INTO `stock` (`book_id`, `quantity`) VALUES
(1,500), (2,500), (3,500), (4,500), (5,500), (6,500), (7,500), (8,500), (9,500), (10,500),
(11,500), (12,500), (13,500), (14,500), (15,500), (16,500), (17,500), (18,500), (19,500), (20,500),
(21,500), (22,500), (23,500), (24,500), (25,500), (26,500), (27,500), (28,500), (29,500), (30,500);

-- Histórico de Entradas de Lote Inicial
INSERT INTO `stock_entries` (`book_id`, `quantity`, `cost_price`, `supplier`, `user_responsible`)
SELECT id, 500, sale_price * 0.6, 'Distribuidora Central Estante Amarela', 'Sistema' FROM `books`;

-- Cupons de Desconto cadastrados
INSERT INTO `coupons` (`code`, `value`, `type`, `status`, `expiration_date`, `client_id`) VALUES
('BEMVINDO2026', 15.00, 'VALE', 'ATIVO', '2026-12-31 23:59:59', NULL),
('PROMOVERAO', 10.00, 'PORCENTAGEM', 'ATIVO', '2026-08-30 23:59:59', NULL);

-- =========================================================================
-- 4. AUTOMAÇÃO: GERAÇÃO DE 300 VENDAS E SEUS HISTÓRICOS
-- =========================================================================

DELIMITER $$

CREATE PROCEDURE GenerarVendasEmMassa()
BEGIN
    DECLARE i INT DEFAULT 1;
    DECLARE random_client INT;
    DECLARE random_address INT;
    DECLARE random_book INT;
    DECLARE random_qty INT;
    DECLARE book_price DECIMAL(10,2);
    DECLARE total_item_val DECIMAL(10,2);
    DECLARE shipping DECIMAL(10,2);
    DECLARE v_order_id INT;
    DECLARE random_date TIMESTAMP;

    -- Loop incremental para forçar exatamente 300 iterações (pedidos)
    WHILE i <= 300 DO
        -- Sorteia ID de Clientes válidos (1 a 5)
        SET random_client = FLOOR(1 + (RAND() * 5));

        -- Busca o endereço atrelado àquele cliente sorteado
        SELECT id INTO random_address FROM `addresses` WHERE client_id = random_client LIMIT 1;

        -- Sorteia um livro válido (1 a 30)
        SET random_book = FLOOR(1 + (RAND() * 30));

        -- Quantidade comprada (1 a 3 unidades)
        SET random_qty = FLOOR(1 + (RAND() * 3));

        -- Frete aleatório (entre 10 e 25 reais)
        SET shipping = ROUND(10.00 + (RAND() * 15.00), 2);

        -- Captura o preço cadastrado do livro sorteado
        SELECT sale_price INTO book_price FROM `books` WHERE id = random_book;
        SET total_item_val = book_price * random_qty;

        -- Gera datas dinâmicas retroativas simulando vendas reais entre Jan/2025 e Maio/2026
        -- (Diferenciando por dias e horas para preencher organicamente sua linha do tempo)
        SET random_date = TIMESTAMPADD(DAY, FLOOR(RAND() * 500), '2025-01-01 08:00:00');

        -- 5.1 Salva o Pedido Principal (Mesa de ordens)
        INSERT INTO `orders` (`client_id`, `address_id`, `total_value`, `shipping_cost`, `status`, `order_date`)
        VALUES (random_client, random_address, total_item_val + shipping, shipping, 'ENTREGUE', random_date);

        -- Resgata o ID gerado para este pedido
        SET v_order_id = LAST_INSERT_ID();

        -- 5.2 Insere o Item do Pedido
        INSERT INTO `order_items` (`order_id`, `book_id`, `quantity`, `unit_price`)
        VALUES (v_order_id, random_book, random_qty, book_price);

        -- 5.3 Simula a Abertura do Gateway de Pagamento
        INSERT INTO `payments` (`order_id`, `credit_card_id`, `coupon_id`, `value_paid`)
        VALUES (v_order_id, random_client, NULL, total_item_val + shipping);

        -- 5.4 Registra a Transação de Histórico Financeiro Requerido
        INSERT INTO `transactions` (`client_id`, `transaction_date`, `product`, `description`, `value`)
        VALUES (random_client, random_date, CONCAT('Pedido #', v_order_id), CONCAT('Venda de ', random_qty, ' un. do Livro ID ', random_book), total_item_val + shipping);

        -- 5.5 Da baixa física no estoque atualizado
        UPDATE `stock` SET `quantity` = `quantity` - random_qty WHERE `book_id` = random_book;

        SET i = i + 1;
    END WHILE;
END$$

DELIMITER ;

-- Executa a Procedure criada para popular o banco de dados
CALL GenerarVendasEmMassa();

-- Deleta a procedure após o uso para não deixar sujeira estrutural no banco
DROP PROCEDURE IF EXISTS GenerarVendasEmMassa;

-- =========================================================================
-- VALIDANDO CARGA DE SEGURANÇA (VERIFICAÇÃO RÁPIDA NO CONSOLE)
-- =========================================================================
SELECT 'SUCESSO!' AS 'Status', COUNT(*) AS 'Total de Pedidos Gerados' FROM `orders`;