-- V7: identificadores de proveedor para el catalogo de ejemplo que agrego V5.
--
-- Producto.disponible() exige id_servicio_proveedor e id_producto_proveedor (son
-- los que viajan en sendTx). V5 no los asigno, asi que AT&T, Unefon, Bait,
-- Telmex, Agua, Gas natural, izzi y Totalplay aparecian sin productos. Son
-- numeros de ejemplo (como los de V3): solo los usa el modo demostracion o el
-- simulador; el catalogo real de GestoPago trae los suyos.
UPDATE servicio s SET id_servicio_proveedor = v.id
FROM (VALUES ('TAE_ATT', 1005), ('TAE_UNEFON', 1006), ('TAE_BAIT', 1007), ('TELMEX', 1008),
             ('AGUA', 1009), ('GAS_NATURAL', 1010), ('IZZI', 1011), ('TOTALPLAY', 1012)) AS v(codigo, id)
WHERE s.id_servicio = v.codigo
  AND s.origen = 'SEMILLA'
  AND s.id_servicio_proveedor IS NULL;

UPDATE producto p SET id_producto_proveedor = v.id
FROM (VALUES ('ATT_050', 2201), ('ATT_100', 2202), ('ATT_200', 2203),
             ('UNE_050', 2301), ('UNE_100', 2302),
             ('BAIT_050', 2401), ('BAIT_100', 2402),
             ('TELMEX_PAGO', 3101), ('AGUA_PAGO', 3201), ('GAS_PAGO', 3301),
             ('IZZI_PAGO', 4101), ('TPLAY_PAGO', 4201)) AS v(codigo, id)
WHERE p.id_producto = v.codigo
  AND p.origen = 'SEMILLA'
  AND p.id_producto_proveedor IS NULL;
