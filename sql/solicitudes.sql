-- RDS de Solicitudes. Ejecutar UNA vez con el usuario administrador del RDS (admin).
-- Reemplace CAMBIAR_PASSWORD por la clave que pondra en DB_PASSWORD del .env de ec2-2-solicitudes.
--   sed "s/CAMBIAR_PASSWORD/MiClaveSegura2/" sql/solicitudes.sql | mysql -h <endpoint-rds-solicitudes> -u admin -p
-- Las tablas las crea la aplicacion al arrancar (spring.jpa.hibernate.ddl-auto=update).

CREATE DATABASE IF NOT EXISTS solicitudes_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

CREATE USER IF NOT EXISTS 'solicitudes_app'@'%' IDENTIFIED BY 'CAMBIAR_PASSWORD';

GRANT SELECT, INSERT, UPDATE, DELETE, CREATE, ALTER, INDEX, REFERENCES
  ON solicitudes_db.* TO 'solicitudes_app'@'%';
FLUSH PRIVILEGES;
