/*Script de creación de base de datos para BarberCita
  Este script crea el esquema, tablas, usuarios, y
  carga datos de ejemplo.
*/

-- Sección de administración (para ejecutar una vez)
drop database if exists barbercita;
drop user if exists usuario_barbercita;
drop user if exists usuario_reportes_barber;

-- Creación del esquema
CREATE database barbercita
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_unicode_ci;

-- Creación de usuarios
create user 'usuario_barbercita'@'%' identified by 'Barber_Clave.2026';
create user 'usuario_reportes_barber'@'%' identified by 'Reportes_Clave.2026';

-- Asignación de permisos
grant select, insert, update, delete on barbercita.* to 'usuario_barbercita'@'%';
grant select on barbercita.* to 'usuario_reportes_barber'@'%';
flush privileges;

use barbercita;

-- --- Sección de Creación de Tablas ---

-- Tabla de roles (como lo definimos en el Avance 1: cada usuario tiene un rol)
create table rol (
  id_rol INT NOT NULL AUTO_INCREMENT,
  rol varchar(25) NOT NULL unique,
  fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  fecha_modificacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  primary key (id_rol))
  ENGINE = InnoDB;

create table usuario (
  id_usuario INT NOT NULL AUTO_INCREMENT,
  nombre VARCHAR(100) NOT NULL,
  correo VARCHAR(100) NOT NULL UNIQUE,
  telefono VARCHAR(20) NULL,
  activo boolean NOT NULL DEFAULT TRUE,
  id_rol INT NOT NULL,
  password varchar(512),
  foto varchar(1024),
  fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  fecha_modificacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  -- PRIMARY KEY (id_usuario))
  -- ENGINE = InnoDB;
  PRIMARY KEY (id_usuario),
  foreign key fk_usuario_rol (id_rol) references rol(id_rol))
  ENGINE = InnoDB;

-- Tabla de rutas - que rol necesita cada ruta de la aplicacion (para SecurityConfig)
CREATE TABLE ruta (
  id_ruta INT NOT NULL AUTO_INCREMENT,
  ruta VARCHAR(255) NOT NULL,
  id_rol INT NULL,
  requiere_rol boolean NOT NULL DEFAULT TRUE,
  fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  fecha_modificacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CHECK ((requiere_rol = TRUE AND id_rol IS NOT NULL) OR (requiere_rol = FALSE AND id_rol IS NULL)),
  PRIMARY KEY (id_ruta),
  UNIQUE (ruta),
  foreign key fk_ruta_rol (id_rol) references rol(id_rol))
  ENGINE = InnoDB;

-- Tabla de servicios
create table servicio (
  id_servicio INT NOT NULL AUTO_INCREMENT,
  nombre VARCHAR(50) NOT NULL,
  descripcion VARCHAR(255),
  precio decimal(12,2) NOT NULL CHECK (precio >= 0),
  duracion_min INT NOT NULL CHECK (duracion_min > 0),
  imagen_url varchar(1024),
  activo boolean NOT NULL DEFAULT TRUE,
  fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  fecha_modificacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id_servicio))
  ENGINE = InnoDB;

-- Tabla de barberos (un barbero es un usuario con información adicional)
create table barbero (
  id_barbero INT NOT NULL AUTO_INCREMENT,
  id_usuario INT NOT NULL UNIQUE,
  especialidad VARCHAR(100),
  activo boolean NOT NULL DEFAULT TRUE,
  fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  fecha_modificacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id_barbero),
  foreign key fk_barbero_usuario (id_usuario) references usuario(id_usuario))
  ENGINE = InnoDB;

-- Tabla de relación entre barberos y los servicios que realizan
create table barbero_servicio (
  id_barbero INT NOT NULL,
  id_servicio INT NOT NULL,
  fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  fecha_modificacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id_barbero, id_servicio),
  foreign key fk_barberoServicio_barbero (id_barbero) references barbero(id_barbero),
  foreign key fk_barberoServicio_servicio (id_servicio) references servicio(id_servicio))
  ENGINE = InnoDB;

