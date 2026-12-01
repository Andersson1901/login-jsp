-- Autor: Rodriguez Alvarado Andersson Eduardo
SET NAMES utf8mb4;
SET time_zone = '-05:00';
USE modaexpress;
-- Etapa 11: reporte semanal y mejores vendedores. Ejecutar una sola vez, después de 07. Solo agrega un índice; no cambia datos.
-- Cubre la consulta del ranking (estado, fecha, vendedor e importe), así que se resuelve leyendo solo el índice.
CREATE INDEX ix_venta_ranking ON venta(estado, fecha, id_usuario, total);
