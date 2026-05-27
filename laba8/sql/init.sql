-- Скрипт инициализации схемы БД
-- Выполняется автоматически при старте сервера через DatabaseManager.initSchema()
-- Но можно выполнить вручную:

CREATE TABLE IF NOT EXISTS users (
    id       SERIAL PRIMARY KEY,
    login    VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(64)  NOT NULL  -- SHA-256 хеш
);

CREATE SEQUENCE IF NOT EXISTS study_groups_id_seq START 1;

CREATE TABLE IF NOT EXISTS study_groups (
    id                  BIGINT PRIMARY KEY DEFAULT nextval('study_groups_id_seq'),
    name                VARCHAR(255) NOT NULL,
    coord_x             BIGINT NOT NULL,
    coord_y             DOUBLE PRECISION NOT NULL,
    creation_date       TIMESTAMPTZ NOT NULL,
    students_count      INT NOT NULL,
    should_be_expelled  BIGINT NOT NULL,
    form_of_education   VARCHAR(50),
    semester_enum       VARCHAR(50) NOT NULL,
    admin_name          VARCHAR(255),
    admin_weight        BIGINT,
    admin_nationality   VARCHAR(50),
    owner_login         VARCHAR(100) NOT NULL REFERENCES users(login)
);
