-- Opcional, MySQL 8. Ejecutar en gym_tobyfit después del primer arranque de TobyFit.
-- Solo inserta ejemplos cuyo nombre todavía no existe. Mantiene las ediciones previas.
SET NAMES utf8mb4;
START TRANSACTION;

INSERT INTO membresias (nombre, duracion_dias, precio, descripcion, activa)
SELECT 'Plan esencial', 30, 89, 'Acceso a la sala de entrenamiento durante un mes.', TRUE
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM membresias WHERE nombre = 'Plan esencial');

INSERT INTO membresias (nombre, duracion_dias, precio, descripcion, activa)
SELECT 'Plan progreso', 90, 239, 'Tres meses de acceso para entrenar con regularidad.', TRUE
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM membresias WHERE nombre = 'Plan progreso');

INSERT INTO membresias (nombre, duracion_dias, precio, descripcion, activa)
SELECT 'Plan constancia', 365, 799, 'Un año de acceso a la sala de entrenamiento.', TRUE
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM membresias WHERE nombre = 'Plan constancia');

INSERT INTO productos (nombre, categoria, genero, precio, descripcion, imagen_principal, imagenes, modelos, activo)
SELECT 'Polo deportivo', 'Ropa', 'UNISEX', 59.9, 'Polo de manga corta y cuello redondo. Abre la galería para ver el corte y el detalle del cuello.', 'imagenes/catalogo/polo.webp', '["imagenes/catalogo/polo-cuello.webp"]', '["S", "M", "L", "XL"]', TRUE
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM productos WHERE nombre = 'Polo deportivo');

INSERT INTO productos (nombre, categoria, genero, precio, descripcion, imagen_principal, imagenes, modelos, activo)
SELECT 'Guantes de entrenamiento', 'Accesorios', 'UNISEX', 39.9, 'Guantes de medio dedo para el trabajo con mancuernas y barras.', 'imagenes/catalogo/guantes.webp', '[]', '["S", "M", "L"]', TRUE
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM productos WHERE nombre = 'Guantes de entrenamiento');

INSERT INTO productos (nombre, categoria, genero, precio, descripcion, imagen_principal, imagenes, modelos, activo)
SELECT 'Tomatodo deportivo', 'Accesorios', 'UNISEX', 25, 'Botella reutilizable con tapa para llevar al gimnasio.', 'imagenes/catalogo/tomatodo.webp', '[]', '["Acero"]', TRUE
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM productos WHERE nombre = 'Tomatodo deportivo');

INSERT INTO productos (nombre, categoria, genero, precio, descripcion, imagen_principal, imagenes, modelos, activo)
SELECT 'Banda de resistencia', 'Accesorios', 'UNISEX', 29.9, 'Banda elástica cerrada para ejercicios de activación y movilidad.', 'imagenes/catalogo/banda.webp', '[]', '["Ligera", "Media", "Fuerte"]', TRUE
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM productos WHERE nombre = 'Banda de resistencia');

INSERT INTO productos (nombre, categoria, genero, precio, descripcion, imagen_principal, imagenes, modelos, activo)
SELECT 'Colchoneta de entrenamiento', 'Equipamiento', 'UNISEX', 69, 'Superficie enrollable para sesiones de suelo y estiramiento.', 'imagenes/catalogo/colchoneta.webp', '[]', '["Gris"]', TRUE
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM productos WHERE nombre = 'Colchoneta de entrenamiento');

INSERT INTO productos (nombre, categoria, genero, precio, descripcion, imagen_principal, imagenes, modelos, activo)
SELECT 'Pesa rusa', 'Equipamiento', 'UNISEX', 95, 'Pesa con asa para incorporar a tus sesiones de entrenamiento.', 'imagenes/catalogo/pesa-rusa.webp', '[]', '["8 kg", "12 kg"]', TRUE
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM productos WHERE nombre = 'Pesa rusa');

