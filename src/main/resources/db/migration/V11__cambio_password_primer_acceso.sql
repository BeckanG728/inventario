ALTER TABLE usuario
    ADD COLUMN cambio_password_pendiente BOOLEAN NOT NULL DEFAULT TRUE;

-- Las cuentas ya existentes conservan su contraseña actual como definitiva.
UPDATE usuario SET cambio_password_pendiente = FALSE;
