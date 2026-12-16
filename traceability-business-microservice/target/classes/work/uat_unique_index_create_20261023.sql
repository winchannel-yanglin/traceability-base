/*
============================================================
固特异溯源 Traceability — 唯一索引创建脚本（UAT/PROD 通用）
日期：2026-10-23
依据：会议 Excel「溯源唯一索引与业务逻辑」备注
  - 任务删除重复数据+索引优化
  - trace_mdm_qr_code：需要考虑代码后再加索引

执行原则：
1) 先跑应用去重任务（或本脚本 PART A 检查/清重）
2) 确认重复组数为 0 后再 CREATE UNIQUE
3) 生产低峰执行；大表建议 ONLINE=ON（需企业版）
4) 可重复执行（已存在则跳过）
============================================================
*/
SET NOCOUNT ON;
SET QUOTED_IDENTIFIER ON;
SET XACT_ABORT ON;
GO

/*------------------------------------------------------------
PART A — 加索引前重复检查（应全部为 0）
------------------------------------------------------------*/
PRINT '==== PART A: duplicate check ====';

SELECT 'hash QR_CODE' AS chk, COUNT(*) AS dup_groups
FROM (SELECT QR_CODE FROM dbo.trace_mdm_qr_code_hash GROUP BY QR_CODE HAVING COUNT(*)>1) x
UNION ALL
SELECT 'material serial+mat alive', COUNT(*)
FROM (SELECT tire_serial_no, material_no FROM dbo.trace_prod_material WHERE is_deleted=0 GROUP BY tire_serial_no, material_no HAVING COUNT(*)>1) x
UNION ALL
SELECT 'lable_qrcode lable+intercept alive', COUNT(*)
FROM (SELECT lable_code, intercept_qr_code FROM dbo.trace_lable_qrcode WHERE is_deleted=0 GROUP BY lable_code, intercept_qr_code HAVING COUNT(*)>1) x
UNION ALL
SELECT 'lable_pattern lable+sap alive', COUNT(*)
FROM (SELECT lable_code, tire_sap_code FROM dbo.trace_lable_pattern WHERE is_deleted=0 GROUP BY lable_code, tire_sap_code HAVING COUNT(*)>1) x
UNION ALL
SELECT 'product PROD_CODE alive', COUNT(*)
FROM (SELECT PROD_CODE FROM dbo.trace_mdm_product WHERE is_deleted=0 GROUP BY PROD_CODE HAVING COUNT(*)>1) x
UNION ALL
SELECT 'qr_code combo alive', COUNT(*)
FROM (SELECT qr_code, bead_barcode, gy_do_number FROM dbo.trace_mdm_qr_code WHERE is_deleted=0 GROUP BY qr_code, bead_barcode, gy_do_number HAVING COUNT(*)>1) x;
GO

/*------------------------------------------------------------
PART B — 会议「任务删除重复数据+索引优化」可直接加的唯一索引
（不含 / 或延后 trace_mdm_qr_code，见 PART C）
------------------------------------------------------------*/
PRINT '==== PART B: create unique indexes (safe set) ====';

-- 1) hash：UQ(QR_CODE)
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = N'UQ_trace_mdm_qr_code_hash_QR_CODE' AND object_id = OBJECT_ID(N'dbo.trace_mdm_qr_code_hash'))
BEGIN
    CREATE UNIQUE NONCLUSTERED INDEX UQ_trace_mdm_qr_code_hash_QR_CODE
    ON dbo.trace_mdm_qr_code_hash(QR_CODE);
    PRINT 'created UQ_trace_mdm_qr_code_hash_QR_CODE';
END
ELSE PRINT 'skip UQ_trace_mdm_qr_code_hash_QR_CODE';

-- 2) prod_material：过滤唯一 (tire_serial_no, material_no) WHERE is_deleted=0
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = N'UQ_trace_prod_material_serial_mat_alive' AND object_id = OBJECT_ID(N'dbo.trace_prod_material'))
BEGIN
    CREATE UNIQUE NONCLUSTERED INDEX UQ_trace_prod_material_serial_mat_alive
    ON dbo.trace_prod_material(tire_serial_no, material_no)
    WHERE is_deleted = 0;
    PRINT 'created UQ_trace_prod_material_serial_mat_alive';
