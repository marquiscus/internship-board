-- =====================================================================
-- init.sql · Bolsa de prácticas y empleo EINA
-- Crea el usuario de la aplicación y la base de datos del proyecto.
-- =====================================================================

CREATE USER bolsa_app WITH PASSWORD 'bolsa_app';

CREATE DATABASE sisinf_bolsa;

GRANT CONNECT ON DATABASE sisinf_bolsa TO bolsa_app;
