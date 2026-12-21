-- =====================================================================
-- ddl.sql · Bolsa de prácticas y empleo EINA
-- Esquema, PostGIS, tablas, índices y permisos del usuario de la app.
-- =====================================================================

CREATE SCHEMA IF NOT EXISTS bolsa;
CREATE EXTENSION IF NOT EXISTS postgis WITH SCHEMA bolsa;
SET search_path TO bolsa, public;

-- Borrado previo 
DROP TABLE IF EXISTS bolsa.oferta_titulacion;
DROP TABLE IF EXISTS bolsa.oferta_tecnologia;
DROP TABLE IF EXISTS bolsa.estudiante_tecnologia;
DROP TABLE IF EXISTS bolsa.inscripcion;
DROP TABLE IF EXISTS bolsa.oferta;
DROP TABLE IF EXISTS bolsa.estudiante;
DROP TABLE IF EXISTS bolsa.empresa;
DROP TABLE IF EXISTS bolsa.usuario CASCADE;   -- CASCADE: hay referencia circular con administrador
DROP TABLE IF EXISTS bolsa.administrador;
DROP TABLE IF EXISTS bolsa.zona;
DROP TABLE IF EXISTS bolsa.tipo_oferta;
DROP TABLE IF EXISTS bolsa.tecnologia;
DROP TABLE IF EXISTS bolsa.titulacion;


-- Catálogos
CREATE TABLE bolsa.titulacion (
    id_titulacion serial PRIMARY KEY,
    nombre        varchar(150) NOT NULL UNIQUE
);

CREATE TABLE bolsa.tecnologia (
    id_tecnologia serial PRIMARY KEY,
    nombre        varchar(60) NOT NULL UNIQUE
);

CREATE TABLE bolsa.tipo_oferta (
    id_tipo serial PRIMARY KEY,
    nombre  varchar(60) NOT NULL UNIQUE
);

CREATE TABLE bolsa.zona (
    id_zona serial PRIMARY KEY,
    nombre  varchar(100) NOT NULL UNIQUE
);


-- Jerarquía: USUARIO y sus subclases (una tabla por clase)
CREATE TABLE bolsa.usuario (
    id_usuario         serial PRIMARY KEY,
    correo             varchar(254) NOT NULL UNIQUE,
    contrasena_hash    varchar(255) NOT NULL,      -- nunca la contraseña en claro
    telefono           varchar(20),
    rol                varchar(15)  NOT NULL
                       CHECK (rol IN ('estudiante', 'empresa', 'administrador')),
    estado_validacion  varchar(15)  NOT NULL DEFAULT 'pendiente'
                       CHECK (estado_validacion IN ('pendiente', 'validado', 'rechazado')),
    fecha_registro     timestamp    NOT NULL DEFAULT now(),
    id_admin_validador integer,                    -- relación "valida" (FK más abajo)
    fecha_validacion   timestamp
);

CREATE TABLE bolsa.administrador (
    id_usuario integer PRIMARY KEY REFERENCES bolsa.usuario(id_usuario),
    nombre     varchar(100) NOT NULL
);

-- Se añade ahora porque administrador no existía al crear usuario
ALTER TABLE bolsa.usuario
    ADD CONSTRAINT usuario_validador_fk
    FOREIGN KEY (id_admin_validador) REFERENCES bolsa.administrador(id_usuario);

CREATE TABLE bolsa.estudiante (
    id_usuario     integer PRIMARY KEY REFERENCES bolsa.usuario(id_usuario),
    nombre         varchar(100) NOT NULL,
    apellidos      varchar(150) NOT NULL,
    id_titulacion  integer NOT NULL REFERENCES bolsa.titulacion(id_titulacion),  -- "cursa"
    situacion      varchar(10)  NOT NULL CHECK (situacion IN ('cursando', 'titulado')),
    curso          integer CHECK (curso BETWEEN 1 AND 6),      -- vacío si está titulado
    disponibilidad varchar(100)
);

CREATE TABLE bolsa.empresa (
    id_usuario  integer PRIMARY KEY REFERENCES bolsa.usuario(id_usuario),
    nombre      varchar(150) NOT NULL,
    cif         varchar(9)   NOT NULL UNIQUE,
    sector      varchar(100),
    descripcion text,
    web         varchar(255)
);


