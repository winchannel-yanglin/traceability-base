/*
============================================================
固特异溯源 Traceability — 唯一索引 + 清重 + 性能索引（合并版）
日期：2026-10-23
库名：Traceability（UAT/PROD 通用，可重复执行）

执行顺序：
  0  清重（P0 任务表 + 索引优化表）
  1  重复检查（期望全 0）
  2  唯一索引 — 会议「任务删除重复数据+索引优化」
  3  唯一索引 — 会议「索引优化」其余表
  4  冗余索引 DROP + 查询性能索引
  5  trace_mdm_qr_code 组合唯一（默认注释，验证后再开）

前置：
  - 已部署含 uniqueDataCleanupTask 的 traceability-business-microservice
  - 生产低峰；大表可加 WITH (ONLINE=ON)（企业版）
  - hash 清重为物理删除，执行前建议备份该表
============================================================
*/
USE Traceability;
GO
SET NOCOUNT ON;
SET QUOTED_IDENTIFIER ON;
SET ANSI_NULLS ON;
SET XACT_ABORT ON;
GO

/*################################################################
PART 0 — 清重（软删保留最大 id；hash 物理删多余行）
################################################################*/
PRINT '==== PART 0: cleanup duplicates ====';
BEGIN TRAN;

-- hash：无 is_deleted，物理删
;WITH d AS (
    SELECT HASH_ID, ROW_NUMBER() OVER (PARTITION BY QR_CODE ORDER BY HASH_ID DESC) rn
    FROM dbo.trace_mdm_qr_code_hash
)
DELETE t FROM dbo.trace_mdm_qr_code_hash t INNER JOIN d ON t.HASH_ID = d.HASH_ID WHERE d.rn > 1;
PRINT 'hash hard=' + CAST(@@ROWCOUNT AS varchar(20));

;WITH d AS (
    SELECT id, ROW_NUMBER() OVER (PARTITION BY tire_serial_no, material_no ORDER BY id DESC) rn
    FROM dbo.trace_prod_material WHERE is_deleted = 0
)
UPDATE t SET is_deleted = 1, updated_time = GETDATE(), updated_by = 'uniq_cleanup_job'
FROM dbo.trace_prod_material t INNER JOIN d ON t.id = d.id WHERE d.rn > 1;
PRINT 'material soft=' + CAST(@@ROWCOUNT AS varchar(20));

;WITH d AS (
    SELECT id, ROW_NUMBER() OVER (PARTITION BY lable_code, intercept_qr_code ORDER BY id DESC) rn
    FROM dbo.trace_lable_qrcode WHERE is_deleted = 0
)
UPDATE t SET is_deleted = 1, updated_time = GETDATE(), updated_by = 'uniq_cleanup_job'
FROM dbo.trace_lable_qrcode t INNER JOIN d ON t.id = d.id WHERE d.rn > 1;
PRINT 'lable_qrcode soft=' + CAST(@@ROWCOUNT AS varchar(20));

;WITH d AS (
    SELECT id, ROW_NUMBER() OVER (PARTITION BY lable_code, tire_sap_code ORDER BY id DESC) rn
    FROM dbo.trace_lable_pattern WHERE is_deleted = 0
)
UPDATE t SET is_deleted = 1, updated_time = GETDATE(), updated_by = 'uniq_cleanup_job'
FROM dbo.trace_lable_pattern t INNER JOIN d ON t.id = d.id WHERE d.rn > 1;
PRINT 'lable_pattern soft=' + CAST(@@ROWCOUNT AS varchar(20));

;WITH d AS (
    SELECT PROD_ID AS id, ROW_NUMBER() OVER (PARTITION BY PROD_CODE ORDER BY PROD_ID DESC) rn
    FROM dbo.trace_mdm_product WHERE is_deleted = 0
)
UPDATE t SET is_deleted = 1, UPDATED_TIME = GETDATE(), UPDATED_BY = 'uniq_cleanup_job'
FROM dbo.trace_mdm_product t INNER JOIN d ON t.PROD_ID = d.id WHERE d.rn > 1;
PRINT 'product soft=' + CAST(@@ROWCOUNT AS varchar(20));

