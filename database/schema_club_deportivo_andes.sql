CREATE DATABASE IF NOT EXISTS club_deportivo_andes
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE club_deportivo_andes;

CREATE TABLE IF NOT EXISTS socio (
                                     rut VARCHAR(12) NOT NULL,
    nombre_completo VARCHAR(120) NOT NULL,
    telefono CHAR(9) NOT NULL,
    CONSTRAINT pk_socio PRIMARY KEY (rut),
    CONSTRAINT chk_socio_telefono CHECK (telefono REGEXP '^[0-9]{9}$')
    ) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS reserva (
                                       codigo VARCHAR(8) NOT NULL,
    rut_socio VARCHAR(12) NOT NULL,
    tipo_reserva ENUM('CANCHA', 'SALA') NOT NULL,
    duracion_horas INT NOT NULL,
    estado ENUM('Pendiente', 'Confirmada', 'Completada', 'Cancelada') NOT NULL DEFAULT 'Pendiente',
    costo_calculado DECIMAL(10, 2) NOT NULL,
    fecha_registro DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_reserva PRIMARY KEY (codigo),
    CONSTRAINT fk_reserva_socio FOREIGN KEY (rut_socio)
    REFERENCES socio (rut)
    ON UPDATE CASCADE
    ON DELETE RESTRICT,
    CONSTRAINT chk_reserva_codigo CHECK (codigo REGEXP '^RES-[0-9]{4}$'),
    CONSTRAINT chk_reserva_duracion CHECK (duracion_horas BETWEEN 1 AND 8),
    CONSTRAINT chk_reserva_costo CHECK (costo_calculado >= 0)
    ) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS reserva_cancha (
                                              codigo_reserva VARCHAR(8) NOT NULL,
    superficie ENUM('Pasto', 'Arcilla', 'Sintetica') NOT NULL,
    requiere_iluminacion BOOLEAN NOT NULL,
    CONSTRAINT pk_reserva_cancha PRIMARY KEY (codigo_reserva),
    CONSTRAINT fk_cancha_reserva FOREIGN KEY (codigo_reserva)
    REFERENCES reserva (codigo)
    ON UPDATE CASCADE
    ON DELETE CASCADE
    ) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS reserva_sala (
                                            codigo_reserva VARCHAR(8) NOT NULL,
    disciplina ENUM('Yoga', 'Spinning', 'Funcional') NOT NULL,
    aforo_maximo INT NOT NULL,
    CONSTRAINT pk_reserva_sala PRIMARY KEY (codigo_reserva),
    CONSTRAINT fk_sala_reserva FOREIGN KEY (codigo_reserva)
    REFERENCES reserva (codigo)
    ON UPDATE CASCADE
    ON DELETE CASCADE,
    CONSTRAINT chk_sala_aforo CHECK (aforo_maximo BETWEEN 5 AND 40)
    ) ENGINE=InnoDB;

CREATE INDEX idx_reserva_rut_socio ON reserva (rut_socio);
CREATE INDEX idx_reserva_tipo_estado ON reserva (tipo_reserva, estado);