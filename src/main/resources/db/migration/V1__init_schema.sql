-- =============================================
-- V1: Initial Schema — Storage Management System
-- =============================================

-- Roles lookup table
CREATE TABLE roles (
    id   BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL UNIQUE
) ENGINE=InnoDB;

-- Permissions lookup table (extensible without schema change)
CREATE TABLE permissions (
    id   BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE
) ENGINE=InnoDB;

-- Join: role ↔ permission
CREATE TABLE role_permissions (
    role_id       BIGINT NOT NULL,
    permission_id BIGINT NOT NULL,
    PRIMARY KEY (role_id, permission_id),
    FOREIGN KEY (role_id)       REFERENCES roles(id)       ON DELETE CASCADE,
    FOREIGN KEY (permission_id) REFERENCES permissions(id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- Users
CREATE TABLE users (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    username   VARCHAR(100) NOT NULL UNIQUE,
    email      VARCHAR(255) NOT NULL UNIQUE,
    password   VARCHAR(255) NOT NULL,
    enabled    BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    INDEX idx_users_username (username),
    INDEX idx_users_email    (email)
) ENGINE=InnoDB;

-- Join: user ↔ role
CREATE TABLE user_roles (
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    PRIMARY KEY (user_id, role_id),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (role_id) REFERENCES roles(id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- Reservations
CREATE TABLE reservations (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    item_id    VARCHAR(255)  NOT NULL,
    user_id    BIGINT        NOT NULL,
    status     VARCHAR(20)   NOT NULL DEFAULT 'CREATED',
    start_date DATETIME      NOT NULL,
    end_date   DATETIME      NOT NULL,
    notes      TEXT,
    version    INT           NOT NULL DEFAULT 0,
    created_at DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,

    INDEX idx_reservations_item_id    (item_id),
    INDEX idx_reservations_user_id    (user_id),
    INDEX idx_reservations_status     (status),
    INDEX idx_reservations_dates      (item_id, start_date, end_date)
) ENGINE=InnoDB;

-- Orders
CREATE TABLE orders (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    item_id    VARCHAR(255)  NOT NULL,
    user_id    BIGINT        NOT NULL,
    status     VARCHAR(20)   NOT NULL DEFAULT 'CREATED',
    quantity   INT           NOT NULL DEFAULT 1,
    notes      TEXT,
    created_at DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,

    INDEX idx_orders_item_id  (item_id),
    INDEX idx_orders_user_id  (user_id),
    INDEX idx_orders_status   (status)
) ENGINE=InnoDB;

-- Audit logs
CREATE TABLE audit_logs (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id      BIGINT       NOT NULL,
    action       VARCHAR(100) NOT NULL,
    entity_type  VARCHAR(100) NOT NULL,
    entity_id    VARCHAR(255) NOT NULL,
    timestamp    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    before_state JSON,
    after_state  JSON,

    INDEX idx_audit_user_id     (user_id),
    INDEX idx_audit_entity      (entity_type, entity_id),
    INDEX idx_audit_timestamp   (timestamp)
) ENGINE=InnoDB;

-- Refresh tokens
CREATE TABLE refresh_tokens (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    token       VARCHAR(512)  NOT NULL UNIQUE,
    user_id     BIGINT        NOT NULL,
    expiry_date DATETIME      NOT NULL,

    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,

    INDEX idx_refresh_token (token)
) ENGINE=InnoDB;

-- =============================================
-- Seed data: Roles & Permissions
-- =============================================

INSERT INTO roles (name) VALUES ('ADMIN'), ('USER');

INSERT INTO permissions (name) VALUES
    ('ITEM_CREATE'),
    ('ITEM_UPDATE'),
    ('ITEM_DELETE'),
    ('RESERVATION_CREATE'),
    ('RESERVATION_UPDATE'),
    ('RESERVATION_DELETE'),
    ('ORDER_CREATE'),
    ('ORDER_UPDATE'),
    ('ORDER_DELETE'),
    ('EXPORT_DATA');

-- Grant ALL permissions to ADMIN role
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM roles r
CROSS JOIN permissions p
WHERE r.name = 'ADMIN';
