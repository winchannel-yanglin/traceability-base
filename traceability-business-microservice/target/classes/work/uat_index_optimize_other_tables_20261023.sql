/*
============================================================
固特异溯源 — 会议「索引优化」其余表 + 性能索引补齐
日期：2026-10-23
依据：Excel 备注「索引优化」+ 20261015 索引评审未落地项
可重复执行；生产低峰执行
说明：PRINT 用字符串拼接；CREATE INDEX 与 IF 分批 GO，兼容 sqlcmd
============================================================
*/
USE Traceability;
GO
SET NOCOUNT ON;
SET QUOTED_IDENTIFIER ON;
SET ANSI_NULLS ON;
SET XACT_ABORT ON;
GO

/*------------------------------------------------------------
PART D0 — 加唯一前清重（软删保留最大 id）
------------------------------------------------------------*/
PRINT '==== PART D0: skip auto cleanup for customer_info/user_role/oevsrp/order_no_sign ====';
PRINT '这四张表不自动清重；建 UQ 前若有重复请业务确认后手工处理。';
GO

PRINT '==== PART D0b dup check (informational) ====';
SELECT 'order_no_sign nonempty' chk, COUNT(*) g FROM (
  SELECT order_no FROM dbo.order_no_sign WHERE is_deleted=0 AND order_no IS NOT NULL GROUP BY order_no HAVING COUNT(*)>1) x
UNION ALL SELECT 'cust_info', COUNT(*) FROM (
  SELECT cust_code FROM dbo.base_customer_info WHERE is_deleted=0 AND ISNULL(cust_code,'')<>'' GROUP BY cust_code HAVING COUNT(*)>1) x
UNION ALL SELECT 'user_role', COUNT(*) FROM (
  SELECT user_code, role_code FROM dbo.base_user_role WHERE is_deleted=0 GROUP BY user_code, role_code HAVING COUNT(*)>1) x
UNION ALL SELECT 'oevsrp oe', COUNT(*) FROM (
  SELECT sap_oe_code FROM dbo.trace_prod_material_oevsrp WHERE is_deleted=0 AND ISNULL(sap_oe_code,'')<>'' GROUP BY sap_oe_code HAVING COUNT(*)>1) x;
GO

/*------------------------------------------------------------
PART D — 业务唯一索引（每条独立 GO）
------------------------------------------------------------*/
PRINT '==== PART D unique indexes ====';
GO

IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = N'UQ_order_no_sign_order_alive' AND object_id = OBJECT_ID(N'dbo.order_no_sign'))
    CREATE UNIQUE NONCLUSTERED INDEX UQ_order_no_sign_order_alive
    ON dbo.order_no_sign(order_no)
    WHERE is_deleted = 0 AND order_no IS NOT NULL;
GO

IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = N'UQ_trace_rtm_order_time_order_alive' AND object_id = OBJECT_ID(N'dbo.trace_rtm_order_time_record'))
    CREATE UNIQUE NONCLUSTERED INDEX UQ_trace_rtm_order_time_order_alive
    ON dbo.trace_rtm_order_time_record(order_code)
    WHERE is_deleted = 0;
GO

IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = N'UQ_base_dict_parent_code_alive' AND object_id = OBJECT_ID(N'dbo.base_dict'))
    CREATE UNIQUE NONCLUSTERED INDEX UQ_base_dict_parent_code_alive
    ON dbo.base_dict(parent_code, dict_code)
    WHERE is_deleted = 0;
GO

IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = N'UQ_base_role_menu_alive' AND object_id = OBJECT_ID(N'dbo.base_role_menu'))
    CREATE UNIQUE NONCLUSTERED INDEX UQ_base_role_menu_alive
    ON dbo.base_role_menu(role_code, menu_code)
    WHERE is_deleted = 0;
GO

-- warehouse_dict.is_delete 为 varchar(1)，过滤常量必须是字符
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = N'UQ_warehouse_dict_code' AND object_id = OBJECT_ID(N'dbo.warehouse_dict'))
    CREATE UNIQUE NONCLUSTERED INDEX UQ_warehouse_dict_code
    ON dbo.warehouse_dict(warehouse_code)
    WHERE is_delete = '0';
GO

IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = N'UQ_rtm_order_master_order_alive' AND object_id = OBJECT_ID(N'dbo.rtm_order_master_data'))
    CREATE UNIQUE NONCLUSTERED INDEX UQ_rtm_order_master_order_alive
    ON dbo.rtm_order_master_data(order_no)
    WHERE is_deleted = 0;
GO

IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = N'UQ_trace_mdm_manifest_alive' AND object_id = OBJECT_ID(N'dbo.trace_mdm_manifest'))
    CREATE UNIQUE NONCLUSTERED INDEX UQ_trace_mdm_manifest_alive
    ON dbo.trace_mdm_manifest(grouping_qr_code, gy_do_number, item_no)
    WHERE is_deleted = 0;
