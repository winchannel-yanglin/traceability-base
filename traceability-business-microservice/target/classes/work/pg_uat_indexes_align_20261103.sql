-- ============================================================
-- PG UAT indexes aligned to SQL Server Traceability
-- Generated: 2026-11-03T07:03:53.860Z
-- Run AFTER structure fix (is_deleted as smallint for filtered indexes)
-- ============================================================

-- MSSQL: base_call_record.IX_call_grouping_qr_code unique=0 filter=0
CREATE INDEX IF NOT EXISTS "IX_call_grouping_qr_code" ON public.base_call_record USING btree (grouping_qr_code);

-- MSSQL: base_call_record.IX_call_gy_do_number unique=0 filter=0
CREATE INDEX IF NOT EXISTS "IX_call_gy_do_number" ON public.base_call_record USING btree (gy_do_number);

-- MSSQL: base_customer_gps.IX_gps_cust_id_del unique=0 filter=0
CREATE INDEX IF NOT EXISTS "IX_gps_cust_id_del" ON public.base_customer_gps USING btree (cust_id, is_deleted) INCLUDE (gps_lon, gps_lat, factory_name, factory_address, factory_type);

-- MSSQL: base_customer_info.CUSTCODEASC unique=0 filter=0
CREATE INDEX IF NOT EXISTS "CUSTCODEASC" ON public.base_customer_info USING btree (cust_code);

-- MSSQL: base_customer_info.CUSTTYPEASC unique=0 filter=0
CREATE INDEX IF NOT EXISTS "CUSTTYPEASC" ON public.base_customer_info USING btree (cust_type);

-- MSSQL: base_customer_info.UQ_base_customer_info_cust_alive unique=1 filter=1
CREATE UNIQUE INDEX IF NOT EXISTS "UQ_base_customer_info_cust_alive" ON public.base_customer_info USING btree (cust_code) WHERE (is_deleted= 0 AND cust_code IS NOT NULL);

-- MSSQL: base_role_menu.UQ_base_role_menu_alive unique=1 filter=1
CREATE UNIQUE INDEX IF NOT EXISTS "UQ_base_role_menu_alive" ON public.base_role_menu USING btree (role_code, menu_code) WHERE (is_deleted= 0);

-- MSSQL: base_user_role.UQ_base_user_role_alive unique=1 filter=1
CREATE UNIQUE INDEX IF NOT EXISTS "UQ_base_user_role_alive" ON public.base_user_role USING btree (user_code, role_code) WHERE (is_deleted= 0);

-- MSSQL: order_no_record.IX_order_no_record_no_status unique=0 filter=0
CREATE INDEX IF NOT EXISTS "IX_order_no_record_no_status" ON public.order_no_record USING btree (order_no, order_status) INCLUDE (is_deleted);

-- MSSQL: order_no_sign.UQ_order_no_sign_order_alive unique=1 filter=1
CREATE UNIQUE INDEX IF NOT EXISTS "UQ_order_no_sign_order_alive" ON public.order_no_sign USING btree (order_no) WHERE (is_deleted= 0 AND order_no IS NOT NULL);

-- MSSQL: rtm_order_master_data.IX_rtm_master_gy_do unique=0 filter=1
CREATE INDEX IF NOT EXISTS "IX_rtm_master_gy_do" ON public.rtm_order_master_data USING btree (gy_do_number) WHERE (is_deleted= 0);

-- MSSQL: rtm_order_master_data.IX_rtm_master_sp_del unique=0 filter=0
CREATE INDEX IF NOT EXISTS "IX_rtm_master_sp_del" ON public.rtm_order_master_data USING btree (sp_code, is_deleted);

-- MSSQL: rtm_order_master_data.UQ_rtm_order_master_order_alive unique=1 filter=1
CREATE UNIQUE INDEX IF NOT EXISTS "UQ_rtm_order_master_order_alive" ON public.rtm_order_master_data USING btree (order_no) WHERE (is_deleted= 0);

-- MSSQL: SPE_GY_TRACE_SFTP_ANALYSIS_LOG_DETAIL.IX_sftp_detail_analysis_id unique=0 filter=0
CREATE INDEX IF NOT EXISTS "IX_sftp_detail_analysis_id" ON public."SPE_GY_TRACE_SFTP_ANALYSIS_LOG_DETAIL" USING btree ("SFTP_ANALYSIS_ID");

