-- =============================================================================
-- Traceability UAT 索引治理脚本
-- 库: gy-ap-cn-qr-stg-db-02 / Traceability
-- 依据: 现网 sys.indexes + dm_db_missing_index_* + Mapper/Service 高频条件
-- 说明: 先 DROP 冗余，再 CREATE；大表建议业务低峰执行；执行前自行备份/确认
-- =============================================================================

USE Traceability;
GO
SET NOCOUNT ON;
SET QUOTED_IDENTIFIER ON;
SET ANSI_NULLS ON;
GO

/* --------------------------------------------------------------------------
   一、建议删除（冗余 / 完全被 PK 覆盖 / 单列无选择性且无实际收益）
   -------------------------------------------------------------------------- */

-- 1) base_customer_gps.GPSID：唯一索引键就是 id，与聚簇主键完全重复
IF EXISTS (SELECT 1 FROM sys.indexes WHERE object_id = OBJECT_ID(N'dbo.base_customer_gps') AND name = N'GPSID')
    DROP INDEX GPSID ON dbo.base_customer_gps;
GO

-- 2) spout_trace_trans 三张 *_copy1 单列索引：表仅几十行，usage=0，命名也是拷贝残留
IF EXISTS (SELECT 1 FROM sys.indexes WHERE object_id = OBJECT_ID(N'dbo.spout_trace_trans') AND name = N'BRCODEASC_copy1')
    DROP INDEX BRCODEASC_copy1 ON dbo.spout_trace_trans;
IF EXISTS (SELECT 1 FROM sys.indexes WHERE object_id = OBJECT_ID(N'dbo.spout_trace_trans') AND name = N'CUSTUYPEASC_copy1')
    DROP INDEX CUSTUYPEASC_copy1 ON dbo.spout_trace_trans;
IF EXISTS (SELECT 1 FROM sys.indexes WHERE object_id = OBJECT_ID(N'dbo.spout_trace_trans') AND name = N'TRANSTYPEASC_copy1')
    DROP INDEX TRANSTYPEASC_copy1 ON dbo.spout_trace_trans;
GO

-- 3) trace_mdm_qr_code.SOURCEASC：单列 source，usage=0，代码几乎不单独按 source 过滤
IF EXISTS (SELECT 1 FROM sys.indexes WHERE object_id = OBJECT_ID(N'dbo.trace_mdm_qr_code') AND name = N'SOURCEASC')
    DROP INDEX SOURCEASC ON dbo.trace_mdm_qr_code;
GO

-- 4) trace_mdm_qr_code_hash.VERSIONASC：单列 VERSION 无意义；下面会建 (QR_CODE, VERSION)
IF EXISTS (SELECT 1 FROM sys.indexes WHERE object_id = OBJECT_ID(N'dbo.trace_mdm_qr_code_hash') AND name = N'VERSIONASC')
    DROP INDEX VERSIONASC ON dbo.trace_mdm_qr_code_hash;
GO

/* 注意：不要删下面这些（虽是单列，但 UAT 有 seeks / 或代码高频）
   - trace_trans.TRANSTYPEASC / CUSTUYPEASC / BRCODEASC
   - trace_mdm_qr_code.QRCODEASC / BEADBARCODEASC
   - trace_lable_qrcode.INTERCEPTQRCODE
   - trace_order_out_push_log.IDX_OUT_ORDER_NO / IDX_SUCCESS_FLAG
*/


/* --------------------------------------------------------------------------
   二、建议创建（代码高频 + missing index DMV；仓库 sql_update.sql 写过但 UAT 未落地）
   -------------------------------------------------------------------------- */

-- ========== trace_mdm_qr_code ==========
-- 入库/转库/DO 查询：gy_do_number、grouping_qr_code（WA 前缀）
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE object_id = OBJECT_ID(N'dbo.trace_mdm_qr_code') AND name = N'GYDONUMBERASC')
    CREATE NONCLUSTERED INDEX GYDONUMBERASC ON dbo.trace_mdm_qr_code (gy_do_number);

IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE object_id = OBJECT_ID(N'dbo.trace_mdm_qr_code') AND name = N'IX_qr_grouping_qr_code')
    CREATE NONCLUSTERED INDEX IX_qr_grouping_qr_code ON dbo.trace_mdm_qr_code (grouping_qr_code);

-- 同步判重 / 扫码：bead_barcode + qr_code + is_deleted
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE object_id = OBJECT_ID(N'dbo.trace_mdm_qr_code') AND name = N'IX_qr_bead_qrcode_del')
    CREATE NONCLUSTERED INDEX IX_qr_bead_qrcode_del ON dbo.trace_mdm_qr_code (bead_barcode, qr_code, is_deleted);
GO

-- ========== trace_trans ==========
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE object_id = OBJECT_ID(N'dbo.trace_trans') AND name = N'GYDONUMBERASC')
    CREATE NONCLUSTERED INDEX GYDONUMBERASC ON dbo.trace_trans (gy_do_number);

-- 订单出库/取消：order_no + trans_type + cust_type + is_deleted
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE object_id = OBJECT_ID(N'dbo.trace_trans') AND name = N'IX_trans_order_type_cust_del')
    CREATE NONCLUSTERED INDEX IX_trans_order_type_cust_del
        ON dbo.trace_trans (order_no, trans_type, cust_type, is_deleted);

-- 扫码链路：qr_code + cust_type + trans_type + is_deleted（missing index 首位）
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE object_id = OBJECT_ID(N'dbo.trace_trans') AND name = N'IX_trans_qr_cust_type_del')
    CREATE NONCLUSTERED INDEX IX_trans_qr_cust_type_del
        ON dbo.trace_trans (qr_code, cust_type, trans_type, is_deleted)
        INCLUDE (sap_custno, cust_name, time_stamp, order_no, bead_barcode);

-- 条码 + 类型组合（Service 里大量 eq bead_barcode/trans_type/cust_type）
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE object_id = OBJECT_ID(N'dbo.trace_trans') AND name = N'IX_trans_br_cust_type_del')
    CREATE NONCLUSTERED INDEX IX_trans_br_cust_type_del
        ON dbo.trace_trans (bead_barcode, cust_type, trans_type, is_deleted)
        INCLUDE (qr_code, order_no, gy_do_number, sku_code);
GO

-- ========== trace_mdm_qr_code_hash ==========
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE object_id = OBJECT_ID(N'dbo.trace_mdm_qr_code_hash') AND name = N'IX_hash_qrcode_version')
    CREATE NONCLUSTERED INDEX IX_hash_qrcode_version ON dbo.trace_mdm_qr_code_hash (QR_CODE, VERSION);
GO

-- ========== trace_prod_material（54 万行堆表，仅有单列 tire_serial_no）==========
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE object_id = OBJECT_ID(N'dbo.trace_prod_material') AND name = N'IX_tpm_tire_material')
    CREATE NONCLUSTERED INDEX IX_tpm_tire_material
        ON dbo.trace_prod_material (tire_serial_no, material_no)
        INCLUDE (is_deleted, production_week, source);
GO

-- ========== order_no_record ==========
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE object_id = OBJECT_ID(N'dbo.order_no_record') AND name = N'IX_order_no_record_no_status')
    CREATE NONCLUSTERED INDEX IX_order_no_record_no_status
        ON dbo.order_no_record (order_no, order_status);
GO

-- ========== base_call_record（SAP 调用记录）==========
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE object_id = OBJECT_ID(N'dbo.base_call_record') AND name = N'IX_call_gy_do_number')
    CREATE NONCLUSTERED INDEX IX_call_gy_do_number ON dbo.base_call_record (gy_do_number);
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE object_id = OBJECT_ID(N'dbo.base_call_record') AND name = N'IX_call_grouping_qr_code')
    CREATE NONCLUSTERED INDEX IX_call_grouping_qr_code ON dbo.base_call_record (grouping_qr_code);
GO

-- ========== base_customer_gps ==========
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE object_id = OBJECT_ID(N'dbo.base_customer_gps') AND name = N'IX_gps_cust_id_del')
    CREATE NONCLUSTERED INDEX IX_gps_cust_id_del
        ON dbo.base_customer_gps (cust_id, is_deleted)
        INCLUDE (gps_lon, gps_lat, factory_name, factory_address, factory_type);