;WITH d AS (
    SELECT id, ROW_NUMBER() OVER (PARTITION BY qr_code, bead_barcode, gy_do_number ORDER BY id DESC) rn
    FROM dbo.trace_mdm_qr_code WHERE is_deleted = 0
)
UPDATE t SET is_deleted = 1, updated_time = GETDATE(), updated_by = 'uniq_cleanup_job'
FROM dbo.trace_mdm_qr_code t INNER JOIN d ON t.id = d.id WHERE d.rn > 1;
PRINT 'qr_code combo soft=' + CAST(@@ROWCOUNT AS varchar(20));

-- 不自动清重（需业务确认后手工处理）：order_no_sign / base_customer_info / base_user_role / oevsrp
-- 若 PART 1 检查仍有重复，建对应 UQ 前请人工确认并单独清重

COMMIT;
GO

/*################################################################
PART 1 — 重复检查（应全部为 0，再继续建唯一）
################################################################*/
PRINT '==== PART 1: duplicate check (expect all 0) ====';
SELECT 'hash' chk, COUNT(*) g FROM (SELECT QR_CODE FROM dbo.trace_mdm_qr_code_hash GROUP BY QR_CODE HAVING COUNT(*)>1) x
UNION ALL SELECT 'material', COUNT(*) FROM (SELECT tire_serial_no, material_no FROM dbo.trace_prod_material WHERE is_deleted=0 GROUP BY tire_serial_no, material_no HAVING COUNT(*)>1) x
UNION ALL SELECT 'lable_qrcode', COUNT(*) FROM (SELECT lable_code, intercept_qr_code FROM dbo.trace_lable_qrcode WHERE is_deleted=0 GROUP BY lable_code, intercept_qr_code HAVING COUNT(*)>1) x
UNION ALL SELECT 'lable_pattern', COUNT(*) FROM (SELECT lable_code, tire_sap_code FROM dbo.trace_lable_pattern WHERE is_deleted=0 GROUP BY lable_code, tire_sap_code HAVING COUNT(*)>1) x
UNION ALL SELECT 'product', COUNT(*) FROM (SELECT PROD_CODE FROM dbo.trace_mdm_product WHERE is_deleted=0 GROUP BY PROD_CODE HAVING COUNT(*)>1) x
UNION ALL SELECT 'qr_combo', COUNT(*) FROM (SELECT qr_code, bead_barcode, gy_do_number FROM dbo.trace_mdm_qr_code WHERE is_deleted=0 GROUP BY qr_code, bead_barcode, gy_do_number HAVING COUNT(*)>1) x
UNION ALL SELECT 'order_no_sign', COUNT(*) FROM (SELECT order_no FROM dbo.order_no_sign WHERE is_deleted=0 AND order_no IS NOT NULL GROUP BY order_no HAVING COUNT(*)>1) x
UNION ALL SELECT 'order_time', COUNT(*) FROM (SELECT order_code FROM dbo.trace_rtm_order_time_record WHERE is_deleted=0 GROUP BY order_code HAVING COUNT(*)>1) x
UNION ALL SELECT 'dict', COUNT(*) FROM (SELECT parent_code, dict_code FROM dbo.base_dict WHERE is_deleted=0 GROUP BY parent_code, dict_code HAVING COUNT(*)>1) x
UNION ALL SELECT 'role_menu', COUNT(*) FROM (SELECT role_code, menu_code FROM dbo.base_role_menu WHERE is_deleted=0 GROUP BY role_code, menu_code HAVING COUNT(*)>1) x
UNION ALL SELECT 'warehouse', COUNT(*) FROM (SELECT warehouse_code FROM dbo.warehouse_dict WHERE ISNULL(warehouse_code,'')<>'' GROUP BY warehouse_code HAVING COUNT(*)>1) x
UNION ALL SELECT 'rtm_order', COUNT(*) FROM (SELECT order_no FROM dbo.rtm_order_master_data WHERE is_deleted=0 GROUP BY order_no HAVING COUNT(*)>1) x
UNION ALL SELECT 'manifest', COUNT(*) FROM (SELECT grouping_qr_code, gy_do_number, item_no FROM dbo.trace_mdm_manifest WHERE is_deleted=0 GROUP BY grouping_qr_code, gy_do_number, item_no HAVING COUNT(*)>1) x
UNION ALL SELECT 'oevsrp', COUNT(*) FROM (SELECT sap_oe_code FROM dbo.trace_prod_material_oevsrp WHERE is_deleted=0 AND ISNULL(sap_oe_code,'')<>'' GROUP BY sap_oe_code HAVING COUNT(*)>1) x
UNION ALL SELECT 'cust_info', COUNT(*) FROM (SELECT cust_code FROM dbo.base_customer_info WHERE is_deleted=0 AND ISNULL(cust_code,'')<>'' GROUP BY cust_code HAVING COUNT(*)>1) x
UNION ALL SELECT 'user_role', COUNT(*) FROM (SELECT user_code, role_code FROM dbo.base_user_role WHERE is_deleted=0 GROUP BY user_code, role_code HAVING COUNT(*)>1) x;
GO

