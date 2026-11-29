-- MySQL 8 · Abre el esquema de TobyFit y consulta los identificadores.
SELECT id, nombre, imagen_principal FROM productos ORDER BY id;
SELECT id, nombre, imagen_principal FROM rutinas ORDER BY id;
SELECT id, nombre, imagen_principal FROM promociones ORDER BY id;

-- Sustituye NULL por el ID que hayas elegido en su propia tabla.
-- Sustituye la ruta local por el enlace directo de tu foto de Postimages.
-- Las filas cuyo ID de ejemplo siga en NULL se omiten.
SET @id_producto = NULL, @foto_producto = 'imagenes/catalogo/polo.webp';
SET @id_rutina = NULL, @foto_rutina = 'imagenes/catalogo/fuerza.webp';
SET @id_promocion = NULL, @foto_promocion = 'imagenes/catalogo/entrenamiento-duo.webp';

START TRANSACTION;
UPDATE productos SET imagen_principal = @foto_producto WHERE id = @id_producto;
UPDATE rutinas SET imagen_principal = @foto_rutina WHERE id = @id_rutina;
UPDATE promociones SET imagen_principal = @foto_promocion WHERE id = @id_promocion;
COMMIT;

-- Galería opcional del producto. Quita los dos guiones iniciales para ejecutarla.
-- UPDATE productos SET imagenes = JSON_ARRAY('imagenes/catalogo/polo-cuello.webp') WHERE id = @id_producto;