GO

-- ========== trace_rtm_order_time_record（堆表）==========
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE object_id = OBJECT_ID(N'dbo.trace_rtm_order_time_record') AND name = N'IX_rtm_time_deliv_vbeln')
    CREATE NONCLUSTERED INDEX IX_rtm_time_deliv_vbeln ON dbo.trace_rtm_order_time_record (rtm_deliv_vbeln);
GO

-- ========== rtm_order_master_data（堆表，无任何索引）==========
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE object_id = OBJECT_ID(N'dbo.rtm_order_master_data') AND name = N'IX_rtm_master_order_no')
    CREATE NONCLUSTERED INDEX IX_rtm_master_order_no ON dbo.rtm_order_master_data (order_no);
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE object_id = OBJECT_ID(N'dbo.rtm_order_master_data') AND name = N'IX_rtm_master_sp_del')
    CREATE NONCLUSTERED INDEX IX_rtm_master_sp_del ON dbo.rtm_order_master_data (sp_code, is_deleted);
GO

-- ========== SPE_GY_TRACE_SYNC_TRACE_MASTER（堆表）==========
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE object_id = OBJECT_ID(N'dbo.SPE_GY_TRACE_SYNC_TRACE_MASTER') AND name = N'IX_sync_master_qrcode')
    CREATE NONCLUSTERED INDEX IX_sync_master_qrcode ON dbo.SPE_GY_TRACE_SYNC_TRACE_MASTER (QRCODE);
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE object_id = OBJECT_ID(N'dbo.SPE_GY_TRACE_SYNC_TRACE_MASTER') AND name = N'IX_sync_master_gydo')
    CREATE NONCLUSTERED INDEX IX_sync_master_gydo ON dbo.SPE_GY_TRACE_SYNC_TRACE_MASTER (GYDONUMBER);
GO

-- ========== SPE_GY_TRACE_SFTP_ANALYSIS_LOG_DETAIL ==========
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE object_id = OBJECT_ID(N'dbo.SPE_GY_TRACE_SFTP_ANALYSIS_LOG_DETAIL') AND name = N'IX_sftp_detail_analysis_id')
    CREATE NONCLUSTERED INDEX IX_sftp_detail_analysis_id ON dbo.SPE_GY_TRACE_SFTP_ANALYSIS_LOG_DETAIL (SFTP_ANALYSIS_ID);
GO


/* --------------------------------------------------------------------------
   三、可选（结构治理，改动更大，单独评估后再做）
   --------------------------------------------------------------------------
-- 54 万行堆表，建议补聚簇主键（确认 id 无业务重复后执行）:
-- ALTER TABLE dbo.trace_prod_material ADD CONSTRAINT PK_trace_prod_material PRIMARY KEY CLUSTERED (id);

-- 其他堆表也可逐步补 PK：trace_rtm_order_time_record / rtm_order_master_data /
-- SPE_GY_TRACE_SYNC_TRACE_MASTER / order_no_sign 等
*/


-- 验证
SELECT OBJECT_NAME(i.object_id) AS table_name, i.name, i.type_desc
FROM sys.indexes i
WHERE OBJECT_SCHEMA_NAME(i.object_id) = 'dbo'
  AND i.name IN (
    'GYDONUMBERASC','IX_qr_grouping_qr_code','IX_qr_bead_qrcode_del',
    'IX_trans_order_type_cust_del','IX_trans_qr_cust_type_del','IX_trans_br_cust_type_del',
    'IX_hash_qrcode_version','IX_tpm_tire_material','IX_order_no_record_no_status',
    'IX_call_gy_do_number','IX_call_grouping_qr_code','IX_gps_cust_id_del',
    'IX_rtm_time_deliv_vbeln','IX_rtm_master_order_no','IX_rtm_master_sp_del',
    'IX_sync_master_qrcode','IX_sync_master_gydo','IX_sftp_detail_analysis_id'
  )
ORDER BY table_name, i.name;
GO