-- MSSQL: SPE_GY_TRACE_SYNC_TRACE_MASTER.IX_sync_master_gydo unique=0 filter=0
CREATE INDEX IF NOT EXISTS "IX_sync_master_gydo" ON public."SPE_GY_TRACE_SYNC_TRACE_MASTER" USING btree ("GYDONUMBER");

-- MSSQL: SPE_GY_TRACE_SYNC_TRACE_MASTER.IX_sync_master_qr_status unique=0 filter=0
CREATE INDEX IF NOT EXISTS "IX_sync_master_qr_status" ON public."SPE_GY_TRACE_SYNC_TRACE_MASTER" USING btree ("QRCODE", "STATUS");

-- MSSQL: SPE_GY_TRACE_SYNC_TRACE_MASTER.IX_sync_master_qrcode unique=0 filter=0
CREATE INDEX IF NOT EXISTS "IX_sync_master_qrcode" ON public."SPE_GY_TRACE_SYNC_TRACE_MASTER" USING btree ("QRCODE");

-- MSSQL: spout_trace_trans.IX_spout_br_cust_type_del unique=0 filter=0
CREATE INDEX IF NOT EXISTS "IX_spout_br_cust_type_del" ON public.spout_trace_trans USING btree (bead_barcode, sap_custno, trans_type, is_deleted);

-- MSSQL: trace_lable_pattern.UQ_trace_lable_pattern_lable_sap_alive unique=1 filter=1
CREATE UNIQUE INDEX IF NOT EXISTS "UQ_trace_lable_pattern_lable_sap_alive" ON public.trace_lable_pattern USING btree (lable_code, tire_sap_code) WHERE (is_deleted= 0);

-- MSSQL: trace_lable_qrcode.INTERCEPTQRCODE unique=0 filter=0
CREATE INDEX IF NOT EXISTS "INTERCEPTQRCODE" ON public.trace_lable_qrcode USING btree (intercept_qr_code);

-- MSSQL: trace_lable_qrcode.LABLECODE unique=0 filter=0
CREATE INDEX IF NOT EXISTS "LABLECODE" ON public.trace_lable_qrcode USING btree (lable_code);

-- MSSQL: trace_lable_qrcode.QRCODE unique=0 filter=0
CREATE INDEX IF NOT EXISTS "QRCODE" ON public.trace_lable_qrcode USING btree (qr_code);

-- MSSQL: trace_lable_qrcode.UQ_trace_lable_qrcode_lable_intercept_alive unique=1 filter=1
CREATE UNIQUE INDEX IF NOT EXISTS "UQ_trace_lable_qrcode_lable_intercept_alive" ON public.trace_lable_qrcode USING btree (lable_code, intercept_qr_code) WHERE (is_deleted= 0);

-- MSSQL: trace_mdm_manifest.UQ_trace_mdm_manifest_alive unique=1 filter=1
CREATE UNIQUE INDEX IF NOT EXISTS "UQ_trace_mdm_manifest_alive" ON public.trace_mdm_manifest USING btree (grouping_qr_code, gy_do_number, item_no) WHERE (is_deleted= 0);

-- MSSQL: trace_mdm_operation_record.ORDERNOASC unique=0 filter=0
CREATE INDEX IF NOT EXISTS "ORDERNOASC" ON public.trace_mdm_operation_record USING btree (order_no);

-- MSSQL: trace_mdm_operation_record.SPCODEASC unique=0 filter=0
CREATE INDEX IF NOT EXISTS "SPCODEASC" ON public.trace_mdm_operation_record USING btree (sp_code);

-- MSSQL: trace_mdm_operation_record.SUCCESSFLAGASC unique=0 filter=0
CREATE INDEX IF NOT EXISTS "SUCCESSFLAGASC" ON public.trace_mdm_operation_record USING btree (success_flag);

-- MSSQL: trace_mdm_qr_code.BEADBARCODEASC unique=0 filter=0
CREATE INDEX IF NOT EXISTS "BEADBARCODEASC" ON public.trace_mdm_qr_code USING btree (bead_barcode);

-- MSSQL: trace_mdm_qr_code.GYDONUMBERASC unique=0 filter=0
CREATE INDEX IF NOT EXISTS "GYDONUMBERASC" ON public.trace_mdm_qr_code USING btree (gy_do_number);