/*################################################################
PART 2 — 唯一索引（任务删除重复数据+索引优化）
################################################################*/
PRINT '==== PART 2: unique indexes (P0 set) ====';
GO

IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = N'UQ_trace_mdm_qr_code_hash_QR_CODE' AND object_id = OBJECT_ID(N'dbo.trace_mdm_qr_code_hash'))
    CREATE UNIQUE NONCLUSTERED INDEX UQ_trace_mdm_qr_code_hash_QR_CODE ON dbo.trace_mdm_qr_code_hash(QR_CODE);
GO
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = N'UQ_trace_prod_material_serial_mat_alive' AND object_id = OBJECT_ID(N'dbo.trace_prod_material'))
    CREATE UNIQUE NONCLUSTERED INDEX UQ_trace_prod_material_serial_mat_alive ON dbo.trace_prod_material(tire_serial_no, material_no) WHERE is_deleted = 0;
GO
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = N'UQ_trace_lable_qrcode_lable_intercept_alive' AND object_id = OBJECT_ID(N'dbo.trace_lable_qrcode'))
    CREATE UNIQUE NONCLUSTERED INDEX UQ_trace_lable_qrcode_lable_intercept_alive ON dbo.trace_lable_qrcode(lable_code, intercept_qr_code) WHERE is_deleted = 0;
GO
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = N'UQ_trace_lable_pattern_lable_sap_alive' AND object_id = OBJECT_ID(N'dbo.trace_lable_pattern'))
    CREATE UNIQUE NONCLUSTERED INDEX UQ_trace_lable_pattern_lable_sap_alive ON dbo.trace_lable_pattern(lable_code, tire_sap_code) WHERE is_deleted = 0;
GO
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = N'UQ_trace_mdm_product_PROD_CODE_alive' AND object_id = OBJECT_ID(N'dbo.trace_mdm_product'))
    CREATE UNIQUE NONCLUSTERED INDEX UQ_trace_mdm_product_PROD_CODE_alive ON dbo.trace_mdm_product(PROD_CODE) WHERE is_deleted = 0;
GO
PRINT 'trace_mdm_qr_code_ver: existing UQ verAndCountry — skip';
GO

/*################################################################
PART 3 — 唯一索引（其余索引优化表）
################################################################*/
PRINT '==== PART 3: unique indexes (other opt tables) ====';
GO

IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = N'UQ_order_no_sign_order_alive' AND object_id = OBJECT_ID(N'dbo.order_no_sign'))
    CREATE UNIQUE NONCLUSTERED INDEX UQ_order_no_sign_order_alive ON dbo.order_no_sign(order_no) WHERE is_deleted = 0 AND order_no IS NOT NULL;
GO
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = N'UQ_trace_rtm_order_time_order_alive' AND object_id = OBJECT_ID(N'dbo.trace_rtm_order_time_record'))
    CREATE UNIQUE NONCLUSTERED INDEX UQ_trace_rtm_order_time_order_alive ON dbo.trace_rtm_order_time_record(order_code) WHERE is_deleted = 0;
GO
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = N'UQ_base_dict_parent_code_alive' AND object_id = OBJECT_ID(N'dbo.base_dict'))
    CREATE UNIQUE NONCLUSTERED INDEX UQ_base_dict_parent_code_alive ON dbo.base_dict(parent_code, dict_code) WHERE is_deleted = 0;
