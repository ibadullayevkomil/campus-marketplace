CREATE DATABASE IF NOT EXISTS campus_marketplace
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_unicode_ci;

USE campus_marketplace;

-- 1. Foydalanuvchilar
CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    nickname VARCHAR(80) NOT NULL,
    avatar_url VARCHAR(255) DEFAULT NULL,
    contact_info VARCHAR(100) DEFAULT NULL,
    role ENUM('USER', 'ADMIN') NOT NULL DEFAULT 'USER',
    status ENUM('ACTIVE', 'BANNED') NOT NULL DEFAULT 'ACTIVE',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 2. Kategoriyalar
CREATE TABLE categories (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(60) NOT NULL UNIQUE,
    sort_order INT NOT NULL DEFAULT 0
);

-- 3. E'lonlar (Mahsulotlar)
CREATE TABLE items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    seller_id BIGINT NOT NULL,
    category_id BIGINT NOT NULL,
    title VARCHAR(150) NOT NULL,
    description TEXT NOT NULL,
    price DECIMAL(10, 2) NOT NULL,
    item_condition ENUM('NEW', 'LIKE_NEW', 'GOOD', 'FAIR') NOT NULL DEFAULT 'GOOD',
    image_urls TEXT DEFAULT NULL, -- JSON array: ["/uploads/a.jpg"]
    status ENUM('PENDING_REVIEW', 'ON_SALE', 'LOCKED', 'SOLD', 'UNPUBLISHED', 'REJECTED')
           NOT NULL DEFAULT 'PENDING_REVIEW',
    reject_reason VARCHAR(255) DEFAULT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_items_seller FOREIGN KEY (seller_id) REFERENCES users(id),
    CONSTRAINT fk_items_category FOREIGN KEY (category_id) REFERENCES categories(id)
);

-- 4. Sevimlilar
CREATE TABLE favorites (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    item_id BIGINT NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_user_item (user_id, item_id),
    CONSTRAINT fk_fav_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_fav_item FOREIGN KEY (item_id) REFERENCES items(id) ON DELETE CASCADE
);

-- 5. Izohlar (Savol-javoblar)
CREATE TABLE comments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    item_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    content VARCHAR(500) NOT NULL,
    parent_id BIGINT DEFAULT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_comment_item FOREIGN KEY (item_id) REFERENCES items(id) ON DELETE CASCADE,
    CONSTRAINT fk_comment_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_comment_parent FOREIGN KEY (parent_id) REFERENCES comments(id) ON DELETE CASCADE
);

-- 6. Buyurtmalar (Simulyatsiya qilingan checkout)
CREATE TABLE orders (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_no VARCHAR(40) NOT NULL UNIQUE,
    item_id BIGINT NOT NULL,
    buyer_id BIGINT NOT NULL,
    seller_id BIGINT NOT NULL,
    price_snapshot DECIMAL(10, 2) NOT NULL,
    status ENUM('PENDING_CONFIRM', 'IN_PROGRESS', 'COMPLETED', 'CANCELLED')
           NOT NULL DEFAULT 'PENDING_CONFIRM',
    meetup_note VARCHAR(255) DEFAULT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_order_item FOREIGN KEY (item_id) REFERENCES items(id),
    CONSTRAINT fk_order_buyer FOREIGN KEY (buyer_id) REFERENCES users(id),
    CONSTRAINT fk_order_seller FOREIGN KEY (seller_id) REFERENCES users(id)
);

-- Test ma'lumotlari (barcha test parollar backend da BCrypt bilan tekshiriladi; hozircha namuna hash)
INSERT INTO users (username, password_hash, nickname, contact_info, role) VALUES
('admin',   '$2a$10$7EqJtq98hPqEX7fNZaFWoOhi5E0X7Z8h9fQ3K6v8aB1cD2eF3gH4i', 'Admin', 'WeChat: campus_admin', 'ADMIN'),
('alice',   '$2a$10$7EqJtq98hPqEX7fNZaFWoOhi5E0X7Z8h9fQ3K6v8aB1cD2eF3gH4i', 'Alice (Seller)', 'WeChat: alice_stu', 'USER'),
('bob',     '$2a$10$7EqJtq98hPqEX7fNZaFWoOhi5E0X7Z8h9fQ3K6v8aB1cD2eF3gH4i', 'Bob (Buyer)', 'WeChat: bob_stu', 'USER');

INSERT INTO categories (name, sort_order) VALUES
('Darsliklar va kitoblar', 1),
('Elektronika', 2),
('Sport va hordiq', 3),
('Yotoqxona buyumlari', 4),
('Boshqa', 5);

INSERT INTO items (seller_id, category_id, title, description, price, item_condition, status) VALUES
(2, 1, 'Data Structures & Algorithms (3rd Ed.)', 'Yaxshi saqlangan, ichida kam belgi bor.', 25.00, 'GOOD', 'ON_SALE'),
(2, 2, 'Logitech Wireless Mouse M185', '3 oy ishlatilgan, qutisi bor.', 45.00, 'LIKE_NEW', 'ON_SALE'),
(3, 1, 'Operating System Concepts (10th Ed.)', 'Imtihondan o‘tib bo‘ldim, sotiladi.', 30.00, 'GOOD', 'PENDING_REVIEW');