-- Tabla de horarios de trabajo de cada barbero (dia_semana: 1 = lunes ... 7 = domingo)
create table horario_barbero (
  id_horario INT NOT NULL AUTO_INCREMENT,
  id_barbero INT NOT NULL,
  dia_semana INT NOT NULL CHECK (dia_semana BETWEEN 1 AND 7),
  hora_inicio TIME NOT NULL,
  hora_fin TIME NOT NULL,
  fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  fecha_modificacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CHECK (hora_fin > hora_inicio),
  PRIMARY KEY (id_horario),
  index ndx_barbero (id_barbero),
  foreign key fk_horario_barbero (id_barbero) references barbero(id_barbero))
  ENGINE = InnoDB;

-- Tabla de citas (el cliente es un usuario)
create table cita (
  id_cita INT NOT NULL AUTO_INCREMENT,
  id_cliente INT NOT NULL,
  id_barbero INT NOT NULL,
  id_servicio INT NOT NULL,
  fecha DATE NOT NULL,
  hora TIME NOT NULL,
  estado ENUM('Pendiente', 'Atendida', 'Cancelada') NOT NULL,
  observaciones VARCHAR(255),
  fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  fecha_modificacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id_cita),
  index ndx_cliente (id_cliente),
  index ndx_barbero_fecha (id_barbero, fecha),
  foreign key fk_cita_usuario (id_cliente) references usuario(id_usuario),
  foreign key fk_cita_barbero (id_barbero) references barbero(id_barbero),
  foreign key fk_cita_servicio (id_servicio) references servicio(id_servicio))
  ENGINE = InnoDB;

-- Tabla de pagos (una cita solo puede tener un pago)
create table pago (
  id_pago INT NOT NULL AUTO_INCREMENT,
  id_cita INT NOT NULL UNIQUE,
  monto decimal(12,2) NOT NULL CHECK (monto > 0),
  metodo ENUM('Efectivo', 'SINPE', 'Tarjeta') NOT NULL,
  comprobante VARCHAR(50),
  descripcion VARCHAR(255),
  fecha DATE NOT NULL,
  fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  fecha_modificacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id_pago),
  foreign key fk_pago_cita (id_cita) references cita(id_cita))
  ENGINE = InnoDB;


-- Tabla de notificaciones y pagos se adelantan solo las entidades y relaciones, las demas capas se desarrollaran en Java en el avance 3..
-- Tabla de notificaciones enviadas al usuario sobre sus citas
create table notificacion (
  id_notificacion INT NOT NULL AUTO_INCREMENT,
  id_usuario INT NOT NULL,
  id_cita INT NULL,
  descripcion VARCHAR(255) NOT NULL,
  estado ENUM('Enviada', 'Fallida') NOT NULL,
  fecha_envio DATETIME NOT NULL,
  fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  fecha_modificacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id_notificacion),
  index ndx_usuario (id_usuario),
  foreign key fk_notificacion_usuario (id_usuario) references usuario(id_usuario),
  foreign key fk_notificacion_cita (id_cita) references cita(id_cita))
  ENGINE = InnoDB;

-- Tabla de tokens para recuperar la contraseña (fecha = cuándo vence el enlace)
create table token_recuperacion (
  id_token INT NOT NULL AUTO_INCREMENT,
  id_usuario INT NOT NULL,
  token VARCHAR(100) NOT NULL UNIQUE,
  estado ENUM('Activo', 'Usado', 'Vencido') NOT NULL,
  fecha DATETIME NOT NULL,
  fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  fecha_modificacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id_token),
  index ndx_usuario (id_usuario),
  foreign key fk_token_usuario (id_usuario) references usuario(id_usuario))
  ENGINE = InnoDB;

-- --- Ingresamos datos de ejemplo ---

-- Inserción de roles (1 = ADMIN, 2 = BARBERO, 3 = CLIENTE)
INSERT INTO rol (rol) VALUES ('ADMIN'), ('BARBERO'), ('CLIENTE');

-- Inserción de rutas que requieren rol
INSERT INTO ruta (ruta, id_rol) VALUES
('/admin/**', 1),
('/agenda/general/**', 1),
('/reportes/**', 1),
('/barbero/**', 2),
('/agenda/barbero', 2),
('/agenda/cita/**', 2),
('/cliente/**', 3);

-- Inserción de rutas que no requieren rol (cualquier persona las puede ver)
INSERT INTO ruta (ruta, requiere_rol) VALUES
('/', false),
('/nosotros', false),
('/contacto', false),
('/servicios/**', false),
('/login', false),
('/registro/**', false),
('/recuperar/**', false),
('/acceso_denegado', false),
('/css/**', false),
('/js/**', false),
('/img/**', false),
('/webjars/**', false);

