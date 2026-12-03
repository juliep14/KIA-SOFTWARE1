-- ============================================================
-- Migración V3 - Épica 4 (Ventas)
-- ============================================================
SET SERVEROUTPUT ON;

-- 1) Tipo de venta (contado / financiación)
DECLARE
   v_count NUMBER;
BEGIN
   SELECT COUNT(*) INTO v_count
     FROM user_tab_columns
    WHERE table_name = 'TBL_SALE' AND column_name = 'SALE_TYPE';

   IF v_count = 0 THEN
      EXECUTE IMMEDIATE 'ALTER TABLE TBL_SALE ADD (SALE_TYPE VARCHAR2(9) DEFAULT ''cash'' NOT NULL)';
      EXECUTE IMMEDIATE 'ALTER TABLE TBL_SALE ADD CONSTRAINT CKC_SALE_TYPE_TBL_SALE '
                     || 'CHECK (SALE_TYPE IN (''cash'',''financing''))';
      DBMS_OUTPUT.PUT_LINE('SALE_TYPE agregada');
   ELSE
      DBMS_OUTPUT.PUT_LINE('SALE_TYPE ya existía');
   END IF;
END;
/

-- 2) Color del vehículo (el código ya la usa, pero el DDL original no la tenía)
DECLARE
   v_count NUMBER;
BEGIN
   SELECT COUNT(*) INTO v_count
     FROM user_tab_columns
    WHERE table_name = 'TBL_VEHICLE' AND column_name = 'VEH_COLOR';

   IF v_count = 0 THEN
      EXECUTE IMMEDIATE 'ALTER TABLE TBL_VEHICLE ADD (VEH_COLOR VARCHAR2(15))';
      DBMS_OUTPUT.PUT_LINE('VEH_COLOR agregada');
   ELSE
      DBMS_OUTPUT.PUT_LINE('VEH_COLOR ya existía');
   END IF;
END;
/

-- 3) Dato de ejemplo coherente: la venta 1002 está en progreso, es financiación
UPDATE TBL_SALE SET SALE_TYPE = 'financing' WHERE SALE_ID = 1002;

COMMIT;
