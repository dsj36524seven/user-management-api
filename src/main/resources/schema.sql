-- User Management API - Database Schema
-- Run this script to initialise the database

CREATE TABLE IF NOT EXISTS users (
    user_id      UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_firstname VARCHAR(100)  NOT NULL,
    user_surname   VARCHAR(100)  NOT NULL,
    user_email     VARCHAR(255)  NOT NULL UNIQUE,
    user_phone     VARCHAR(20)   UNIQUE,
    password       VARCHAR(255)  NOT NULL,
    role           VARCHAR(20)   NOT NULL DEFAULT 'USER',
    created_at     TIMESTAMP     NOT NULL DEFAULT NOW(),
    updated_at     TIMESTAMP     NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_users_email ON users(user_email);
CREATE INDEX IF NOT EXISTS idx_users_phone ON users(user_phone);
