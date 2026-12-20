-- Oracle DDL for community service
CREATE TABLE communities (
    id RAW(16) PRIMARY KEY,
    name VARCHAR2(150) NOT NULL UNIQUE,
    code VARCHAR2(80) NOT NULL UNIQUE,
    city VARCHAR2(100),
    address VARCHAR2(300),
    active NUMBER(1) NOT NULL
);

CREATE TABLE users (
    id RAW(16) PRIMARY KEY,
    tenant_id RAW(16) NOT NULL,
    email VARCHAR2(320) NOT NULL UNIQUE,
    full_name VARCHAR2(150) NOT NULL,
    phone_number VARCHAR2(30),
    villa_id RAW(16),
    password_hash VARCHAR2(100) NOT NULL,
    role VARCHAR2(40) NOT NULL,
    enabled NUMBER(1) NOT NULL,
    CONSTRAINT uk_users_tenant_email UNIQUE (tenant_id, email)
);

CREATE INDEX idx_users_tenant_phone ON users (tenant_id, phone_number);

CREATE TABLE visitor_passes (
    id RAW(16) PRIMARY KEY,
    tenant_id RAW(16) NOT NULL,
    resident_id RAW(16) NOT NULL,
    visitor_name VARCHAR2(150) NOT NULL,
    villa_number VARCHAR2(30),
    apartment_details VARCHAR2(200),
    valid_from TIMESTAMP NOT NULL,
    valid_until TIMESTAMP NOT NULL,
    qr_token VARCHAR2(100) NOT NULL UNIQUE,
    status VARCHAR2(20) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    approved_at TIMESTAMP,
    used_at TIMESTAMP,
    revoked_at TIMESTAMP
);