INSERT INTO rutinas (nombre, objetivo, nivel, duracion_semanas, descripcion, imagen_principal)
SELECT 'Inicio de fuerza', 'Aprender la técnica básica', 'Principiante', 4, 'Tres sesiones por semana. Practica en sala con el acompañamiento del entrenador.', 'imagenes/catalogo/tecnica.webp'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM rutinas WHERE nombre = 'Inicio de fuerza');

INSERT INTO rutinas (nombre, objetivo, nivel, duracion_semanas, descripcion, imagen_principal)
SELECT 'Fuerza progresiva', 'Mejorar la fuerza', 'Intermedio', 8, 'Alterna sesiones de tren superior e inferior. Anota las cargas al terminar cada sesión.', 'imagenes/catalogo/fuerza.webp'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM rutinas WHERE nombre = 'Fuerza progresiva');

INSERT INTO rutinas (nombre, objetivo, nivel, duracion_semanas, descripcion, imagen_principal)
SELECT 'Movimiento y resistencia', 'Desarrollar resistencia', 'Principiante', 6, 'Combina cardio moderado y ejercicios de movilidad.', 'imagenes/catalogo/movilidad.webp'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM rutinas WHERE nombre = 'Movimiento y resistencia');

INSERT INTO rutinas (nombre, objetivo, nivel, duracion_semanas, descripcion, imagen_principal)
SELECT 'Movilidad en colchoneta', 'Mejorar la movilidad', 'Principiante', 3, 'Sesiones en el suelo centradas en la movilidad de caderas y hombros.', 'imagenes/catalogo/colchoneta.webp'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM rutinas WHERE nombre = 'Movilidad en colchoneta');

INSERT INTO rutinas (nombre, objetivo, nivel, duracion_semanas, descripcion, imagen_principal)
SELECT 'Circuito con mancuernas', 'Trabajar el cuerpo completo', 'Avanzado', 6, 'Circuito en sala por estaciones con mancuernas y pausas entre bloques.', 'imagenes/catalogo/mancuernas.webp'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM rutinas WHERE nombre = 'Circuito con mancuernas');

INSERT INTO promociones (nombre, categoria, precio, inicio, fin, descripcion, imagen_principal, activa)
SELECT 'Bienvenida mensual', 'Membresías', 79, DATE(UTC_TIMESTAMP() - INTERVAL 5 HOUR), DATE_ADD(DATE(UTC_TIMESTAMP() - INTERVAL 5 HOUR), INTERVAL 30 DAY), 'Tarifa de bienvenida para el primer mes de sala. Válida para nuevos socios.', 'imagenes/catalogo/sala-libre.webp', TRUE
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM promociones WHERE nombre = 'Bienvenida mensual');

INSERT INTO promociones (nombre, categoria, precio, inicio, fin, descripcion, imagen_principal, activa)
SELECT 'Dúo entrenamiento', 'Membresías', 149, DATE(UTC_TIMESTAMP() - INTERVAL 5 HOUR), DATE_ADD(DATE(UTC_TIMESTAMP() - INTERVAL 5 HOUR), INTERVAL 15 DAY), 'Precio total para dos personas con acceso a sala durante un mes.', 'imagenes/catalogo/entrenamiento-duo.webp', TRUE
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM promociones WHERE nombre = 'Dúo entrenamiento');

INSERT INTO promociones (nombre, categoria, precio, inicio, fin, descripcion, imagen_principal, activa)
SELECT 'Pack de movilidad', 'Accesorios', 85, DATE(UTC_TIMESTAMP() - INTERVAL 5 HOUR), DATE_ADD(DATE(UTC_TIMESTAMP() - INTERVAL 5 HOUR), INTERVAL 21 DAY), 'Una banda de resistencia y una colchoneta en un solo pack.', 'imagenes/catalogo/banda.webp', TRUE
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM promociones WHERE nombre = 'Pack de movilidad');

COMMIT;