-- MSSQL: trace_mdm_qr_code.IX_qr_bead_qrcode_del unique=0 filter=0
CREATE INDEX IF NOT EXISTS "IX_qr_bead_qrcode_del" ON public.trace_mdm_qr_code USING btree (bead_barcode, qr_code, is_deleted);

-- MSSQL: trace_mdm_qr_code.IX_qr_grouping_qr_code unique=0 filter=0
CREATE INDEX IF NOT EXISTS "IX_qr_grouping_qr_code" ON public.trace_mdm_qr_code USING btree (grouping_qr_code);

-- MSSQL: trace_mdm_qr_code.QRCODEASC unique=0 filter=0
CREATE INDEX IF NOT EXISTS "QRCODEASC" ON public.trace_mdm_qr_code USING btree (qr_code);

-- MSSQL: trace_mdm_qr_code_hash.IX_hash_qrcode_version unique=0 filter=0
CREATE INDEX IF NOT EXISTS "IX_hash_qrcode_version" ON public.trace_mdm_qr_code_hash USING btree ("QR_CODE", "VERSION");

-- MSSQL: trace_mdm_qr_code_hash.UQ_trace_mdm_qr_code_hash_QR_CODE unique=1 filter=0
CREATE UNIQUE INDEX IF NOT EXISTS "UQ_trace_mdm_qr_code_hash_QR_CODE" ON public.trace_mdm_qr_code_hash USING btree ("QR_CODE");

-- MSSQL: trace_mdm_qr_code_ver.verAndCountry unique=1 filter=0
CREATE UNIQUE INDEX IF NOT EXISTS "verAndCountry" ON public.trace_mdm_qr_code_ver USING btree ("VERSION", "SALE_COUNTRY");

-- MSSQL: trace_order_out_push_log.IDX_OUT_ORDER_NO unique=0 filter=0
CREATE INDEX IF NOT EXISTS "IDX_OUT_ORDER_NO" ON public.trace_order_out_push_log USING btree (order_no);

-- MSSQL: trace_order_out_push_log.IDX_SUCCESS_FLAG unique=0 filter=0
CREATE INDEX IF NOT EXISTS "IDX_SUCCESS_FLAG" ON public.trace_order_out_push_log USING btree (success_flag);

-- MSSQL: trace_prod_material.TIRESERIALNO unique=0 filter=0
CREATE INDEX IF NOT EXISTS "TIRESERIALNO" ON public.trace_prod_material USING btree (tire_serial_no);

-- MSSQL: trace_prod_material.UQ_trace_prod_material_serial_mat_alive unique=1 filter=1
CREATE UNIQUE INDEX IF NOT EXISTS "UQ_trace_prod_material_serial_mat_alive" ON public.trace_prod_material USING btree (tire_serial_no, material_no) WHERE (is_deleted= 0);

-- MSSQL: trace_prod_material_oevsrp.UQ_oevsrp_oe_alive unique=1 filter=1
CREATE UNIQUE INDEX IF NOT EXISTS "UQ_oevsrp_oe_alive" ON public.trace_prod_material_oevsrp USING btree (sap_oe_code) WHERE (is_deleted= 0 AND sap_oe_code IS NOT NULL);

-- MSSQL: trace_rtm_order_time_record.IX_rtm_time_deliv_vbeln unique=0 filter=0
CREATE INDEX IF NOT EXISTS "IX_rtm_time_deliv_vbeln" ON public.trace_rtm_order_time_record USING btree (rtm_deliv_vbeln);

-- MSSQL: trace_rtm_order_time_record.UQ_trace_rtm_order_time_order_alive unique=1 filter=1
CREATE UNIQUE INDEX IF NOT EXISTS "UQ_trace_rtm_order_time_order_alive" ON public.trace_rtm_order_time_record USING btree (order_code) WHERE (is_deleted= 0);

-- MSSQL: TRACE_STOCK_IN_SYNC_INFO.IDX_GROUPING_QR_CODE unique=0 filter=0
CREATE INDEX IF NOT EXISTS "IDX_GROUPING_QR_CODE" ON public."TRACE_STOCK_IN_SYNC_INFO" USING btree ("GROUPING_QR_CODE");

-- MSSQL: TRACE_STOCK_IN_SYNC_INFO.IDX_GY_DO_NUMBER unique=0 filter=0
CREATE INDEX IF NOT EXISTS "IDX_GY_DO_NUMBER" ON public."TRACE_STOCK_IN_SYNC_INFO" USING btree ("GY_DO_NUMBER");

