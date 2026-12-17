CREATE DATABASE IF NOT EXISTS aquasur_db
    DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;

USE aquasur_db;

CREATE TABLE IF NOT EXISTS clientes (
                                        rut VARCHAR(10) NOT NULL,
    nombres VARCHAR(100) NOT NULL,
    apellidos VARCHAR(100) NOT NULL,
    telefono VARCHAR(20) NOT NULL,
    correo VARCHAR(150) NOT NULL,
    PRIMARY KEY (rut)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE IF NOT EXISTS ordenes (
                                       codigo INT NOT NULL AUTO_INCREMENT,
                                       rut_cliente VARCHAR(10) NOT NULL,
    fecha_ingreso DATE NOT NULL,
    tipo_servicio ENUM('POR_PESO', 'EN_SECO') NOT NULL,
    modalidad ENUM('NORMAL', 'EXPRES') NOT NULL,
    estado ENUM('PENDIENTE', 'ENTREGADA')
    NOT NULL DEFAULT 'PENDIENTE',
    peso DECIMAL(12,3) NULL,
    categoria ENUM('CAMISA', 'PANTALON', 'CHAQUETA', 'ABRIGO') NULL,
    cantidad INT NULL,

    PRIMARY KEY (codigo),

    CONSTRAINT fk_orden_cliente
    FOREIGN KEY (rut_cliente)
    REFERENCES clientes(rut)
    ON DELETE RESTRICT
    ON UPDATE RESTRICT,

    CONSTRAINT chk_datos_servicio CHECK (
(
                                            tipo_servicio = 'POR_PESO'
                                            AND peso IS NOT NULL
                                            AND peso >= 1
                                            AND categoria IS NULL
                                            AND cantidad IS NULL
)
    OR
(
    tipo_servicio = 'EN_SECO'
    AND peso IS NULL
    AND categoria IS NOT NULL
    AND cantidad IS NOT NULL
    AND cantidad > 0
)
    )
    ) ENGINE=InnoDB
    DEFAULT CHARSET=utf8mb4
    COLLATE=utf8mb4_general_ci;
