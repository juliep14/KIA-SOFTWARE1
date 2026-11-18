-- ============================================================
-- Migración V2
-- Ejecutar sobre una base ya creada para aplicar los cambios
-- sin borrar los datos existentes.
-- ============================================================

SET SERVEROUTPUT ON;

-- 1) Permitir el estado 'maintenance' en las unidades.
--    El tamaño de la columna debe crecer porque 'maintenance' tiene 11 caracteres.
DECLARE
   v_count NUMBER;
BEGIN
   SELECT COUNT(*) INTO v_count
     FROM user_constraints
    WHERE table_name = 'TBL_VEHICLE'
      AND constraint_name = 'CKC_VEH_STATUS_TBL_VEHI';

   IF v_count > 0 THEN
      EXECUTE IMMEDIATE 'ALTER TABLE TBL_VEHICLE DROP CONSTRAINT CKC_VEH_STATUS_TBL_VEHI';
   END IF;

   EXECUTE IMMEDIATE 'ALTER TABLE TBL_VEHICLE MODIFY (VEH_STATUS VARCHAR2(12))';
   EXECUTE IMMEDIATE 'ALTER TABLE TBL_VEHICLE ADD CONSTRAINT CKC_VEH_STATUS_TBL_VEHI '
                  || 'CHECK (VEH_STATUS IN (''available'',''reserved'',''sold'',''maintenance''))';
END;
/

-- 2) Unicidad del teléfono por tabla.
--    Un empleado también puede ser cliente, por lo que el mismo teléfono
--    puede existir una vez en TBL_EMPLOYEE y una vez en TBL_CUSTOMER,
--    pero no repetirse dentro de la misma tabla.
DECLARE
   v_count NUMBER;
BEGIN
   SELECT COUNT(*) INTO v_count
     FROM user_constraints
    WHERE table_name = 'TBL_EMPLOYEE'
      AND constraint_name = 'UK_EMP_PHONE';

   IF v_count = 0 THEN
      EXECUTE IMMEDIATE 'ALTER TABLE TBL_EMPLOYEE ADD CONSTRAINT UK_EMP_PHONE UNIQUE (EMP_PHONE)';
   END IF;

   SELECT COUNT(*) INTO v_count
     FROM user_constraints
    WHERE table_name = 'TBL_CUSTOMER'
      AND constraint_name = 'UK_CUS_PHONE';

   IF v_count = 0 THEN
      EXECUTE IMMEDIATE 'ALTER TABLE TBL_CUSTOMER ADD CONSTRAINT UK_CUS_PHONE UNIQUE (CUS_PHONE)';
   END IF;
END;
/

COMMIT;
