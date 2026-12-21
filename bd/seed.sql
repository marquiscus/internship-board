-- =====================================================================
-- seed.sql · Bolsa de prácticas y empleo EINA
-- Datos de prueba. Las empresas y personas son inventadas.
-- Ejecutar como postgres sobre la BD del proyecto (después de ddl.sql):
--   psql -U postgres -d sisinf_bolsa -f seed.sql
-- Vacía las tablas antes de insertar: se puede ejecutar varias veces.
-- =====================================================================

SET search_path TO bolsa, public;

-- Ampliación de la Práctica 4 (ver ampliacion-p4.sql): centro de cada zona
SET client_min_messages = warning;  -- no mostrar «ya existe» al repetir
ALTER TABLE zona ADD COLUMN IF NOT EXISTS centro geometry(POINT, 4326);

-- Vaciar todo y reiniciar los contadores de los id (vuelven a empezar en 1)
TRUNCATE titulacion, tecnologia, tipo_oferta, zona, usuario, administrador,
         estudiante, empresa, oferta, inscripcion, estudiante_tecnologia,
         oferta_tecnologia, oferta_titulacion
         RESTART IDENTITY;

-- ---------------------------------------------------------------------
-- Catálogos (los id se asignan en el orden en que se insertan)
-- ---------------------------------------------------------------------
INSERT INTO titulacion (nombre) VALUES
    ('Grado en Ingeniería Informática'),                                    -- 1
    ('Grado en Ingeniería de Tecnologías y Servicios de Telecomunicación'), -- 2
    ('Grado en Ingeniería Mecánica'),                                       -- 3
    ('Grado en Ingeniería Electrónica y Automática'),                       -- 4
    ('Grado en Ingeniería de Tecnologías Industriales'),                    -- 5
    ('Grado en Ingeniería en Diseño Industrial y Desarrollo de Producto'),  -- 6
    ('Grado en Estudios en Arquitectura');                                  -- 7

INSERT INTO tecnologia (nombre) VALUES
    ('Java'),        -- 1
    ('Python'),      -- 2
    ('SQL'),         -- 3
    ('JavaScript'),  -- 4
    ('C++'),         -- 5
    ('Docker'),      -- 6
    ('MATLAB'),      -- 7
    ('SolidWorks'),  -- 8
    ('AutoCAD'),     -- 9
    ('PLC');         -- 10

INSERT INTO tipo_oferta (nombre) VALUES
    ('Práctica curricular'),      -- 1
    ('Práctica extracurricular'), -- 2
    ('TFG en empresa'),           -- 3
    ('Beca'),                     -- 4
    ('Empleo junior');            -- 5

-- centro = punto aproximado de la zona: ST_MakePoint(longitud, latitud)
INSERT INTO zona (nombre, centro) VALUES
    ('Zaragoza - Actur',                  ST_SetSRID(ST_MakePoint(-0.8880, 41.6720), 4326)), -- 1
    ('Zaragoza - Centro',                 ST_SetSRID(ST_MakePoint(-0.8790, 41.6510), 4326)), -- 2
    ('Zaragoza - Polígono Malpica',       ST_SetSRID(ST_MakePoint(-0.7950, 41.6600), 4326)), -- 3
    ('Plataforma Logística PLAZA',        ST_SetSRID(ST_MakePoint(-0.9600, 41.6300), 4326)), -- 4
    ('Huesca - Parque Tecnológico Walqa', ST_SetSRID(ST_MakePoint(-0.4470, 42.1170), 4326)); -- 5

-- ---------------------------------------------------------------------
-- Usuarios
-- La contraseña de todos es "bolsa1234", guardada cifrada con PBKDF2
-- (modelo.Contrasenas): cada usuario tiene su propia sal.
-- ---------------------------------------------------------------------
INSERT INTO usuario (correo, contrasena_hash, telefono, rol, estado_validacion, fecha_validacion) VALUES
    ('admin.bolsa@unizar.es', 'pbkdf2$600000$72Ot3SYrayU5QpryEIlcKQ==$Jm4gWt4KrC5ua4Idoj8zUtVf0wfstFAzco+bMxJZ524=', '976000000', 'administrador', 'validado', now());  -- 1

INSERT INTO administrador (id_usuario, nombre) VALUES (1, 'Administración Bolsa EINA');