GO
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = N'UQ_base_role_menu_alive' AND object_id = OBJECT_ID(N'dbo.base_role_menu'))
    CREATE UNIQUE NONCLUSTERED INDEX UQ_base_role_menu_alive ON dbo.base_role_menu(role_code, menu_code) WHERE is_deleted = 0;
GO
-- warehouse_dict.is_delete = varchar(1)
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = N'UQ_warehouse_dict_code' AND object_id = OBJECT_ID(N'dbo.warehouse_dict'))
    CREATE UNIQUE NONCLUSTERED INDEX UQ_warehouse_dict_code ON dbo.warehouse_dict(warehouse_code) WHERE is_delete = '0';
GO
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = N'UQ_rtm_order_master_order_alive' AND object_id = OBJECT_ID(N'dbo.rtm_order_master_data'))
    CREATE UNIQUE NONCLUSTERED INDEX UQ_rtm_order_master_order_alive ON dbo.rtm_order_master_data(order_no) WHERE is_deleted = 0;
GO
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = N'UQ_trace_mdm_manifest_alive' AND object_id = OBJECT_ID(N'dbo.trace_mdm_manifest'))
    CREATE UNIQUE NONCLUSTERED INDEX UQ_trace_mdm_manifest_alive ON dbo.trace_mdm_manifest(grouping_qr_code, gy_do_number, item_no) WHERE is_deleted = 0;
GO
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = N'UQ_oevsrp_oe_alive' AND object_id = OBJECT_ID(N'dbo.trace_prod_material_oevsrp'))
    CREATE UNIQUE NONCLUSTERED INDEX UQ_oevsrp_oe_alive ON dbo.trace_prod_material_oevsrp(sap_oe_code) WHERE is_deleted = 0 AND sap_oe_code IS NOT NULL;
GO
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = N'UQ_base_customer_info_cust_alive' AND object_id = OBJECT_ID(N'dbo.base_customer_info'))
    CREATE UNIQUE NONCLUSTERED INDEX UQ_base_customer_info_cust_alive ON dbo.base_customer_info(cust_code) WHERE is_deleted = 0 AND cust_code IS NOT NULL;
GO
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = N'UQ_base_user_role_alive' AND object_id = OBJECT_ID(N'dbo.base_user_role'))
    CREATE UNIQUE NONCLUSTERED INDEX UQ_base_user_role_alive ON dbo.base_user_role(user_code, role_code) WHERE is_deleted = 0;
GO

/*################################################################
PART 4 — 冗余 DROP + 性能索引（流水/日志不加业务唯一）
################################################################*/
PRINT '==== PART 4: drop redundant + perf indexes ====';
GO

IF EXISTS (SELECT 1 FROM sys.indexes WHERE object_id = OBJECT_ID(N'dbo.base_customer_gps') AND name = N'GPSID')
    DROP INDEX GPSID ON dbo.base_customer_gps;
GO
IF EXISTS (SELECT 1 FROM sys.indexes WHERE object_id = OBJECT_ID(N'dbo.spout_trace_trans') AND name = N'BRCODEASC_copy1')
    DROP INDEX BRCODEASC_copy1 ON dbo.spout_trace_trans;
GO
IF EXISTS (SELECT 1 FROM sys.indexes WHERE object_id = OBJECT_ID(N'dbo.spout_trace_trans') AND name = N'CUSTUYPEASC_copy1')
    DROP INDEX CUSTUYPEASC_copy1 ON dbo.spout_trace_trans;
GO
IF EXISTS (SELECT 1 FROM sys.indexes WHERE object_id = OBJECT_ID(N'dbo.spout_trace_trans') AND name = N'TRANSTYPEASC_copy1')
    DROP INDEX TRANSTYPEASC_copy1 ON dbo.spout_trace_trans;
GO
IF EXISTS (SELECT 1 FROM sys.indexes WHERE object_id = OBJECT_ID(N'dbo.trace_mdm_qr_code') AND name = N'SOURCEASC')
    DROP INDEX SOURCEASC ON dbo.trace_mdm_qr_code;
