-- V6: datos personales del cliente (identificacion, contacto y domicilio), como
-- los pide cualquier gestor de pagos para abrir una cuenta.
--
-- Las columnas aceptan NULL porque las cuentas creadas antes de esta version no
-- tienen esos datos: la app les pide completarlos desde "Editar perfil". Las
-- cuentas nuevas siempre los traen (el registro los exige).
ALTER TABLE cliente
    ADD COLUMN nombres                    VARCHAR(100),
    ADD COLUMN primer_apellido            VARCHAR(100),
    ADD COLUMN segundo_apellido           VARCHAR(100),
    ADD COLUMN fecha_nacimiento           DATE,
    ADD COLUMN curp                       VARCHAR(18),
    ADD COLUMN rfc                        VARCHAR(13),
    ADD COLUMN telefono                   VARCHAR(10),
    ADD COLUMN domicilio_calle            VARCHAR(150),
    ADD COLUMN domicilio_numero_exterior  VARCHAR(20),
    ADD COLUMN domicilio_numero_interior  VARCHAR(20),
    ADD COLUMN domicilio_colonia          VARCHAR(120),
    ADD COLUMN domicilio_codigo_postal    VARCHAR(5),
    ADD COLUMN domicilio_municipio        VARCHAR(120),
    ADD COLUMN domicilio_estado           VARCHAR(60),
    ADD COLUMN datos_actualizados_en      TIMESTAMPTZ;

-- Ultima linea de defensa: la aplicacion ya valida formato y digito verificador.
ALTER TABLE cliente
    ADD CONSTRAINT chk_cliente_curp     CHECK (curp IS NULL OR length(curp) = 18),
    ADD CONSTRAINT chk_cliente_rfc      CHECK (rfc IS NULL OR length(rfc) = 13),
    ADD CONSTRAINT chk_cliente_telefono CHECK (telefono IS NULL OR telefono ~ '^[0-9]{10}$'),
    ADD CONSTRAINT chk_cliente_cp       CHECK (domicilio_codigo_postal IS NULL OR domicilio_codigo_postal ~ '^[0-9]{5}$');

-- Una CURP y un RFC identifican a una sola persona: no puede haber dos cuentas
-- con el mismo. Indices parciales porque las cuentas anteriores los tienen en NULL.
CREATE UNIQUE INDEX uk_cliente_curp ON cliente (curp) WHERE curp IS NOT NULL;
CREATE UNIQUE INDEX uk_cliente_rfc  ON cliente (rfc)  WHERE rfc IS NOT NULL;
