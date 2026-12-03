-- RDS del Catalogo. Ejecutar UNA vez con el usuario administrador del RDS (admin).
-- Reemplace CAMBIAR_PASSWORD por la clave que pondra en DB_PASSWORD del .env de ec2-1-catalogo.
--   sed "s/CAMBIAR_PASSWORD/MiClaveSegura1/" sql/catalogo.sql | mysql -h <endpoint-rds-catalogo> -u admin -p
-- Las tablas las crea la aplicacion al arrancar (spring.jpa.hibernate.ddl-auto=update).

CREATE DATABASE IF NOT EXISTS catalogo_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

CREATE USER IF NOT EXISTS 'catalogo_app'@'%' IDENTIFIED BY 'CAMBIAR_PASSWORD';

-- Permisos acotados a su propia base: lectura/escritura y DDL minimo; sin DROP ni permisos globales.
GRANT SELECT, INSERT, UPDATE, DELETE, CREATE, ALTER, INDEX, REFERENCES
  ON catalogo_db.* TO 'catalogo_app'@'%';
FLUSH PRIVILEGES;
