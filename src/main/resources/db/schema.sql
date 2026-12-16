CREATE DATABASE IF NOT EXISTS vineta_cine_db
    CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE vineta_cine_db;

CREATE TABLE IF NOT EXISTS proveedor (
    id       INT AUTO_INCREMENT PRIMARY KEY,
    rut      VARCHAR(10)  NOT NULL UNIQUE,
    nombre   VARCHAR(100) NOT NULL,
    telefono VARCHAR(9)   NOT NULL,
    correo   VARCHAR(100) NOT NULL
);

CREATE TABLE IF NOT EXISTS articulo (
    codigo           VARCHAR(7)  PRIMARY KEY,
    titulo           VARCHAR(80) NOT NULL,
    anio             INT         NOT NULL,
    estado           VARCHAR(20) NOT NULL,
    tipo             VARCHAR(10) NOT NULL,
    proveedor_id     INT         NOT NULL,
    paginas          INT         NULL,
    formato_comic    VARCHAR(20) NULL,
    duracion         INT         NULL,
    formato_pelicula VARCHAR(20) NULL,

    CONSTRAINT fk_articulo_proveedor FOREIGN KEY (proveedor_id)
        REFERENCES proveedor(id)
        ON DELETE RESTRICT ON UPDATE CASCADE,

    CONSTRAINT chk_articulo_tipo CHECK (tipo IN ('COMIC', 'PELICULA')),
    CONSTRAINT chk_articulo_estado CHECK
        (estado IN ('ENCARGADO', 'EN_BODEGA', 'EN_VITRINA', 'VENDIDO')),
    CONSTRAINT chk_articulo_datos_tipo CHECK (
        (tipo = 'COMIC' AND paginas IS NOT NULL AND formato_comic IS NOT NULL
            AND duracion IS NULL AND formato_pelicula IS NULL)
        OR
        (tipo = 'PELICULA' AND duracion IS NOT NULL AND formato_pelicula IS NOT NULL
            AND paginas IS NULL AND formato_comic IS NULL)
    ),

    INDEX idx_articulo_tipo_estado (tipo, estado),
    INDEX idx_articulo_proveedor (proveedor_id)
);

INSERT IGNORE INTO proveedor (id, rut, nombre, telefono, correo) VALUES
    (1, '11111111-1', 'Distribuidora Nova', '912345678', 'contacto@nova.cl'),
    (2, '22222222-2', 'Comics del Sur',     '923456789', 'ventas@comicsdelsur.cl'),
    (3, '33333333-3', 'Cine Clásico',       '934567890', 'pedidos@cineclasico.cl');

INSERT IGNORE INTO articulo
    (codigo, titulo, anio, estado, tipo, proveedor_id, paginas, formato_comic, duracion, formato_pelicula) VALUES
    ('CO-0001', 'El Héroe de Neón',      2020, 'EN_VITRINA', 'COMIC',    2, 120, 'TAPA_DURA',   NULL, NULL),
    ('CO-0002', 'Sombras de la Ciudad',  2018, 'EN_BODEGA',  'COMIC',    2,  80, 'TAPA_BLANDA', NULL, NULL),
    ('CO-0003', 'Aventuras de Luma',     2022, 'ENCARGADO',  'COMIC',    1, 200, 'GRAPA',       NULL, NULL),
    ('PE-0001', 'El Último Proyector',   1999, 'EN_VITRINA', 'PELICULA', 3, NULL, NULL, 120, 'DVD'),
    ('PE-0002', 'Estación Orión',        2015, 'VENDIDO',    'PELICULA', 3, NULL, NULL, 165, 'BLU_RAY'),
    ('PE-0003', 'Viaje a Marte',         2024, 'EN_BODEGA',  'PELICULA', 1, NULL, NULL, 180, 'CUATRO_K');