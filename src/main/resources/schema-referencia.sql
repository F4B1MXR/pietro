CREATE DATABASE IF NOT EXISTS pietro_santino CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE pietro_santino;

-- DDL de referencia (MySQL 8). application.properties usa ddl-auto=update, que crea lo que falte pero no altera columnas ya existentes.
CREATE TABLE usuario (
  id_usuario INT AUTO_INCREMENT PRIMARY KEY,
  nombre VARCHAR(100) NOT NULL,
  correo VARCHAR(120) NOT NULL UNIQUE,
  contrasena VARCHAR(100) NOT NULL,
  rol VARCHAR(20) NOT NULL,
  estado VARCHAR(10) NOT NULL
) ENGINE=InnoDB;

CREATE TABLE categoria (
  id_categoria INT AUTO_INCREMENT PRIMARY KEY,
  nombre_categoria VARCHAR(80) NOT NULL,
  descripcion VARCHAR(255)
) ENGINE=InnoDB;

CREATE TABLE producto (
  id_producto INT AUTO_INCREMENT PRIMARY KEY,
  codigo_producto VARCHAR(30) NOT NULL UNIQUE,
  modelo VARCHAR(100) NOT NULL,
  id_categoria INT NOT NULL,
  FOREIGN KEY (id_categoria) REFERENCES categoria(id_categoria)
) ENGINE=InnoDB;

CREATE TABLE producto_variacion (
  id_variacion INT AUTO_INCREMENT PRIMARY KEY,
  id_producto INT NOT NULL,
  codigo_variacion VARCHAR(40) NOT NULL UNIQUE,
  talla VARCHAR(10) NOT NULL,
  color VARCHAR(40) NOT NULL,
  stock_actual INT NOT NULL DEFAULT 0 CHECK (stock_actual >= 0),
  stock_minimo INT NOT NULL DEFAULT 0 CHECK (stock_minimo >= 0),
  CONSTRAINT uk_variacion_producto_talla_color UNIQUE (id_producto, talla, color),
  FOREIGN KEY (id_producto) REFERENCES producto(id_producto)
) ENGINE=InnoDB;

CREATE TABLE tienda (
  id_tienda INT AUTO_INCREMENT PRIMARY KEY,
  nombre VARCHAR(100) NOT NULL,
  ubicacion VARCHAR(200),
  estado VARCHAR(10) NOT NULL
) ENGINE=InnoDB;

CREATE TABLE movimiento (
  id_movimiento INT AUTO_INCREMENT PRIMARY KEY,
  tipo_movimiento VARCHAR(10) NOT NULL,
  fecha_hora DATETIME NOT NULL,
  motivo VARCHAR(25) NOT NULL,
  observaciones VARCHAR(255),
  id_usuario INT NOT NULL,
  id_tienda INT NULL,
  FOREIGN KEY (id_usuario) REFERENCES usuario(id_usuario),
  FOREIGN KEY (id_tienda) REFERENCES tienda(id_tienda)
) ENGINE=InnoDB;

CREATE TABLE detalle_movimiento (
  id_detalle INT AUTO_INCREMENT PRIMARY KEY,
  id_movimiento INT NOT NULL,
  id_variacion INT NOT NULL,
  cantidad INT NOT NULL CHECK (cantidad > 0),
  FOREIGN KEY (id_movimiento) REFERENCES movimiento(id_movimiento),
  FOREIGN KEY (id_variacion) REFERENCES producto_variacion(id_variacion)
) ENGINE=InnoDB;