-- Inserción de usuarios (la contraseña de todos es Barber123*, guardada con BCrypt)
INSERT INTO usuario (nombre,correo,telefono,activo,id_rol,password,foto) VALUES
('Carlos Barbero',   'carlos@barbercita.com',   '88881111', true,  '1',   '$2a$10$pli/uP9DE1op98NrpSVDq.Mm9E7xAbzKxZCf7vhXDL8OX5UbbAvVa',NULL),
('Luis Barbero',     'luis@barbercita.com',     '88882222', true,  '2', '$2a$10$pNYtJEQVN4hELN7ccGWiM.guMpIdBqPXanEMmKleSuVTH4cU2vPwu','https://storage.googleapis.com/techshop-a479c.firebasestorage.app/barbercita/usuario/img00000000000002.jpeg?GoogleAccessId=firebase-adminsdk-fbsvc@techshop-a479c.iam.gserviceaccount.com&Expires=1953995291&Signature=lBJ3KvNghTUifrL1437CB2r83BiSvQg%2FlCP6aOwaJOnNBPoMf79fioR8upGvTE1SVPXw6Buf%2FwglU%2FcR4ty%2B4y%2F7CzmAkLt6e5%2FNpeY5I8BeS9IIgzgyTaJma8yqhraajaFb8%2FA%2Fws1JjB86EcWSUtxSSbX5Tg7Vsvr2PqNbNKzBPqNq60FfKXysA0tMxBYIZBKaPvQUrAylVWFRyeQKW7K7LfcnffTNwdNmHr6b%2FXsbGGayoY9oacvIAw6Qq19IwdlXYf%2FyIvvi3ESaxYP4UjGcfDuPF98QvJLPkw5ehGkUkn4FoL9zHKU4c3TaWbXN2zSZ1xNfHhNg%2B7%2F1o2MsbQ%3D%3D'),
('Catalina Mora',    'catalina@barbercita.com', '88883333', true,  '2', '$2a$10$pNYtJEQVN4hELN7ccGWiM.guMpIdBqPXanEMmKleSuVTH4cU2vPwu',NULL),
('Cliente Prueba',   'cliente@barbercita.com',  '88884444', true,  '3', '$2a$10$xWtK6FU52oOq09vkLEhZUutzrRZZ2DIn.osB9EkEgpaFL.EDDpEq2','https://storage.googleapis.com/techshop-a479c.firebasestorage.app/barbercita/usuario/img00000000000004.jpg?GoogleAccessId=firebase-adminsdk-fbsvc@techshop-a479c.iam.gserviceaccount.com&Expires=1953994543&Signature=tq%2FWLUHSJkgbzEXuSYwOd%2BVNGd%2BlU1LeB02KUCoG0xgMhueppFMlKCFnb2FkDtK%2BTY5Y6VW3gvCkmF%2FqSedlcARSsNR3ylEPtIw69thLict%2FykIT3PS92%2FRXNy6Wh4K2BPrG%2BleBH12dI7OkkJAXrT0dbhA8isjMb754fgEf4lY1I8KbwYDEWSXGJ6LzumiJDr7m18kdjn%2Bu9N4mdUcfrhuUaY4Amb5mG55v1Jk6laPlSIbILm8CKGXU9xq1lR3X8DJ%2BmTDmVX9FcT1VLpqBzrCjggONzPDK3kwWBow0BvQlRAsZQCYgILH6goJeFj2thmgMqotFeMIQKCycbczlPg%3D%3D'),
('Cliente Inactivo', 'inactivo@barbercita.com', '88885555', false, '3', '$2a$10$xWtK6FU52oOq09vkLEhZUutzrRZZ2DIn.osB9EkEgpaFL.EDDpEq2',NULL);