-- OFERTA
CREATE TABLE bolsa.oferta (
    id_oferta         serial PRIMARY KEY,
    id_empresa        integer NOT NULL REFERENCES bolsa.empresa(id_usuario),   -- "publica"
    id_tipo           integer NOT NULL REFERENCES bolsa.tipo_oferta(id_tipo),  -- "es de tipo"
    id_zona           integer REFERENCES bolsa.zona(id_zona),                  -- "se ubica en" (opcional)
    titulo            varchar(150) NOT NULL,
    descripcion       text         NOT NULL,
    requisitos        text,
    remuneracion      numeric(8,2) NOT NULL CHECK (remuneracion >= 0),  -- €/mes, 0 = no remunerada
    horas_semanales   integer      NOT NULL CHECK (horas_semanales BETWEEN 1 AND 40),
    duracion_meses    integer      NOT NULL CHECK (duracion_meses BETWEEN 1 AND 36),
    modalidad         varchar(12)  NOT NULL CHECK (modalidad IN ('presencial', 'hibrida', 'remoto')),
    ubicacion         geometry(POINT, 4326),
    fecha_publicacion date         NOT NULL DEFAULT CURRENT_DATE,
    fecha_limite      date         NOT NULL,
    estado            varchar(10)  NOT NULL DEFAULT 'activa' CHECK (estado IN ('activa', 'cerrada')),
    CHECK (fecha_limite >= fecha_publicacion)
);


-- Relaciones N:M
CREATE TABLE bolsa.inscripcion (                         -- "se inscribe"
    id_estudiante     integer     NOT NULL REFERENCES bolsa.estudiante(id_usuario),
    id_oferta         integer     NOT NULL REFERENCES bolsa.oferta(id_oferta),
    fecha_inscripcion timestamp   NOT NULL DEFAULT now(),
    estado            varchar(10) NOT NULL DEFAULT 'activa' CHECK (estado IN ('activa', 'cancelada')),
    PRIMARY KEY (id_estudiante, id_oferta)   -- impide inscribirse dos veces en la misma oferta
);

CREATE TABLE bolsa.estudiante_tecnologia (               -- "domina"
    id_estudiante integer NOT NULL REFERENCES bolsa.estudiante(id_usuario),
    id_tecnologia integer NOT NULL REFERENCES bolsa.tecnologia(id_tecnologia),
    PRIMARY KEY (id_estudiante, id_tecnologia)
);

CREATE TABLE bolsa.oferta_tecnologia (                   -- "requiere"
    id_oferta     integer NOT NULL REFERENCES bolsa.oferta(id_oferta),
    id_tecnologia integer NOT NULL REFERENCES bolsa.tecnologia(id_tecnologia),
    PRIMARY KEY (id_oferta, id_tecnologia)
);

CREATE TABLE bolsa.oferta_titulacion (                   -- "se dirige a"
    id_oferta     integer NOT NULL REFERENCES bolsa.oferta(id_oferta),
    id_titulacion integer NOT NULL REFERENCES bolsa.titulacion(id_titulacion),
    PRIMARY KEY (id_oferta, id_titulacion)
);


-- Índices sobre las claves ajenas usadas en los JOIN
-- (las claves primarias ya tienen índice automáticamente)
CREATE INDEX usuario_validador_idx     ON bolsa.usuario (id_admin_validador);
CREATE INDEX estudiante_titulacion_idx ON bolsa.estudiante (id_titulacion);
CREATE INDEX oferta_empresa_idx        ON bolsa.oferta (id_empresa);
CREATE INDEX oferta_tipo_idx           ON bolsa.oferta (id_tipo);
CREATE INDEX oferta_zona_idx           ON bolsa.oferta (id_zona);
CREATE INDEX inscripcion_oferta_idx    ON bolsa.inscripcion (id_oferta);
CREATE INDEX est_tec_tecnologia_idx    ON bolsa.estudiante_tecnologia (id_tecnologia);
CREATE INDEX of_tec_tecnologia_idx     ON bolsa.oferta_tecnologia (id_tecnologia);
CREATE INDEX of_tit_titulacion_idx     ON bolsa.oferta_titulacion (id_titulacion);


-- Permisos: la aplicación solo puede leer y modificar datos,
-- no crear ni borrar tablas.
GRANT USAGE ON SCHEMA bolsa TO bolsa_app;
GRANT SELECT, INSERT, UPDATE, DELETE ON ALL TABLES IN SCHEMA bolsa TO bolsa_app;
GRANT USAGE, SELECT ON ALL SEQUENCES IN SCHEMA bolsa TO bolsa_app;