-- MSSQL: TRACE_STOCK_IN_SYNC_INFO.IDX_PLANT_CODE unique=0 filter=0
CREATE INDEX IF NOT EXISTS "IDX_PLANT_CODE" ON public."TRACE_STOCK_IN_SYNC_INFO" USING btree ("PLANT_CODE");

-- MSSQL: TRACE_STOCK_IN_SYNC_INFO_DETAIL.IDX_GY_DO_NUMBER unique=0 filter=0
CREATE INDEX IF NOT EXISTS "IDX_GY_DO_NUMBER" ON public."TRACE_STOCK_IN_SYNC_INFO_DETAIL" USING btree ("GY_DO_NUMBER");

-- MSSQL: TRACE_STOCK_IN_SYNC_INFO_DETAIL.IDX_PARENT_ID unique=0 filter=0
CREATE INDEX IF NOT EXISTS "IDX_PARENT_ID" ON public."TRACE_STOCK_IN_SYNC_INFO_DETAIL" USING btree ("BATCH_ID");

-- MSSQL: TRACE_STOCK_IN_SYNC_INFO_DETAIL.IDX_SKU_CODE unique=0 filter=0
CREATE INDEX IF NOT EXISTS "IDX_SKU_CODE" ON public."TRACE_STOCK_IN_SYNC_INFO_DETAIL" USING btree ("SKU_CODE");

-- MSSQL: trace_trans.BRCODEASC unique=0 filter=0
CREATE INDEX IF NOT EXISTS "BRCODEASC" ON public.trace_trans USING btree (bead_barcode);

-- MSSQL: trace_trans.CUSTUYPEASC unique=0 filter=0
CREATE INDEX IF NOT EXISTS "CUSTUYPEASC" ON public.trace_trans USING btree (cust_type);

-- MSSQL: trace_trans.GYDONUMBERASC unique=0 filter=0
CREATE INDEX IF NOT EXISTS "GYDONUMBERASC" ON public.trace_trans USING btree (gy_do_number);

-- MSSQL: trace_trans.IX_trans_br_cust_type_del unique=0 filter=0
CREATE INDEX IF NOT EXISTS "IX_trans_br_cust_type_del" ON public.trace_trans USING btree (bead_barcode, cust_type, trans_type, is_deleted) INCLUDE (qr_code, order_no, gy_do_number, sku_code);

-- MSSQL: trace_trans.IX_trans_order_type_cust_del unique=0 filter=0
CREATE INDEX IF NOT EXISTS "IX_trans_order_type_cust_del" ON public.trace_trans USING btree (order_no, trans_type, cust_type, is_deleted);

-- MSSQL: trace_trans.IX_trans_qr_cust_type_del unique=0 filter=0
CREATE INDEX IF NOT EXISTS "IX_trans_qr_cust_type_del" ON public.trace_trans USING btree (qr_code, cust_type, trans_type, is_deleted) INCLUDE (sap_custno, cust_name, time_stamp, order_no, bead_barcode);

-- MSSQL: trace_trans.TRANSTYPEASC unique=0 filter=0
CREATE INDEX IF NOT EXISTS "TRANSTYPEASC" ON public.trace_trans USING btree (trans_type);

-- MSSQL: trans_data_statistics.SPCODEASC unique=0 filter=0
CREATE INDEX IF NOT EXISTS "SPCODEASC" ON public.trans_data_statistics USING btree (sp_code);

-- create statements: 56, skipped: 38
-- skip detail: same keys exists ORDERNOASC | same keys exists IX_tpm_tire_material | same keys exists ORDERCODEASC
-- residual indexes (base_dict / product / warehouse) applied 2026-11-03
CREATE UNIQUE INDEX IF NOT EXISTS "UQ_base_dict_parent_code_alive" ON public.base_dict USING btree (parent_code, dict_code) WHERE (is_deleted = 0);
CREATE INDEX IF NOT EXISTS "PRODCODEASC" ON public.trace_mdm_product USING btree ("PROD_CODE");
CREATE INDEX IF NOT EXISTS "EXTCODEASC" ON public.trace_mdm_product USING btree ("EXT_CODE");
CREATE UNIQUE INDEX IF NOT EXISTS "UQ_warehouse_dict_code" ON public.warehouse_dict USING btree (warehouse_code) WHERE (is_delete = '0');
