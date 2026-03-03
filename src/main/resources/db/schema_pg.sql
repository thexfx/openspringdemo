-- 企业网上银行系统数据库初始化脚本

-- 用户表
CREATE TABLE IF NOT EXISTS users (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    real_name VARCHAR(50),
    phone VARCHAR(20),
    email VARCHAR(100),
    role VARCHAR(20) NOT NULL DEFAULT 'OPERATOR',
    status SMALLINT NOT NULL DEFAULT 1,
    last_login_time TIMESTAMP,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 企业账户表
CREATE TABLE IF NOT EXISTS accounts (
    id BIGSERIAL PRIMARY KEY,
    account_no VARCHAR(20) NOT NULL UNIQUE,
    account_name VARCHAR(100) NOT NULL,
    company_name VARCHAR(200),
    balance DECIMAL(18,2) NOT NULL DEFAULT 0.00,
    frozen_amount DECIMAL(18,2) NOT NULL DEFAULT 0.00,
    currency VARCHAR(10) NOT NULL DEFAULT 'CNY',
    account_type VARCHAR(20) NOT NULL DEFAULT 'BASIC',
    status SMALLINT NOT NULL DEFAULT 1,
    daily_limit DECIMAL(18,2) NOT NULL DEFAULT 5000000.00,
    single_limit DECIMAL(18,2) NOT NULL DEFAULT 1000000.00,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 交易记录表
CREATE TABLE IF NOT EXISTS transactions (
    id BIGSERIAL PRIMARY KEY,
    transaction_no VARCHAR(32) NOT NULL UNIQUE,
    account_id BIGINT NOT NULL,
    transaction_type VARCHAR(20) NOT NULL,
    amount DECIMAL(18,2) NOT NULL,
    balance_before DECIMAL(18,2) NOT NULL,
    balance_after DECIMAL(18,2) NOT NULL,
    counter_account_no VARCHAR(20),
    counter_account_name VARCHAR(100),
    purpose VARCHAR(500),
    status SMALLINT NOT NULL DEFAULT 1,
    operator_id BIGINT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 转账订单表
CREATE TABLE IF NOT EXISTS transfer_orders (
    id BIGSERIAL PRIMARY KEY,
    order_no VARCHAR(32) NOT NULL UNIQUE,
    from_account_id BIGINT NOT NULL,
    from_account_no VARCHAR(20) NOT NULL,
    to_account_no VARCHAR(20) NOT NULL,
    to_account_name VARCHAR(100) NOT NULL,
    to_bank_name VARCHAR(100),
    amount DECIMAL(18,2) NOT NULL,
    purpose VARCHAR(500),
    status SMALLINT NOT NULL DEFAULT 1,
    applicant_id BIGINT NOT NULL,
    approver_id BIGINT,
    approve_time TIMESTAMP,
    remark VARCHAR(500),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 操作日志表
CREATE TABLE IF NOT EXISTS operation_logs (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL,
    username VARCHAR(50) NOT NULL,
    operation VARCHAR(50) NOT NULL,
    module VARCHAR(50) NOT NULL,
    description VARCHAR(500),
    ip_address VARCHAR(50),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 创建索引
CREATE INDEX idx_transactions_account_id ON transactions(account_id);
CREATE INDEX idx_transactions_created_at ON transactions(created_at);
CREATE INDEX idx_transactions_type ON transactions(transaction_type);
CREATE INDEX idx_transfer_orders_status ON transfer_orders(status);
CREATE INDEX idx_transfer_orders_created_at ON transfer_orders(created_at);
CREATE INDEX idx_operation_logs_user_id ON operation_logs(user_id);
CREATE INDEX idx_operation_logs_created_at ON operation_logs(created_at);

-- 初始化管理员用户 (密码: admin123, MD5加密后)
INSERT INTO users (username, password, real_name, phone, email, role, status) VALUES
('admin', '0192023a7bbd73250516f069df18b500', '系统管理员', '13800138000', 'admin@example.com', 'ADMIN', 1);

INSERT INTO users (username, password, real_name, phone, email, role, status) VALUES
('manager', '0192023a7bbd73250516f069df18b500', '财务主管', '13800138001', 'manager@example.com', 'MANAGER', 1);

INSERT INTO users (username, password, real_name, phone, email, role, status) VALUES
('operator', '0192023a7bbd73250516f069df18b500', '操作员', '13800138002', 'operator@example.com', 'OPERATOR', 1);

-- 初始化企业账户
INSERT INTO accounts (account_no, account_name, company_name, balance, frozen_amount, currency, account_type, status, daily_limit, single_limit) VALUES
('6222000000000001', '基本存款账户', '示例科技有限公司', 10000000.00, 0.00, 'CNY', 'BASIC', 1, 5000000.00, 1000000.00);

INSERT INTO accounts (account_no, account_name, company_name, balance, frozen_amount, currency, account_type, status, daily_limit, single_limit) VALUES
('6222000000000002', '一般存款账户', '示例科技有限公司', 5000000.00, 0.00, 'CNY', 'GENERAL', 1, 3000000.00, 500000.00);

-- 初始化测试交易记录
INSERT INTO transactions (transaction_no, account_id, transaction_type, amount, balance_before, balance_after, counter_account_no, counter_account_name, purpose, status, operator_id) VALUES
('TXN202401010001', 1, 'TRANSFER_IN', 100000.00, 9900000.00, 10000000.00, '6222000000000003', '客户A公司', '货款收入', 1, 1);

INSERT INTO transactions (transaction_no, account_id, transaction_type, amount, balance_before, balance_after, counter_account_no, counter_account_name, purpose, status, operator_id) VALUES
('TXN202401010002', 1, 'DEPOSIT', 50000.00, 9950000.00, 10000000.00, NULL, NULL, '现金存入', 1, 1);