-- =====================================================================
-- ampliacion-p4.sql · Bolsa de prácticas y empleo EINA
-- Cambio en el esquema de la Práctica 3 hecho en la Práctica 4:
-- cada zona guarda su punto central, para calcular a qué distancia de la
-- EINA está una oferta que no tiene coordenadas propias (las publicadas
-- desde el formulario solo indican la zona).
-- Ejecutar una vez como postgres (seed.sql también lo aplica si falta):
--   psql -U postgres -d sisinf_bolsa -f ampliacion-p4.sql
-- =====================================================================

SET search_path TO bolsa, public;   -- PostGIS está instalado en el esquema bolsa (ver ddl.sql)

ALTER TABLE zona ADD COLUMN IF NOT EXISTS centro geometry(POINT, 4326);
