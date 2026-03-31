-- 超市管理系统数据库结构
-- MySQL 8.0, UTF8MB4, InnoDB存储引擎

-- 创建用户表
CREATE TABLE IF NOT EXISTS users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    real_name VARCHAR(50) NOT NULL,
    role VARCHAR(20) NOT NULL,
    status TINYINT DEFAULT 1,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 插入测试数据
INSERT INTO users (username, password, real_name, role, status)
VALUES
('admin', 'admin123', '系统管理员', 'ADMIN', 1),
('cashier', 'cashier123', '张三', 'CASHIER', 1),
('storekeeper', 'storekeeper123', '李四', 'STOREKEEPER', 1);

-- 创建商品类别表
CREATE TABLE IF NOT EXISTS categories (
    category_id INT AUTO_INCREMENT PRIMARY KEY,
    category_name VARCHAR(50) NOT NULL UNIQUE,
    parent_id INT DEFAULT NULL,
    description VARCHAR(200),
    status TINYINT DEFAULT 1,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (parent_id) REFERENCES categories(category_id) ON DELETE SET NULL
);

-- 创建供应商表
CREATE TABLE IF NOT EXISTS suppliers (
    supplier_id INT AUTO_INCREMENT PRIMARY KEY,
    supplier_name VARCHAR(100) NOT NULL,
    contact_person VARCHAR(50) NOT NULL,
    phone VARCHAR(20) NOT NULL,
    address VARCHAR(200),
    email VARCHAR(100),
    status TINYINT DEFAULT 1,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- 创建商品表
CREATE TABLE IF NOT EXISTS products (
    product_id INT AUTO_INCREMENT PRIMARY KEY,
    product_name VARCHAR(100) NOT NULL,
    category_id INT NOT NULL,
    supplier_id INT NOT NULL,
    rfid_tag VARCHAR(64) UNIQUE NOT NULL,
    price DECIMAL(10,2) NOT NULL,
    cost DECIMAL(10,2) NOT NULL,
    specification VARCHAR(200),
    description TEXT,
    status TINYINT DEFAULT 1,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (category_id) REFERENCES categories(category_id),
    FOREIGN KEY (supplier_id) REFERENCES suppliers(supplier_id),
    INDEX idx_rfid_tag (rfid_tag),
    INDEX idx_category_id (category_id)
);

-- 创建库存表
CREATE TABLE IF NOT EXISTS inventory (
    inventory_id INT AUTO_INCREMENT PRIMARY KEY,
    product_id INT UNIQUE NOT NULL,
    quantity INT NOT NULL DEFAULT 0,
    min_quantity INT NOT NULL DEFAULT 10,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (product_id) REFERENCES products(product_id)
);

-- 创建销售单表
CREATE TABLE IF NOT EXISTS sales_orders (
    order_id INT AUTO_INCREMENT PRIMARY KEY,
    order_number VARCHAR(32) NOT NULL UNIQUE,
    user_id INT NOT NULL,
    total_amount DECIMAL(10,2) NOT NULL,
    payment_method INT NOT NULL,
    payment_status INT DEFAULT 0,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id),
    INDEX idx_order_number (order_number),
    INDEX idx_create_time (create_time),
    INDEX idx_user_id (user_id)
);

-- 创建销售明细表
CREATE TABLE IF NOT EXISTS sale_items (
    item_id INT AUTO_INCREMENT PRIMARY KEY,
    order_id INT NOT NULL,
    product_id INT NOT NULL,
    quantity INT NOT NULL,
    unit_price DECIMAL(10,2) NOT NULL,
    subtotal DECIMAL(10,2) NOT NULL,
    FOREIGN KEY (order_id) REFERENCES sales_orders(order_id) ON DELETE CASCADE,
    FOREIGN KEY (product_id) REFERENCES products(product_id),
    INDEX idx_order_id (order_id),
    INDEX idx_product_id (product_id)
);

-- 创建入库单表
CREATE TABLE IF NOT EXISTS purchase_orders (
    purchase_id INT AUTO_INCREMENT PRIMARY KEY,
    order_number VARCHAR(32) NOT NULL UNIQUE,
    supplier_id INT NOT NULL,
    user_id INT NOT NULL,
    total_quantity INT NOT NULL,
    total_amount DECIMAL(10,2) NOT NULL,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (supplier_id) REFERENCES suppliers(supplier_id),
    FOREIGN KEY (user_id) REFERENCES users(user_id),
    INDEX idx_order_number (order_number),
    INDEX idx_supplier_id (supplier_id),
    INDEX idx_create_time (create_time)
);

-- 创建入库明细表
CREATE TABLE IF NOT EXISTS purchase_items (
    item_id INT AUTO_INCREMENT PRIMARY KEY,
    purchase_id INT NOT NULL,
    product_id INT NOT NULL,
    quantity INT NOT NULL,
    unit_cost DECIMAL(10,2) NOT NULL,
    subtotal DECIMAL(10,2) NOT NULL,
    FOREIGN KEY (purchase_id) REFERENCES purchase_orders(purchase_id) ON DELETE CASCADE,
    FOREIGN KEY (product_id) REFERENCES products(product_id),
    INDEX idx_purchase_id (purchase_id),
    INDEX idx_product_id (product_id)
);

-- 插入测试数据
-- 插入商品类别
INSERT INTO categories (category_name, parent_id, description)
VALUES
('食品', NULL, '各类食品'),
('饮料', NULL, '各类饮料'),
('日用品', NULL, '日常生活用品'),
('零食', 1, '各类零食'),
('生鲜', 1, '新鲜食材');

-- 插入供应商
INSERT INTO suppliers (supplier_name, contact_person, phone, address, email)
VALUES
('华润食品有限公司', '王经理', '13800138001', '北京市朝阳区望京SOHO', 'wang@hrfood.com'),
('农夫山泉有限公司', '李经理', '13800138002', '浙江省杭州市西湖区', 'li@nongfu.com');

-- 插入商品数据
INSERT INTO products (product_name, category_id, supplier_id, rfid_tag, price, cost, specification, description)
VALUES
('可口可乐', 2, 1, 'RFID001', 3.50, 2.00, '330ml/罐', '可口可乐碳酸饮料'),
('康师傅红烧牛肉面', 1, 1, 'RFID002', 4.50, 3.00, '120g/桶', '康师傅红烧牛肉面'),
('农夫山泉矿泉水', 2, 2, 'RFID003', 2.00, 1.20, '550ml/瓶', '农夫山泉饮用天然水'),
('奥妙洗衣粉', 3, 1, 'RFID004', 19.90, 15.00, '1.5kg/袋', '奥妙净蓝全效洗衣粉');

-- 插入库存数据
INSERT INTO inventory (product_id, quantity, min_quantity)
VALUES
(1, 100, 20),
(2, 200, 30),
(3, 300, 50),
(4, 50, 10);