GO
IF EXISTS (SELECT 1 FROM sys.indexes WHERE object_id = OBJECT_ID(N'dbo.trace_mdm_qr_code_hash') AND name = N'VERSIONASC')
    DROP INDEX VERSIONASC ON dbo.trace_mdm_qr_code_hash;
GO
IF EXISTS (SELECT 1 FROM sys.indexes WHERE object_id = OBJECT_ID(N'dbo.trace_mdm_qr_code_hash') AND name = N'QRCODEASC')
    DROP INDEX QRCODEASC ON dbo.trace_mdm_qr_code_hash;
GO

IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE object_id = OBJECT_ID(N'dbo.trace_mdm_qr_code') AND name = N'GYDONUMBERASC')
    CREATE NONCLUSTERED INDEX GYDONUMBERASC ON dbo.trace_mdm_qr_code (gy_do_number);
GO
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE object_id = OBJECT_ID(N'dbo.trace_mdm_qr_code') AND name = N'IX_qr_grouping_qr_code')
    CREATE NONCLUSTERED INDEX IX_qr_grouping_qr_code ON dbo.trace_mdm_qr_code (grouping_qr_code);
GO
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE object_id = OBJECT_ID(N'dbo.trace_mdm_qr_code') AND name = N'IX_qr_bead_qrcode_del')
    CREATE NONCLUSTERED INDEX IX_qr_bead_qrcode_del ON dbo.trace_mdm_qr_code (bead_barcode, qr_code, is_deleted);
GO

IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE object_id = OBJECT_ID(N'dbo.trace_trans') AND name = N'GYDONUMBERASC')
    CREATE NONCLUSTERED INDEX GYDONUMBERASC ON dbo.trace_trans (gy_do_number);
GO
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE object_id = OBJECT_ID(N'dbo.trace_trans') AND name = N'IX_trans_order_type_cust_del')
    CREATE NONCLUSTERED INDEX IX_trans_order_type_cust_del ON dbo.trace_trans (order_no, trans_type, cust_type, is_deleted);
GO
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE object_id = OBJECT_ID(N'dbo.trace_trans') AND name = N'IX_trans_qr_cust_type_del')
    CREATE NONCLUSTERED INDEX IX_trans_qr_cust_type_del ON dbo.trace_trans (qr_code, cust_type, trans_type, is_deleted)
    INCLUDE (sap_custno, cust_name, time_stamp, order_no, bead_barcode);
GO
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE object_id = OBJECT_ID(N'dbo.trace_trans') AND name = N'IX_trans_br_cust_type_del')
    CREATE NONCLUSTERED INDEX IX_trans_br_cust_type_del ON dbo.trace_trans (bead_barcode, cust_type, trans_type, is_deleted)
    INCLUDE (qr_code, order_no, gy_do_number, sku_code);
GO

IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE object_id = OBJECT_ID(N'dbo.spout_trace_trans') AND name = N'IX_spout_br_cust_type_del')
    CREATE NONCLUSTERED INDEX IX_spout_br_cust_type_del ON dbo.spout_trace_trans (bead_barcode, sap_custno, trans_type, is_deleted);
GO
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE object_id = OBJECT_ID(N'dbo.trace_mdm_qr_code_hash') AND name = N'IX_hash_qrcode_version')
    CREATE NONCLUSTERED INDEX IX_hash_qrcode_version ON dbo.trace_mdm_qr_code_hash (QR_CODE, VERSION);
GO
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE object_id = OBJECT_ID(N'dbo.trace_prod_material') AND name = N'IX_tpm_tire_material')
    CREATE NONCLUSTERED INDEX IX_tpm_tire_material ON dbo.trace_prod_material (tire_serial_no, material_no)
    INCLUDE (is_deleted, production_week, source);
GO
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE object_id = OBJECT_ID(N'dbo.order_no_record') AND name = N'IX_order_no_record_no_status')
    CREATE NONCLUSTERED INDEX IX_order_no_record_no_status ON dbo.order_no_record (order_no, order_status) INCLUDE (is_deleted);
GO
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE object_id = OBJECT_ID(N'dbo.base_call_record') AND name = N'IX_call_gy_do_number')
    CREATE NONCLUSTERED INDEX IX_call_gy_do_number ON dbo.base_call_record (gy_do_number);
