USE club_deportivo_andes;

DROP TABLE IF EXISTS reserva_sala;
DROP TABLE IF EXISTS reserva_cancha;
DROP TABLE IF EXISTS reserva;
DROP TABLE IF EXISTS socio;

CREATE TABLE socio (
                       rut VARCHAR(12) NOT NULL,
                       nombre_completo VARCHAR(120) NOT NULL,
                       telefono CHAR(9) NOT NULL,
                       CONSTRAINT pk_socio PRIMARY KEY (rut)
) ENGINE=InnoDB;

CREATE TABLE reserva (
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
                             ON DELETE RESTRICT
) ENGINE=InnoDB;

CREATE TABLE reserva_cancha (
                                codigo_reserva VARCHAR(8) NOT NULL,
                                nombre_cancha VARCHAR(80) NOT NULL,
                                requiere_iluminacion BOOLEAN NOT NULL,
                                CONSTRAINT pk_reserva_cancha PRIMARY KEY (codigo_reserva),
                                CONSTRAINT fk_cancha_reserva FOREIGN KEY (codigo_reserva)
                                    REFERENCES reserva (codigo)
                                    ON UPDATE CASCADE
                                    ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE reserva_sala (
                              codigo_reserva VARCHAR(8) NOT NULL,
                              nombre_sala VARCHAR(80) NOT NULL,
                              capacidad_personas INT NOT NULL,
                              equipamiento_extra BOOLEAN NOT NULL DEFAULT FALSE,
                              CONSTRAINT pk_reserva_sala PRIMARY KEY (codigo_reserva),
                              CONSTRAINT fk_sala_reserva FOREIGN KEY (codigo_reserva)
                                  REFERENCES reserva (codigo)
                                  ON UPDATE CASCADE
                                  ON DELETE CASCADE
) ENGINE=InnoDB;