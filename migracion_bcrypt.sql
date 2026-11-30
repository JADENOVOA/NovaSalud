-- ============================================================
-- NovaSalud · Migración de contraseñas a BCrypt (BD ya existente)
-- ============================================================
-- OPCIÓN A (recomendada): no ejecutes nada. Al iniciar el backend,
--   PasswordMigrationRunner cifra con BCrypt cualquier contraseña en
--   texto plano y agrega el prefijo ROLE_ a los roles. Funciona con
--   cualquier contraseña anterior.
--
-- OPCIÓN B: ejecuta este script si prefieres hacerlo en MySQL.
--   (MySQL no puede generar BCrypt, por eso los hashes van ya calculados.)
-- ============================================================
USE clinica_novasalud;

-- 1) Normalizar roles al formato Spring Security
UPDATE usuarios SET rol = CONCAT('ROLE_', UPPER(TRIM(rol)))
 WHERE rol NOT LIKE 'ROLE\\_%';

-- 2) Usuarios de database.sql cuya contraseña era '1234' (texto plano)
--    Solo se tocan filas que AÚN no tienen hash BCrypt.
UPDATE usuarios SET password = '$2a$10$FYMiIcJeJYvqkyOvvlchZO83t30pRXnNxGZ81jtiO9fi7Smxw4aGS' WHERE username = 'admin' AND password NOT LIKE '$2%';
UPDATE usuarios SET password = '$2a$10$tqEU23/Iql5oagFhphYM3.B/95zB5sce/nd8t5F5zPFgFaB.B61yi' WHERE username = 'recepcion' AND password NOT LIKE '$2%';
UPDATE usuarios SET password = '$2a$10$Yo8ItVaN30/VgixWEqkB1.rCoLmulVFuW0GDIHBIjmyMv7AGtAxli' WHERE username = 'dr.mendoza' AND password NOT LIKE '$2%';
UPDATE usuarios SET password = '$2a$10$IX9RmY0bWGUZ63OaKf1YPuXSOFFO3I.jy.g4faLjddAvHsjMGgu9W' WHERE username = 'dra.salazar' AND password NOT LIKE '$2%';
UPDATE usuarios SET password = '$2a$10$bhAKvtvqZ30zuDRk/xoive9rAf5mxamC0fjg1A2qW1AlO4nK2RoAy' WHERE username = 'dr.ramirez' AND password NOT LIKE '$2%';
UPDATE usuarios SET password = '$2a$10$FloNZzRayderCrSpV.12S.j78sk/VumMs2Wcfzt39bBC6jKZP465G' WHERE username = 'dra.flores' AND password NOT LIKE '$2%';
UPDATE usuarios SET password = '$2a$10$KxRrgf3xONtYVlDmyFq51OVft0naUg17LR/N/hvZj2uhaSRzgdP6y' WHERE username = 'dr.castillo' AND password NOT LIKE '$2%';
UPDATE usuarios SET password = '$2a$10$67aMkNuGRt1DmdlKAB1L0ejotKlXZVffw1F0k/WM0pj25g5oRg0X6' WHERE username = 'dra.vargas' AND password NOT LIKE '$2%';
UPDATE usuarios SET password = '$2a$10$hHnEAVlqPmY7L9sQJ.GkCuW17UnsNwJNbkLSTLpNX1w/TMYk8xbPe' WHERE username = 'jparedes' AND password NOT LIKE '$2%';
UPDATE usuarios SET password = '$2a$10$3hXL/ZyruRCgEhArh.wAP.bBkeu5iaRNQ3VRxAk53AvUlRgVqb/wG' WHERE username = 'vhuaman' AND password NOT LIKE '$2%';

-- 3) Usuarios creados por el arranque inicial (ClinicaApplication.initData).
--    Si sus contraseñas actuales no te funcionan, esto las restablece a:
--    admin/admin123 · recepcion/recep123 · dr_mendoza/med123 · dra_rojas/med123
--    (cámbialas desde la pantalla de Usuarios después de entrar).
--    OPCIONAL: quita los '-- ' de las líneas siguientes para aplicarlo.
-- UPDATE usuarios SET password = '$2a$10$IHuBqUNzLeNPYLRsg.nxvebqkTybjCzyPLzepPwZluSVDu4U9IK8K' WHERE username = 'admin';
-- UPDATE usuarios SET password = '$2a$10$m7xuHT5wjlAms/6hywv84eiR6cEbYkjzALttMsYPywJ9ly.j2ojti' WHERE username = 'recepcion';
-- UPDATE usuarios SET password = '$2a$10$7fOdQCQSNJMkM5YECH3Wye62vxDp1xvVp/gIywQpanxXLagYubDOG' WHERE username = 'dr_mendoza';
-- UPDATE usuarios SET password = '$2a$10$VQ.XbQKBVP1zoiA4EfevnOrBLuGia.lyEmoOpFA5zqmS.5o3JHtlq' WHERE username = 'dra_rojas';

-- 4) Verificación: todos deben empezar por $2a$10$ y tener 60 caracteres
SELECT id, username, LEFT(password,7) AS prefijo, LENGTH(password) AS largo, rol, activo FROM usuarios;