GO
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE object_id = OBJECT_ID(N'dbo.base_call_record') AND name = N'IX_call_grouping_qr_code')
    CREATE NONCLUSTERED INDEX IX_call_grouping_qr_code ON dbo.base_call_record (grouping_qr_code);
GO
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE object_id = OBJECT_ID(N'dbo.base_customer_gps') AND name = N'IX_gps_cust_id_del')
    CREATE NONCLUSTERED INDEX IX_gps_cust_id_del ON dbo.base_customer_gps (cust_id, is_deleted)
    INCLUDE (gps_lon, gps_lat, factory_name, factory_address, factory_type);
GO
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE object_id = OBJECT_ID(N'dbo.trace_rtm_order_time_record') AND name = N'IX_rtm_time_deliv_vbeln')
    CREATE NONCLUSTERED INDEX IX_rtm_time_deliv_vbeln ON dbo.trace_rtm_order_time_record (rtm_deliv_vbeln);
GO
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE object_id = OBJECT_ID(N'dbo.rtm_order_master_data') AND name = N'IX_rtm_master_gy_do')
    CREATE NONCLUSTERED INDEX IX_rtm_master_gy_do ON dbo.rtm_order_master_data (gy_do_number) WHERE is_deleted = 0;
GO
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE object_id = OBJECT_ID(N'dbo.rtm_order_master_data') AND name = N'IX_rtm_master_sp_del')
    CREATE NONCLUSTERED INDEX IX_rtm_master_sp_del ON dbo.rtm_order_master_data (sp_code, is_deleted);
GO
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE object_id = OBJECT_ID(N'dbo.SPE_GY_TRACE_SYNC_TRACE_MASTER') AND name = N'IX_sync_master_qrcode')
    CREATE NONCLUSTERED INDEX IX_sync_master_qrcode ON dbo.SPE_GY_TRACE_SYNC_TRACE_MASTER (QRCODE);
GO
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE object_id = OBJECT_ID(N'dbo.SPE_GY_TRACE_SYNC_TRACE_MASTER') AND name = N'IX_sync_master_gydo')
    CREATE NONCLUSTERED INDEX IX_sync_master_gydo ON dbo.SPE_GY_TRACE_SYNC_TRACE_MASTER (GYDONUMBER);
GO
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE object_id = OBJECT_ID(N'dbo.SPE_GY_TRACE_SYNC_TRACE_MASTER') AND name = N'IX_sync_master_qr_status')
    CREATE NONCLUSTERED INDEX IX_sync_master_qr_status ON dbo.SPE_GY_TRACE_SYNC_TRACE_MASTER (QRCODE, STATUS);
GO
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE object_id = OBJECT_ID(N'dbo.SPE_GY_TRACE_SFTP_ANALYSIS_LOG_DETAIL') AND name = N'IX_sftp_detail_analysis_id')
    CREATE NONCLUSTERED INDEX IX_sftp_detail_analysis_id ON dbo.SPE_GY_TRACE_SFTP_ANALYSIS_LOG_DETAIL (SFTP_ANALYSIS_ID);
GO

/*################################################################
PART 5 — trace_mdm_qr_code 组合唯一（默认注释，场景验证后再执行）
会议键：UQ(qr_code, bead_barcode, gy_do_number) WHERE is_deleted=0
################################################################*/
PRINT '==== PART 5: qr_code combo UQ (commented by default) ====';
/*
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = N'UQ_trace_mdm_qr_code_qr_bead_do_alive' AND object_id = OBJECT_ID(N'dbo.trace_mdm_qr_code'))
    CREATE UNIQUE NONCLUSTERED INDEX UQ_trace_mdm_qr_code_qr_bead_do_alive
    ON dbo.trace_mdm_qr_code(qr_code, bead_barcode, gy_do_number)
    WHERE is_deleted = 0;
GO
*/

PRINT '==== PART 6: verify ====';
SELECT OBJECT_NAME(i.object_id) AS table_name, i.name, i.is_unique, i.filter_definition
FROM sys.indexes i
WHERE i.name LIKE N'UQ_%' OR i.name LIKE N'IX_%' OR i.name IN (N'GYDONUMBERASC')
ORDER BY table_name, i.name;
PRINT '==== ALL DONE ====';
GO