-- Inserción de servicios
INSERT INTO servicio (nombre,descripcion,precio,duracion_min,imagen_url,activo) VALUES
('Corte Clasico',      'Corte tradicional para caballero', 5000, 30, 'https://storage.googleapis.com/techshop-a479c.firebasestorage.app/barbercita/servicio/img00000000000001.jpeg?GoogleAccessId=firebase-adminsdk-fbsvc@techshop-a479c.iam.gserviceaccount.com&Expires=1951353120&Signature=vjnuPCpE8YEOdf2SNIigJ%2BPECUeZBjvLcPGNAi%2F%2BuiZNTZxuKaNgXi%2FVhB0ss7JdLNwiZwlKZKZGqs2sGi7oq0vLoaSdTRco897F%2BXDtB0bNmGeNA1XGCYgxhnt8fRKaTqVXiUttd1bwHkduOKOLg%2FHyeAGC1Pw%2F5nx2GXyL%2BBPmFwDLe%2FJPUUN%2BMbgAQtOFGxjAkrkFKSBgPxhDMa1jpu5ms5dgm3JnoSYXVx6S4RGGrDZsl4KiHslNUCfq3IIEht1Zeofj%2Bg9piGeLDRk9l0ElvFU1LzykXxuL79q7aVXBG6e7JvH2hZ9mqckZTU46xquQ2IoGUwbokfSdi9qB9Q%3D%3D', true),
('Perfilado de Barba', 'Perfilado y arreglo de barba',     3500, 20, 'https://storage.googleapis.com/techshop-a479c.firebasestorage.app/barbercita/servicio/img00000000000002.jpeg?GoogleAccessId=firebase-adminsdk-fbsvc@techshop-a479c.iam.gserviceaccount.com&Expires=1951352991&Signature=ntuWgpZWHAUw3z%2FF%2BQVEihttGj0mSSwDxxS85g0Y2ZzTwJKrXem2rafb92ICKRaulGvBGWVUFwjLfwXegg90CtWM3ypnPsgRNKevoF3DV6gbIToKCUoXSLrrE4vcBB54nmqqto8yVySojzZbaGoCc8kYE%2FbYbEs6h7YcFQpb6mkx78ajDOK224xrpZe0eVIZ8ffX2dM05QrZDXbvSfzdV8SVp6NQsdeBKtfDQ%2BMni6Ti4KPjPnltK%2Bf6P3fKMyKy9QLwhIMP7d%2FI4OH7u9rvDDlnm%2F0V%2BKkI4BMUQKiMBZi4cP5Rv6kZRby%2Bpm1JSnEt16gSoj5kOqs7AVuG4f9%2B5A%3D%3D', true),
('Corte + Barba',      'Paquete completo',                 7500, 50, 'https://storage.googleapis.com/techshop-a479c.firebasestorage.app/barbercita/servicio/img00000000000003.jpeg?GoogleAccessId=firebase-adminsdk-fbsvc@techshop-a479c.iam.gserviceaccount.com&Expires=1951353210&Signature=A9ICYEVL3mOZdgdFSKTwyoFS6uP3pvPuMUFBQqaMMmRSCqsijkwd%2BxEs0IROq%2B8SMT%2FhLwEt6cbZB%2F2d3BC%2B2X%2BTH33IZM%2FTMa2R4PC9y23UW%2F8MXuGi%2BPFmrUA8m3TVLwOBBz8ZoSmIw6NWDQEt%2FzC0sDDtiozJ15bDgN8dtUoat%2FvxHtV7Q58HowTA0ViyCx3il%2BLJlYDInFCQVBy6CAOxECi7xr96QF0R0y07iVSrD%2FA0SYiix9Evdi6kXo%2BFCD5cufvDsL94oiHLpfxpj7YhoQLn7Cwdo0478XkFcCvkC7KSPAb%2BtBw%2BPPIhQGARLilNLtCI7FN4H4nE%2BYpB%2Bw%3D%3D', true),
('Tratamiento Facial','Limpieza facial e hidratación profunda en rostro',25000,30,'https://storage.googleapis.com/techshop-a479c.firebasestorage.app/barbercita/servicio/img00000000000004.jpeg?GoogleAccessId=firebase-adminsdk-fbsvc@techshop-a479c.iam.gserviceaccount.com&Expires=1951525502&Signature=UqmzgHhee6%2FSxGgb6rLeKvcLA4NpNpRyaivJS8DsriEzqkuMjRTMT6HOxz1OPzymza6OxVP9URBzjQye7Xr2Xy34L2XYu51dLlAW9jHbHBRvK%2F0NzVlR%2B6OwihRriOROb0txc2gGYpaH6idmQfxAVUMiD45L1fpijiR8dKm%2F5yxq0G%2B4FH5efJvZiO1YDBSrIYgFFig0vvAV8zYBa4tP08Deh48nuYlObHTm3bDFRF0G9KU6nw0zQ1sHIxva2rXFe21xTR%2F7ZMvil6n%2BW3YMnSTOnP6iWrARKd7BE1GsjUI2h1HZYadBI0TntQWkuGkXXJteo%2FraX9dXE2qHPFy7kQ%3D%3D',true),
('Depilación bellos','Depilación en nariz, orejas y perfilado de barba',18000,30,'https://storage.googleapis.com/techshop-a479c.firebasestorage.app/barbercita/servicio/img00000000000005.jpeg?GoogleAccessId=firebase-adminsdk-fbsvc@techshop-a479c.iam.gserviceaccount.com&Expires=1951353451&Signature=Cv3zkZmIw%2BzCObCjvC8sUknJjvmqDo%2BgKUYOxl7pYbtWzAe2CHf98cio4weRbkWIojQhlKtMlzoaX%2BHU5LPRo73SneRBllO2C%2BolpPD4AsqK0Z7n7Jh%2BGOocaguUjIAzBzJY6PIEayXcbCZnldTGZSaInE6t97J%2BCrOvtzDsYUQ1hNziSQgO4%2FssFYP%2FFWaaemcAYeOcWS4xvchVpi93KClqbGj7gWZ7JEd1aSA6k3ZNFk2yR69gxyp50C0FQD%2FQzf9gKFzYFTnI%2F8aa0rk8WdI913tcjRtJk3UDN5%2FAqPQMrl0aZPA0V2QDpYpL12r7ZogPwKO%2F0PlFe2W7lVseKA%3D%3D',true),
('Tintura de Barba','Aplicación de color para barba',6000,30,'https://storage.googleapis.com/techshop-a479c.firebasestorage.app/barbercita/servicio/img00000000000006.jpeg?GoogleAccessId=firebase-adminsdk-fbsvc@techshop-a479c.iam.gserviceaccount.com&Expires=1951356017&Signature=UcrB7YLJoh0y4iNM%2FbYki%2ByfHOOldOoQJ4wTxF1t1ixrYMd3RWXhhWKkO%2BV2RgotkddapWgrbWPUl2D2mArNga4gORWHZoQpQasq3PciDIZUJVNC4iymPjP%2FuZPlyvu1hyh3cQDgpmL0TVUhaBgg4AIWUx%2BDrcA1kIBYkwhyDQi793fe0OMrIkP3B0wN%2B0dJgyIXGrRk4Vu3Ya7xVRxkeltYMTmnl441VnslxLR%2FoNqDFbxDJMYxXkZXOXjLV9I3%2F0zrWU7bART6bCAZ5T2%2FJlPe0Z2yrE3j8CjSxANaV5fcsJLz9XZY3I7p50fP0vhVAtEnOHsSumhUuzgAAEklCA%3D%3D',true);