END
ELSE PRINT 'skip UQ_trace_prod_material_serial_mat_alive';

-- 3) lable_qrcode：过滤唯一 (lable_code, intercept_qr_code)
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = N'UQ_trace_lable_qrcode_lable_intercept_alive' AND object_id = OBJECT_ID(N'dbo.trace_lable_qrcode'))
BEGIN
    CREATE UNIQUE NONCLUSTERED INDEX UQ_trace_lable_qrcode_lable_intercept_alive
    ON dbo.trace_lable_qrcode(lable_code, intercept_qr_code)
    WHERE is_deleted = 0;
    PRINT 'created UQ_trace_lable_qrcode_lable_intercept_alive';
END
ELSE PRINT 'skip UQ_trace_lable_qrcode_lable_intercept_alive';

-- 4) lable_pattern：过滤唯一 (lable_code, tire_sap_code)
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = N'UQ_trace_lable_pattern_lable_sap_alive' AND object_id = OBJECT_ID(N'dbo.trace_lable_pattern'))
BEGIN
    CREATE UNIQUE NONCLUSTERED INDEX UQ_trace_lable_pattern_lable_sap_alive
    ON dbo.trace_lable_pattern(lable_code, tire_sap_code)
    WHERE is_deleted = 0;
    PRINT 'created UQ_trace_lable_pattern_lable_sap_alive';
END
ELSE PRINT 'skip UQ_trace_lable_pattern_lable_sap_alive';

-- 5) product：过滤唯一 PROD_CODE
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = N'UQ_trace_mdm_product_PROD_CODE_alive' AND object_id = OBJECT_ID(N'dbo.trace_mdm_product'))
BEGIN
    CREATE UNIQUE NONCLUSTERED INDEX UQ_trace_mdm_product_PROD_CODE_alive
    ON dbo.trace_mdm_product(PROD_CODE)
    WHERE is_deleted = 0;
    PRINT 'created UQ_trace_mdm_product_PROD_CODE_alive';
END
ELSE PRINT 'skip UQ_trace_mdm_product_PROD_CODE_alive';

-- 6) qr_code_ver：已有 verAndCountry，无需再建
PRINT 'trace_mdm_qr_code_ver: existing UQ verAndCountry — skip';
GO

/*------------------------------------------------------------
PART C — trace_mdm_qr_code（需先完成代码验证场景）
会议键：过滤唯一 (qr_code, bead_barcode, gy_do_number) WHERE is_deleted=0
注意：同 qr 不同 gy_do_number 允许多行（合法）；仅拦完全相同组合的双活行。
默认注释，验证通过后再放开执行。
------------------------------------------------------------*/
PRINT '==== PART C: trace_mdm_qr_code (run after code verification) ====';

/*
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = N'UQ_trace_mdm_qr_code_qr_bead_do_alive' AND object_id = OBJECT_ID(N'dbo.trace_mdm_qr_code'))
BEGIN
    -- 加索引前再确认：
    -- SELECT qr_code, bead_barcode, gy_do_number, COUNT(*) c
    -- FROM dbo.trace_mdm_qr_code WHERE is_deleted=0
    -- GROUP BY qr_code, bead_barcode, gy_do_number HAVING COUNT(*)>1;

    CREATE UNIQUE NONCLUSTERED INDEX UQ_trace_mdm_qr_code_qr_bead_do_alive
    ON dbo.trace_mdm_qr_code(qr_code, bead_barcode, gy_do_number)
    WHERE is_deleted = 0;
    PRINT 'created UQ_trace_mdm_qr_code_qr_bead_do_alive';
END
ELSE PRINT 'skip UQ_trace_mdm_qr_code_qr_bead_do_alive';
*/

PRINT '==== DONE PART A-C ====';
PRINT '其余「索引优化」表 + 性能索引见同目录: uat_index_optimize_other_tables_20261023.sql';
GO

