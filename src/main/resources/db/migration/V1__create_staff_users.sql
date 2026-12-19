CREATE TABLE staff_users (
    id BIGINT NOT NULL AUTO_INCREMENT,
    email VARCHAR(254) NOT NULL,
    password_hash VARCHAR(100) NOT NULL,
    full_name VARCHAR(150) NOT NULL,
    role VARCHAR(20) NOT NULL,
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP(6) NOT NULL,
    updated_at TIMESTAMP(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_staff_users_email UNIQUE (email),
    CONSTRAINT chk_staff_users_role CHECK (role IN ('ADMIN', 'SALES', 'ACCOUNTS'))
) ENGINE=InnoDB;