INSERT INTO usuario (correo, contrasena_hash, telefono, rol, estado_validacion, id_admin_validador, fecha_validacion) VALUES
    ('rrhh@ebrosoftware.es',     'pbkdf2$600000$uxsei5sMmcWaiYcUhkZAVw==$UEiCzY2FcQzFX9oLdHVxVXTkP0d2oMA+ggVhtzSxEAE=', '976111111', 'empresa', 'validado', 1, now() - interval '20 days'), -- 2
    ('empleo@moncayoing.es',     'pbkdf2$600000$t2NGm0FhtOxE4qyDo2551A==$OSKukU0l+Zsq/Wl/2weS8P7CAmPtfSWtnn1xlwE7g0g=', '976222222', 'empresa', 'validado', 1, now() - interval '15 days'), -- 3
    ('talento@pilardigital.es',  'pbkdf2$600000$bkrIwqswVIRyv841Km6M9Q==$Ws/Z4mG86/sDcsLQN2YJ3H6IayEU3hBUQjj3qJBO5UA=', '976333333', 'empresa', 'validado', 1, now() - interval '10 days'); -- 4

INSERT INTO usuario (correo, contrasena_hash, telefono, rol, estado_validacion) VALUES
    ('info@aragonrobotics.es',   'pbkdf2$600000$8vEccAtAj2DjyjfQwrpSPQ==$sxI6ctIVeciuJFMiVx505YW++yw4Xa9aZh9Zys+jeGw=', '976444444', 'empresa', 'pendiente');  -- 5 (sin validar)

INSERT INTO empresa (id_usuario, nombre, cif, sector, descripcion, web) VALUES
    (2, 'Ebro Software S.L.',     'B50000001', 'Desarrollo de software', 'Consultora de desarrollo web y aplicaciones de gestión.', 'https://ebrosoftware.es'),
    (3, 'Moncayo Ingeniería S.A.', 'A50000002', 'Ingeniería mecánica',    'Diseño y fabricación de componentes industriales.',      'https://moncayoing.es'),
    (4, 'Pilar Digital S.L.',     'B50000003', 'Telecomunicaciones',     'Redes, sistemas y ciberseguridad para empresas.',        'https://pilardigital.es'),
    (5, 'Aragón Robotics S.L.',   'B50000004', 'Automatización',         'Robótica y automatización de procesos.',                 NULL);

INSERT INTO usuario (correo, contrasena_hash, rol, estado_validacion, id_admin_validador, fecha_validacion) VALUES
    ('800001@unizar.es', 'pbkdf2$600000$L2p6p9aisFqiBUzt4WvF7A==$ZvnKqu7sbr0MxYGzwKpHbWEFE6zFXYkaJwgFTYoVHTo=', 'estudiante', 'validado', NULL, now()),  -- 6
    ('800002@unizar.es', 'pbkdf2$600000$XetWHHqTf+zdKkjK2KA2vw==$zEv0VwUoB7Fu3tVQ3NH1qXWsleSPKigGNBOM4Tr3jV4=', 'estudiante', 'validado', NULL, now()),  -- 7
    ('800003@unizar.es', 'pbkdf2$600000$gjvvnWLSv/MnBed8QpepxQ==$XzM8U1mBQRshjnEM08tjxmipkQsbA0Z+OEyp1TuV7I0=', 'estudiante', 'validado', NULL, now()),  -- 8
    ('800004@unizar.es', 'pbkdf2$600000$J/ADfnF/5W+ESebDz1Ydvw==$mY5jAc36fQRiWhnHgWdOY9jM/ADzs9jTQ2eeb9QAylI=', 'estudiante', 'validado', NULL, now()),  -- 9
    ('800005@unizar.es', 'pbkdf2$600000$ki0CPSHHtZVTkXziyeucZA==$v2kE2NxPZ/dFqtT2edGy66nkzLqj9qlA/YS5Zzq855w=', 'estudiante', 'validado', NULL, now());  -- 10

-- Titulado que se registra con correo personal: queda pendiente de validar
INSERT INTO usuario (correo, contrasena_hash, rol, estado_validacion) VALUES
    ('laura.gimeno@example.com', 'pbkdf2$600000$lXHh15v+ZVzXBFnOKUAXlQ==$G6mdCnoQBqAn1Gz2ruEak32EixzmgY/u7E5dLGOuZ2w=', 'estudiante', 'pendiente');        -- 11

INSERT INTO estudiante (id_usuario, nombre, apellidos, id_titulacion, situacion, curso, disponibilidad) VALUES
    (6,  'Ana',    'López Martín',    1, 'cursando', 4, 'Tardes'),
    (7,  'Javier', 'Pérez Sanz',      1, 'cursando', 3, 'Mañanas'),
    (8,  'Lucía',  'García Royo',     2, 'cursando', 4, 'Tardes'),
    (9,  'Pablo',  'Navarro Gil',     3, 'cursando', 4, 'Jornada completa en verano'),
    (10, 'Sara',   'Ruiz Lacasta',    4, 'cursando', 2, 'Tardes'),
    (11, 'Laura',  'Gimeno Ferrer',   1, 'titulado', NULL, 'Jornada completa');

