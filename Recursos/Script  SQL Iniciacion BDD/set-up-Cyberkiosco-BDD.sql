DROP DATABASE IF EXISTS cyberkiosco;
CREATE DATABASE IF NOT EXISTS cyberkiosco;
USE cyberkiosco;


CREATE TABLE `categoria` (
	`id_categoria` INTEGER NOT NULL AUTO_INCREMENT,
	`nombre` VARCHAR(50) NOT NULL UNIQUE,
	PRIMARY KEY(`id_categoria`)
);


CREATE TABLE `marca` (
	`id_marca` INTEGER NOT NULL AUTO_INCREMENT,
	`nombre` VARCHAR(255) NOT NULL UNIQUE,
	PRIMARY KEY(`id_marca`)
);


CREATE TABLE `producto` (
	`id_producto` INTEGER NOT NULL AUTO_INCREMENT,
	`nombre` VARCHAR(50) NOT NULL,
	`stock` INTEGER NOT NULL,
	`precio` DOUBLE NOT NULL,
	`imagen` VARCHAR(255) DEFAULT NULL,
	`descripcion` VARCHAR(255) DEFAULT NULL,     -- modificacion para que acepte valores nulos
	`id_categoria` INTEGER NOT NULL,
	`id_marca` INTEGER NOT NULL,
	PRIMARY KEY(`id_producto`)
);


CREATE TABLE `carrito` (
	`id_carrito` INTEGER NOT NULL AUTO_INCREMENT,
	`precio_total` DOUBLE DEFAULT NULL,
	`fecha_compra` DATETIME DEFAULT NULL,
	`id_usuario` INTEGER,       -- provisoriamente puede ser null
	PRIMARY KEY(`id_carrito`)
);


CREATE TABLE `carrito_producto` (
	`id_carrito` INTEGER NOT NULL,
	`id_producto` INTEGER NOT NULL,
	`cantidad_producto` INTEGER NOT NULL,
	`precio_producto` DOUBLE NOT NULL,
	PRIMARY KEY(`id_carrito`, `id_producto`)
);


CREATE TABLE `rol` (
        `id_rol` INTEGER NOT NULL AUTO_INCREMENT,
        `nombre` VARCHAR(255) NOT NULL UNIQUE,
        PRIMARY KEY(`id_rol`)
);


CREATE TABLE `perfil` (
	`id_perfil` INTEGER NOT NULL AUTO_INCREMENT UNIQUE,
	`nombre_perfil` VARCHAR(255) NOT NULL,
	`foto` VARCHAR(255) DEFAULT NULL,
	`id_usuario` INTEGER NOT NULL UNIQUE,
	PRIMARY KEY(`id_perfil`)
);


CREATE TABLE `usuario` (
	`id_usuario` INTEGER NOT NULL AUTO_INCREMENT,
	`nombre` VARCHAR(255) NOT NULL,
	`apellido` VARCHAR(255) NOT NULL,
	`mail` VARCHAR(255) NOT NULL UNIQUE,
	`password` VARCHAR(255) NOT NULL,
	`fondos` DOUBLE NOT NULL DEFAULT 0,
	`id_rol` INTEGER NOT NULL,
	PRIMARY KEY(`id_usuario`)
);


ALTER TABLE `producto`
ADD FOREIGN KEY(`id_categoria`) REFERENCES `categoria`(`id_categoria`)
ON UPDATE CASCADE ON DELETE CASCADE;

ALTER TABLE `producto`
ADD FOREIGN KEY(`id_marca`) REFERENCES `marca`(`id_marca`)
ON UPDATE CASCADE ON DELETE CASCADE;

ALTER TABLE `carrito_producto`
ADD FOREIGN KEY(`id_carrito`) REFERENCES `carrito`(`id_carrito`)
ON UPDATE CASCADE ON DELETE CASCADE;

ALTER TABLE `carrito_producto`
ADD FOREIGN KEY(`id_producto`) REFERENCES `producto`(`id_producto`)
ON UPDATE CASCADE ON DELETE CASCADE;

ALTER TABLE `carrito`
ADD FOREIGN KEY(`id_usuario`) REFERENCES `usuario`(`id_usuario`)
ON UPDATE CASCADE ON DELETE CASCADE;

ALTER TABLE `usuario`
ADD FOREIGN KEY(`id_rol`) REFERENCES `rol`(`id_rol`)
ON UPDATE CASCADE ON DELETE CASCADE;

ALTER TABLE `perfil`
ADD FOREIGN KEY(`id_usuario`) REFERENCES `usuario`(`id_usuario`)
ON UPDATE CASCADE ON DELETE CASCADE;

-- *****************************************************************************
-- *****************************************************************************
-- *****************************************************************************
-- *****************************************************************************


INSERT INTO `categoria` (`nombre`) VALUES
('Comestible'),
('Bebida')
;


INSERT INTO `marca` (`nombre`) VALUES
('Saborina'),
('Deliciana'),
('NutriVibe'),
('FrutoDorado')
;


INSERT INTO `producto` (`nombre`, `stock`, `precio`, `descripcion`, `id_categoria`, `id_marca`) VALUES
('Papas Fritas', 100, 1.99, 'Deliciosas papas fritas', 1, 1),
('Galletas de Chocolate', 150, 2.49, 'Galletas crujientes con trozos de chocolate', 1, 2),
('Jugo de Naranja', 200, 0.99, 'Jugo de naranja', 2, 3),
('Jugo de Manzana', 120, 1.49, 'Jugo natural de manzana, refrescante y saludable', 2, 4),
('Queso', 80, 1.79, 'Queso fesco', 1, 1),
('Agua Mineral', 300, 0.89, 'Botella de agua mineral sin gas', 2, 2),
('Barra de Cereal', 50, 2.29, 'Barra energética de avena y frutas', 1, 3),
('Gaseosa Cola', 180, 1.29, 'Refresco cola, sabor clásico', 2, 1),
('Chicles Mentolados', 200, 0.79, 'Chicles con sabor refrescante a menta', 1, 4),
('Café', 60, 2.99, 'Café para llevar', 2, 3),
('Pebete', 150, 1.49, 'Pebete con jamon y queso', 1, 2),
('Leche', 100, 1.59, 'Leche con calcio y proteinas', 2, 4),
('Nueces', 50, 2.99, 'Nueces nutritivas', 1, 1),
('Limonada Natural', 120, 1.19, 'Limonada fresca con sabor natural', 2, 2),
('Pancho', 90, 1.99, 'Salchichas de pollo con pan suave', 1, 3)
;

UPDATE producto
SET imagen = CONCAT('idProd-', id_producto, '.jpg')
WHERE imagen IS NULL
AND id_producto > 0;

INSERT INTO `producto` (`nombre`, `stock`, `precio`, `id_categoria`, `id_marca`) VALUES
('Caramelo de Miel', 321, 0.25, 1, 1);

INSERT INTO rol (nombre) VALUES 
('Administrador'),
('Usuario')
;


INSERT INTO usuario (nombre, apellido, mail, password, fondos, id_rol) VALUES
('adminUser',
 'adminApellido', 
 'admin@email.com', 
 '$2a$10$MOOTyH2XsQHe3HbabrLXTOBha8XjMjhuFtdh6vF3bNbIrT59/ecdi', /* admin123 */
 0,
 1);


INSERT INTO perfil (nombre_perfil, id_usuario) VALUES
('Admin', 1);