-- Inserción de barberos (Luis = barbero 1, Catalina = barbero 2)
INSERT INTO barbero (id_usuario,especialidad,activo) VALUES
(2, 'Cortes Clasicos',          true),
(3, 'Barba y estilos modernos', true);

-- Asignación de servicios a barberos (Luis hace los 3, Catalina barba y combo)
INSERT INTO barbero_servicio (id_barbero,id_servicio) VALUES
(1,1), (1,2), (1,3),
(2,2), (2,3);

-- Inserción de horarios de lunes (1) a miércoles (3)
INSERT INTO horario_barbero (id_barbero,dia_semana,hora_inicio,hora_fin) VALUES
(1, 1, '08:00:00', '17:00:00'),
(1, 2, '08:00:00', '17:00:00'),
(1, 3, '08:00:00', '17:00:00'),
(2, 1, '09:00:00', '18:00:00'),
(2, 2, '09:00:00', '18:00:00'),
(2, 3, '09:00:00', '18:00:00');

-- Inserción de citas (las fechas se calculan desde el día en que se corre el script)
INSERT INTO cita
(id_cliente,id_barbero,id_servicio,fecha,hora,estado,observaciones)
VALUES

-- Pendientes futuras
(4,1,1,DATE_ADD(CURDATE(), INTERVAL 1 DAY),'09:00:00','Pendiente','Primera cita'),
(4,2,3,DATE_ADD(CURDATE(), INTERVAL 2 DAY),'10:00:00','Pendiente','Corte y barba'),
(4,1,4,DATE_ADD(CURDATE(), INTERVAL 3 DAY),'11:00:00','Pendiente','Tratamiento facial'),
(4,2,2,DATE_ADD(CURDATE(), INTERVAL 4 DAY),'14:00:00','Pendiente','Perfilado'),
(4,1,5,DATE_ADD(CURDATE(), INTERVAL 5 DAY),'15:00:00','Pendiente','Depilación'),

