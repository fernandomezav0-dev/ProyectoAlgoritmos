CREATE TABLE IF NOT EXISTS areas (
    codigo VARCHAR(16) PRIMARY KEY,
    nombre VARCHAR(120) NOT NULL,
    tipo VARCHAR(40) NOT NULL,
    responsable VARCHAR(120) NOT NULL,
    codigo_padre VARCHAR(16) NULL,
    activa BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT fk_area_padre FOREIGN KEY (codigo_padre) REFERENCES areas(codigo)
);

CREATE TABLE IF NOT EXISTS colaboradores (
    codigo VARCHAR(16) PRIMARY KEY,
    documento VARCHAR(8) NOT NULL UNIQUE,
    nombres VARCHAR(100) NOT NULL,
    apellidos VARCHAR(100) NOT NULL,
    puesto VARCHAR(80) NOT NULL,
    codigo_area VARCHAR(16) NOT NULL,
    fecha_ingreso DATE NOT NULL,
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT fk_col_area FOREIGN KEY (codigo_area) REFERENCES areas(codigo)
);

CREATE TABLE IF NOT EXISTS movimientos (
    id INT PRIMARY KEY,
    codigo_colaborador VARCHAR(16) NOT NULL,
    tipo VARCHAR(40) NOT NULL,
    area_anterior VARCHAR(16) NOT NULL,
    area_nueva VARCHAR(16) NOT NULL,
    puesto_anterior VARCHAR(80) NOT NULL,
    puesto_nuevo VARCHAR(80) NOT NULL,
    activo_anterior BOOLEAN NOT NULL,
    activo_nuevo BOOLEAN NOT NULL,
    fecha DATETIME NOT NULL,
    revertido BOOLEAN NOT NULL DEFAULT FALSE,
    CONSTRAINT fk_mov_col FOREIGN KEY (codigo_colaborador) REFERENCES colaboradores(codigo),
    CONSTRAINT fk_mov_area_ant FOREIGN KEY (area_anterior) REFERENCES areas(codigo),
    CONSTRAINT fk_mov_area_nva FOREIGN KEY (area_nueva) REFERENCES areas(codigo)
);

CREATE TABLE IF NOT EXISTS solicitudes_rrhh (
    id INT PRIMARY KEY,
    codigo_colaborador VARCHAR(16) NOT NULL,
    tipo VARCHAR(40) NOT NULL,
    prioridad INT NOT NULL,
    sustento TEXT NOT NULL,
    id_movimiento INT NULL,
    fecha DATETIME NOT NULL,
    cierre DATETIME NULL,
    estado VARCHAR(20) NOT NULL,
    CONSTRAINT fk_sol_col FOREIGN KEY (codigo_colaborador) REFERENCES colaboradores(codigo),
    CONSTRAINT fk_sol_mov FOREIGN KEY (id_movimiento) REFERENCES movimientos(id)
);
