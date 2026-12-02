-- Ejecutar una sola vez antes de iniciar la versión actualizada del backend.
-- Copie la base de datos antes de migrar. El mapeo por nombre requiere revisión.

ALTER TABLE citas
    ADD COLUMN medico_id BIGINT NULL,
    ADD COLUMN especialidad_id BIGINT NULL;

-- Asocia citas históricas cuando el texto guardado coincide con el nombre del médico.
UPDATE citas c
JOIN medicos m ON LOWER(TRIM(c.medico)) = LOWER(TRIM(m.nombre))
SET c.medico_id = m.id
WHERE c.medico_id IS NULL;

-- Asocia citas históricas cuando el texto coincide con el nombre de la especialidad.
UPDATE citas c
JOIN especialidades e ON LOWER(TRIM(c.especialidad)) = LOWER(TRIM(e.nombre))
SET c.especialidad_id = e.id
WHERE c.especialidad_id IS NULL;

-- Unifica valores históricos con el enum actual.
UPDATE citas SET estado = 'ATENDIDA' WHERE UPPER(estado) IN ('ATENDIDA', 'ATENDIDO', 'CULMINADA');
UPDATE citas SET estado = 'PROGRAMADA' WHERE UPPER(estado) IN ('PROGRAMADA', 'PENDIENTE', 'CONFIRMADA') OR estado IS NULL;
UPDATE citas SET estado = 'CANCELADA' WHERE UPPER(estado) = 'CANCELADA';

-- Revisar filas sin relación antes de usar el API actualizado. Resolver manualmente
-- con el ID correcto de medico/especialidad cuando el texto antiguo no coincide.
SELECT id, medico, especialidad, medico_id, especialidad_id
FROM citas
WHERE medico_id IS NULL OR especialidad_id IS NULL;

SELECT DISTINCT estado FROM citas
WHERE estado IS NULL OR UPPER(estado) NOT IN ('PROGRAMADA', 'ATENDIDA', 'ATENDIDO', 'CULMINADA', 'PENDIENTE', 'CONFIRMADA', 'CANCELADA');