-- Atendidas recientes
(4,1,1,DATE_SUB(CURDATE(), INTERVAL 1 DAY),'09:00:00','Atendida',NULL),
(4,2,3,DATE_SUB(CURDATE(), INTERVAL 2 DAY),'10:00:00','Atendida',NULL),
(4,1,2,DATE_SUB(CURDATE(), INTERVAL 3 DAY),'11:00:00','Atendida',NULL),
(4,2,6,DATE_SUB(CURDATE(), INTERVAL 4 DAY),'12:00:00','Atendida',NULL),
(4,1,4,DATE_SUB(CURDATE(), INTERVAL 5 DAY),'13:00:00','Atendida',NULL),
(4,2,3,DATE_SUB(CURDATE(), INTERVAL 6 DAY),'14:00:00','Atendida',NULL),

-- Canceladas
(4,1,1,DATE_SUB(CURDATE(), INTERVAL 7 DAY),'09:30:00','Cancelada',NULL),
(4,2,2,DATE_SUB(CURDATE(), INTERVAL 8 DAY),'10:30:00','Cancelada',NULL),
(4,1,5,DATE_SUB(CURDATE(), INTERVAL 9 DAY),'11:30:00','Cancelada',NULL),
(4,2,6,DATE_SUB(CURDATE(), INTERVAL 10 DAY),'15:00:00','Cancelada',NULL),

-- Mes anterior
(4,1,3,DATE_SUB(CURDATE(), INTERVAL 20 DAY),'09:00:00','Atendida',NULL),
(4,2,3,DATE_SUB(CURDATE(), INTERVAL 21 DAY),'10:00:00','Atendida',NULL),
(4,1,1,DATE_SUB(CURDATE(), INTERVAL 22 DAY),'11:00:00','Atendida',NULL),
(4,2,4,DATE_SUB(CURDATE(), INTERVAL 23 DAY),'13:00:00','Cancelada',NULL),
(4,1,2,DATE_SUB(CURDATE(), INTERVAL 24 DAY),'14:00:00','Atendida',NULL);

-- Inserción de pagos (uno por cada cita atendida, con el precio del servicio)
INSERT INTO pago (id_cita,monto,metodo,comprobante,descripcion,fecha) VALUES
(6,  5000,  'Efectivo', NULL,       'Corte Clasico',      DATE_SUB(CURDATE(), INTERVAL 1 DAY)),
(7,  7500,  'SINPE',    'SP-10231', 'Corte + Barba',      DATE_SUB(CURDATE(), INTERVAL 2 DAY)),
(8,  3500,  'Efectivo', NULL,       'Perfilado de Barba', DATE_SUB(CURDATE(), INTERVAL 3 DAY)),
(9,  6000,  'Tarjeta',  'TJ-55812', 'Tintura de Barba',   DATE_SUB(CURDATE(), INTERVAL 4 DAY)),
(10, 25000, 'SINPE',    'SP-10544', 'Tratamiento Facial', DATE_SUB(CURDATE(), INTERVAL 5 DAY)),
(11, 7500,  'Efectivo', NULL,       'Corte + Barba',      DATE_SUB(CURDATE(), INTERVAL 6 DAY)),
(16, 7500,  'Tarjeta',  'TJ-49160', 'Corte + Barba',      DATE_SUB(CURDATE(), INTERVAL 20 DAY)),
(17, 7500,  'Efectivo', NULL,       'Corte + Barba',      DATE_SUB(CURDATE(), INTERVAL 21 DAY)),
(18, 5000,  'SINPE',    'SP-10877', 'Corte Clasico',      DATE_SUB(CURDATE(), INTERVAL 22 DAY)),
(20, 3500,  'Efectivo', NULL,       'Perfilado de Barba', DATE_SUB(CURDATE(), INTERVAL 24 DAY));

-- Ultimo Avance Proyecto, notificacion y token/generacion de password.