INSERT INTO estudiante_tecnologia (id_estudiante, id_tecnologia) VALUES
    (6, 1), (6, 3), (6, 4),        -- Ana: Java, SQL, JavaScript
    (7, 2), (7, 3), (7, 6),        -- Javier: Python, SQL, Docker
    (8, 5), (8, 2),                -- Lucía: C++, Python
    (9, 8), (9, 7),                -- Pablo: SolidWorks, MATLAB
    (10, 10), (10, 5),             -- Sara: PLC, C++
    (11, 1), (11, 4), (11, 6);     -- Laura: Java, JavaScript, Docker

-- ---------------------------------------------------------------------
-- Ofertas (fechas relativas a hoy para que sigan vigentes)
-- Ubicación: ST_MakePoint(longitud, latitud)
-- ---------------------------------------------------------------------
INSERT INTO oferta (id_empresa, id_tipo, id_zona, titulo, descripcion, requisitos,
                    remuneracion, horas_semanales, duracion_meses, modalidad, ubicacion,
                    fecha_publicacion, fecha_limite, estado) VALUES
    -- 1
    (2, 2, 1, 'Prácticas desarrollo backend Java',
     'Desarrollo de servicios web para aplicaciones de gestión.', 'Conocimientos de Java y SQL.',
     600, 20, 6, 'hibrida', ST_SetSRID(ST_MakePoint(-0.8870, 41.6840), 4326),
     CURRENT_DATE - 10, CURRENT_DATE + 30, 'activa'),
    -- 2
    (2, 3, 1, 'TFG: aplicación web de reservas',
     'Trabajo fin de grado en empresa sobre una aplicación web.', 'Estar matriculado del TFG.',
     0, 15, 5, 'presencial', ST_SetSRID(ST_MakePoint(-0.8870, 41.6840), 4326),
     CURRENT_DATE - 5, CURRENT_DATE + 45, 'activa'),
    -- 3
    (3, 1, 3, 'Prácticas de diseño mecánico',
     'Modelado 3D y planos de componentes.', 'Manejo de SolidWorks.',
     450, 25, 4, 'presencial', ST_SetSRID(ST_MakePoint(-0.7950, 41.6600), 4326),
     CURRENT_DATE - 8, CURRENT_DATE + 20, 'activa'),
    -- 4
    (4, 5, NULL, 'Técnico/a junior de redes',
     'Soporte y despliegue de redes para clientes.', 'Titulado/a en Telecomunicación o Informática.',
     1500, 40, 12, 'remoto', NULL,
     CURRENT_DATE - 3, CURRENT_DATE + 60, 'activa'),
    -- 5
    (4, 4, 2, 'Beca en ciberseguridad',
     'Análisis de vulnerabilidades y apoyo al equipo de seguridad.', NULL,
     700, 25, 6, 'hibrida', ST_SetSRID(ST_MakePoint(-0.8790, 41.6500), 4326),
     CURRENT_DATE - 2, CURRENT_DATE + 40, 'activa'),
    -- 6 (ya cerrada)
    (3, 2, 4, 'Prácticas en automatización de almacén',
     'Programación de autómatas en una planta logística.', 'Conocimientos de PLC.',
     500, 20, 3, 'presencial', ST_SetSRID(ST_MakePoint(-0.9600, 41.6300), 4326),
     CURRENT_DATE - 60, CURRENT_DATE - 30, 'cerrada');

INSERT INTO oferta_tecnologia (id_oferta, id_tecnologia) VALUES
    (1, 1), (1, 3),          -- Java, SQL
    (2, 4), (2, 3),          -- JavaScript, SQL
    (3, 8), (3, 9),          -- SolidWorks, AutoCAD
    (4, 2), (4, 6),          -- Python, Docker
    (5, 2), (5, 5),          -- Python, C++
    (6, 10);                 -- PLC

INSERT INTO oferta_titulacion (id_oferta, id_titulacion) VALUES
    (1, 1),
    (2, 1),
    (3, 3), (3, 6),
    (4, 1), (4, 2),
    (5, 1), (5, 2),
    (6, 4), (6, 5);

-- ---------------------------------------------------------------------
-- Inscripciones
-- ---------------------------------------------------------------------
INSERT INTO inscripcion (id_estudiante, id_oferta, fecha_inscripcion, estado) VALUES
    (6, 1, now() - interval '8 days', 'activa'),
    (7, 1, now() - interval '6 days', 'activa'),
    (6, 2, now() - interval '3 days', 'activa'),
    (9, 3, now() - interval '5 days', 'activa'),
    (8, 5, now() - interval '1 day',  'activa'),
    (7, 5, now() - interval '1 day',  'cancelada'),
    (10, 6, now() - interval '45 days', 'activa');

-- ---------------------------------------------------------------------
-- Comprobación rápida
-- ---------------------------------------------------------------------
SELECT 'usuarios' AS tabla, count(*) FROM usuario
UNION ALL SELECT 'ofertas', count(*) FROM oferta
UNION ALL SELECT 'inscripciones', count(*) FROM inscripcion;