GO

IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = N'UQ_oevsrp_oe_alive' AND object_id = OBJECT_ID(N'dbo.trace_prod_material_oevsrp'))
    CREATE UNIQUE NONCLUSTERED INDEX UQ_oevsrp_oe_alive
    ON dbo.trace_prod_material_oevsrp(sap_oe_code)
    WHERE is_deleted = 0 AND sap_oe_code IS NOT NULL;
GO

IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = N'UQ_base_customer_info_cust_alive' AND object_id = OBJECT_ID(N'dbo.base_customer_info'))
    CREATE UNIQUE NONCLUSTERED INDEX UQ_base_customer_info_cust_alive
    ON dbo.base_customer_info(cust_code)
    WHERE is_deleted = 0 AND cust_code IS NOT NULL;
GO

IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = N'UQ_base_user_role_alive' AND object_id = OBJECT_ID(N'dbo.base_user_role'))
    CREATE UNIQUE NONCLUSTERED INDEX UQ_base_user_role_alive
    ON dbo.base_user_role(user_code, role_code)
    WHERE is_deleted = 0;
GO

/*------------------------------------------------------------
PART E — 冗余清理 + 查询性能索引（不加业务唯一）
------------------------------------------------------------*/
PRINT '==== PART E drop redundant + perf indexes ====';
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
    CREATE NONCLUSTERED INDEX IX_trans_order_type_cust_del
        ON dbo.trace_trans (order_no, trans_type, cust_type, is_deleted);
GO
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE object_id = OBJECT_ID(N'dbo.trace_trans') AND name = N'IX_trans_qr_cust_type_del')
    CREATE NONCLUSTERED INDEX IX_trans_qr_cust_type_del
        ON dbo.trace_trans (qr_code, cust_type, trans_type, is_deleted)
        INCLUDE (sap_custno, cust_name, time_stamp, order_no, bead_barcode);
GO
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE object_id = OBJECT_ID(N'dbo.trace_trans') AND name = N'IX_trans_br_cust_type_del')
    CREATE NONCLUSTERED INDEX IX_trans_br_cust_type_del
        ON dbo.trace_trans (bead_barcode, cust_type, trans_type, is_deleted)
        INCLUDE (qr_code, order_no, gy_do_number, sku_code);
GO

IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE object_id = OBJECT_ID(N'dbo.spout_trace_trans') AND name = N'IX_spout_br_cust_type_del')
    CREATE NONCLUSTERED INDEX IX_spout_br_cust_type_del
        ON dbo.spout_trace_trans (bead_barcode, sap_custno, trans_type, is_deleted);
GO

IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE object_id = OBJECT_ID(N'dbo.trace_mdm_qr_code_hash') AND name = N'IX_hash_qrcode_version')
    CREATE NONCLUSTERED INDEX IX_hash_qrcode_version ON dbo.trace_mdm_qr_code_hash (QR_CODE, VERSION);
GO

IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE object_id = OBJECT_ID(N'dbo.trace_prod_material') AND name = N'IX_tpm_tire_material')
    CREATE NONCLUSTERED INDEX IX_tpm_tire_material
        ON dbo.trace_prod_material (tire_serial_no, material_no)
        INCLUDE (is_deleted, production_week, source);
GO

IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE object_id = OBJECT_ID(N'dbo.order_no_record') AND name = N'IX_order_no_record_no_status')
    CREATE NONCLUSTERED INDEX IX_order_no_record_no_status
        ON dbo.order_no_record (order_no, order_status)
        INCLUDE (is_deleted);
GO

IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE object_id = OBJECT_ID(N'dbo.base_call_record') AND name = N'IX_call_gy_do_number')
    CREATE NONCLUSTERED INDEX IX_call_gy_do_number ON dbo.base_call_record (gy_do_number);
GO
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE object_id = OBJECT_ID(N'dbo.base_call_record') AND name = N'IX_call_grouping_qr_code')
    CREATE NONCLUSTERED INDEX IX_call_grouping_qr_code ON dbo.base_call_record (grouping_qr_code);
GO

IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE object_id = OBJECT_ID(N'dbo.base_customer_gps') AND name = N'IX_gps_cust_id_del')
    CREATE NONCLUSTERED INDEX IX_gps_cust_id_del
        ON dbo.base_customer_gps (cust_id, is_deleted)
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

PRINT '==== verify all new indexes ====';
SELECT OBJECT_NAME(i.object_id) AS table_name, i.name, i.is_unique, i.filter_definition
FROM sys.indexes i
WHERE i.name LIKE N'UQ_%' OR i.name LIKE N'IX_%' OR i.name IN (N'GYDONUMBERASC')
ORDER BY table_name, i.name;
PRINT '==== DONE ====';
GO
