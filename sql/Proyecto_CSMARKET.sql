-- =====================================================================
-- CS_MARKET: script de creación de la base de datos
-- Motor: MySQL 8 (también vale en MariaDB 10.5 o superior)
--
-- Cómo ejecutarlo (una sola vez):
--   · MySQL Workbench: File > Open SQL Script > este archivo > rayo ⚡
--   · Consola:  mysql -u root -p < sql/Proyecto_CSMARKET.sql
-- Se puede volver a ejecutar sin miedo: usa IF NOT EXISTS y no borra nada.
-- =====================================================================

-- 1) La base de datos. utf8mb4 para que se guarden bien tildes, ñ y el ★ de los cuchillos.
CREATE DATABASE IF NOT EXISTS Proyecto_CSMARKET
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE Proyecto_CSMARKET;

-- 2) Tabla de usuarios.
--    La contraseña NUNCA se guarda tal cual: guardamos un hash PBKDF2 con sal
--    (lo calcula la clase util.Contrasenas en Java). Ejemplo de lo que queda guardado:
--    pbkdf2_sha256$600000$<sal en Base64>$<hash en Base64>
CREATE TABLE IF NOT EXISTS usuarios (
    id              INT UNSIGNED  NOT NULL AUTO_INCREMENT,
    nombre_usuario  VARCHAR(30)   NOT NULL,
    email           VARCHAR(100)  NOT NULL,
    password_hash   VARCHAR(255)  NOT NULL,
    fecha_registro  DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT uq_usuarios_nombre UNIQUE (nombre_usuario),
    CONSTRAINT uq_usuarios_email  UNIQUE (email)
) ENGINE = InnoDB;

-- 3) (Opcional, recomendado) Un usuario de MySQL solo para la aplicación,
--    en vez de conectar con root. Si lo usas, pon estos datos en config.properties.
--    Cambia 'cambia_esta_clave' por una contraseña tuya antes de ejecutarlo.
-- CREATE USER IF NOT EXISTS 'csmarket_app'@'localhost' IDENTIFIED BY 'cambia_esta_clave';
-- GRANT SELECT, INSERT, UPDATE, DELETE ON Proyecto_CSMARKET.* TO 'csmarket_app'@'localhost';
