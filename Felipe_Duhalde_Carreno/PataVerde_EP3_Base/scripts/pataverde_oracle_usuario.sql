-- =====================================================================
-- Clínica Veterinaria PataVerde - Usuario de la aplicación (Oracle)
-- Ejecutar UNA VEZ conectado como SYS (rol SYSDBA), antes de
-- pataverde_oracle.sql. En SQL Developer: F5.
--
-- Crea el usuario PATAVERDE (clave: pataverde) en la base de datos
-- conectable (PDB) que usará la aplicación.
--
-- Servicio (PDB) según la versión instalada:
--   Oracle 21c XE           -> XEPDB1   (valor por defecto de este script)
--   Oracle 23ai/26ai Free   -> FREEPDB1
--   Otra instalación        -> nombre del PDB del laboratorio
-- Si tu instalación usa otro servicio, cambia SOLO la línea
-- ALTER SESSION SET CONTAINER.
-- =====================================================================

-- 1. Ubicarse en la base de datos conectable de la aplicación
ALTER SESSION SET CONTAINER = XEPDB1;

-- 2. Eliminar el usuario si ya existe (permite volver a ejecutar el script)
BEGIN
    EXECUTE IMMEDIATE 'DROP USER pataverde CASCADE';
EXCEPTION
    WHEN OTHERS THEN
        IF SQLCODE != -1918 THEN RAISE; END IF;  -- ORA-01918: el usuario no existe
END;
/

-- 3. Crear el usuario con espacio en el tablespace USERS
CREATE USER pataverde IDENTIFIED BY pataverde
    DEFAULT TABLESPACE users
    TEMPORARY TABLESPACE temp
    QUOTA UNLIMITED ON users;

-- 4. Permisos mínimos: conectarse y crear sus tablas
GRANT CREATE SESSION  TO pataverde;
GRANT CREATE TABLE    TO pataverde;
GRANT CREATE SEQUENCE TO pataverde;

-- =====================================================================
-- Siguiente paso: conéctate como PATAVERDE al mismo servicio y ejecuta
-- pataverde_oracle.sql.
--
-- Datos de conexión para ConexionBD (servidor local, puerto 1521):
--   URL     = jdbc:oracle:thin:@localhost:1521/XEPDB1
--   USUARIO = pataverde
--   CLAVE   = pataverde
-- =====================================================================
