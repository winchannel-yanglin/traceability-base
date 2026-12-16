-- ============================================================
-- PG UAT structure fix: boolean(bit) -> smallint, IDENTITY
-- Generated: 2026-11-03T07:03:53.861Z
-- ============================================================
BEGIN;

ALTER TABLE public.base_app ALTER COLUMN is_deleted DROP DEFAULT;
ALTER TABLE public.base_app ALTER COLUMN is_deleted TYPE smallint USING (CASE WHEN is_deleted THEN 1 ELSE 0 END);
ALTER TABLE public.base_app ALTER COLUMN is_deleted SET DEFAULT 0;

ALTER TABLE public.base_call_record ALTER COLUMN is_deleted DROP DEFAULT;
ALTER TABLE public.base_call_record ALTER COLUMN is_deleted TYPE smallint USING (CASE WHEN is_deleted THEN 1 ELSE 0 END);
ALTER TABLE public.base_call_record ALTER COLUMN is_deleted SET DEFAULT 0;

ALTER TABLE public.base_customer_gps ALTER COLUMN is_deleted DROP DEFAULT;
ALTER TABLE public.base_customer_gps ALTER COLUMN is_deleted TYPE smallint USING (CASE WHEN is_deleted THEN 1 ELSE 0 END);
ALTER TABLE public.base_customer_gps ALTER COLUMN is_deleted SET DEFAULT 0;

ALTER TABLE public.base_customer_info ALTER COLUMN is_deleted DROP DEFAULT;
ALTER TABLE public.base_customer_info ALTER COLUMN is_deleted TYPE smallint USING (CASE WHEN is_deleted THEN 1 ELSE 0 END);
ALTER TABLE public.base_customer_info ALTER COLUMN is_deleted SET DEFAULT 0;

ALTER TABLE public.base_file ALTER COLUMN is_deleted DROP DEFAULT;
ALTER TABLE public.base_file ALTER COLUMN is_deleted TYPE smallint USING (CASE WHEN is_deleted THEN 1 ELSE 0 END);
ALTER TABLE public.base_file ALTER COLUMN is_deleted SET DEFAULT 0;

ALTER TABLE public.base_menu ALTER COLUMN is_deleted DROP DEFAULT;
ALTER TABLE public.base_menu ALTER COLUMN is_deleted TYPE smallint USING (CASE WHEN is_deleted THEN 1 ELSE 0 END);
ALTER TABLE public.base_menu ALTER COLUMN is_deleted SET DEFAULT 0;

ALTER TABLE public.base_messages ALTER COLUMN is_deleted DROP DEFAULT;
ALTER TABLE public.base_messages ALTER COLUMN is_deleted TYPE smallint USING (CASE WHEN is_deleted THEN 1 ELSE 0 END);
ALTER TABLE public.base_messages ALTER COLUMN is_deleted SET DEFAULT 0;

ALTER TABLE public.base_role ALTER COLUMN is_deleted DROP DEFAULT;
ALTER TABLE public.base_role ALTER COLUMN is_deleted TYPE smallint USING (CASE WHEN is_deleted THEN 1 ELSE 0 END);
ALTER TABLE public.base_role ALTER COLUMN is_deleted SET DEFAULT 0;

ALTER TABLE public.base_role_menu ALTER COLUMN is_deleted DROP DEFAULT;
ALTER TABLE public.base_role_menu ALTER COLUMN is_deleted TYPE smallint USING (CASE WHEN is_deleted THEN 1 ELSE 0 END);
ALTER TABLE public.base_role_menu ALTER COLUMN is_deleted SET DEFAULT 0;

ALTER TABLE public.base_user ALTER COLUMN is_deleted DROP DEFAULT;
ALTER TABLE public.base_user ALTER COLUMN is_deleted TYPE smallint USING (CASE WHEN is_deleted THEN 1 ELSE 0 END);
ALTER TABLE public.base_user ALTER COLUMN is_deleted SET DEFAULT 0;

ALTER TABLE public.base_user_role ALTER COLUMN is_deleted DROP DEFAULT;
ALTER TABLE public.base_user_role ALTER COLUMN is_deleted TYPE smallint USING (CASE WHEN is_deleted THEN 1 ELSE 0 END);
ALTER TABLE public.base_user_role ALTER COLUMN is_deleted SET DEFAULT 0;

ALTER TABLE public.dn_scan_data ALTER COLUMN is_deleted DROP DEFAULT;
ALTER TABLE public.dn_scan_data ALTER COLUMN is_deleted TYPE smallint USING (CASE WHEN is_deleted THEN 1 ELSE 0 END);
ALTER TABLE public.dn_scan_data ALTER COLUMN is_deleted SET DEFAULT 0;

ALTER TABLE public.interface_invok_log ALTER COLUMN is_deleted DROP DEFAULT;
ALTER TABLE public.interface_invok_log ALTER COLUMN is_deleted TYPE smallint USING (CASE WHEN is_deleted THEN 1 ELSE 0 END);
ALTER TABLE public.interface_invok_log ALTER COLUMN is_deleted SET DEFAULT 0;

ALTER TABLE public.order_no_record ALTER COLUMN is_deleted DROP DEFAULT;
ALTER TABLE public.order_no_record ALTER COLUMN is_deleted TYPE smallint USING (CASE WHEN is_deleted THEN 1 ELSE 0 END);
ALTER TABLE public.order_no_record ALTER COLUMN is_deleted SET DEFAULT 0;

ALTER TABLE public.order_no_sign ALTER COLUMN is_deleted DROP DEFAULT;
ALTER TABLE public.order_no_sign ALTER COLUMN is_deleted TYPE smallint USING (CASE WHEN is_deleted THEN 1 ELSE 0 END);
ALTER TABLE public.order_no_sign ALTER COLUMN is_deleted SET DEFAULT 0;

ALTER TABLE public.rtm_order_master_data ALTER COLUMN is_deleted DROP DEFAULT;
ALTER TABLE public.rtm_order_master_data ALTER COLUMN is_deleted TYPE smallint USING (CASE WHEN is_deleted THEN 1 ELSE 0 END);
ALTER TABLE public.rtm_order_master_data ALTER COLUMN is_deleted SET DEFAULT 0;

ALTER TABLE public.rtm_order_master_data_details ALTER COLUMN is_deleted DROP DEFAULT;
ALTER TABLE public.rtm_order_master_data_details ALTER COLUMN is_deleted TYPE smallint USING (CASE WHEN is_deleted THEN 1 ELSE 0 END);
ALTER TABLE public.rtm_order_master_data_details ALTER COLUMN is_deleted SET DEFAULT 0;

ALTER TABLE public.rtm_order_tm_master_data ALTER COLUMN is_deleted DROP DEFAULT;
ALTER TABLE public.rtm_order_tm_master_data ALTER COLUMN is_deleted TYPE smallint USING (CASE WHEN is_deleted THEN 1 ELSE 0 END);
ALTER TABLE public.rtm_order_tm_master_data ALTER COLUMN is_deleted SET DEFAULT 0;

ALTER TABLE public.spout_trace_trans ALTER COLUMN is_deleted DROP DEFAULT;
ALTER TABLE public.spout_trace_trans ALTER COLUMN is_deleted TYPE smallint USING (CASE WHEN is_deleted THEN 1 ELSE 0 END);
ALTER TABLE public.spout_trace_trans ALTER COLUMN is_deleted SET DEFAULT 0;

ALTER TABLE public.trace_cdc_outbound ALTER COLUMN is_deleted DROP DEFAULT;
ALTER TABLE public.trace_cdc_outbound ALTER COLUMN is_deleted TYPE smallint USING (CASE WHEN is_deleted THEN 1 ELSE 0 END);
ALTER TABLE public.trace_cdc_outbound ALTER COLUMN is_deleted SET DEFAULT 0;

ALTER TABLE public.trace_lable_pattern ALTER COLUMN is_deleted DROP DEFAULT;
ALTER TABLE public.trace_lable_pattern ALTER COLUMN is_deleted TYPE smallint USING (CASE WHEN is_deleted THEN 1 ELSE 0 END);
ALTER TABLE public.trace_lable_pattern ALTER COLUMN is_deleted SET DEFAULT 0;

ALTER TABLE public.trace_lable_qrcode ALTER COLUMN is_deleted DROP DEFAULT;
ALTER TABLE public.trace_lable_qrcode ALTER COLUMN is_deleted TYPE smallint USING (CASE WHEN is_deleted THEN 1 ELSE 0 END);
ALTER TABLE public.trace_lable_qrcode ALTER COLUMN is_deleted SET DEFAULT 0;

ALTER TABLE public.trace_mdm_operation_record ALTER COLUMN is_deleted DROP DEFAULT;
ALTER TABLE public.trace_mdm_operation_record ALTER COLUMN is_deleted TYPE smallint USING (CASE WHEN is_deleted THEN 1 ELSE 0 END);
ALTER TABLE public.trace_mdm_operation_record ALTER COLUMN is_deleted SET DEFAULT 0;

ALTER TABLE public.trace_mdm_qr_code ALTER COLUMN is_deleted DROP DEFAULT;
ALTER TABLE public.trace_mdm_qr_code ALTER COLUMN is_deleted TYPE smallint USING (CASE WHEN is_deleted THEN 1 ELSE 0 END);
ALTER TABLE public.trace_mdm_qr_code ALTER COLUMN is_deleted SET DEFAULT 0;

ALTER TABLE public.trace_mdm_qr_code_record ALTER COLUMN is_deleted DROP DEFAULT;
ALTER TABLE public.trace_mdm_qr_code_record ALTER COLUMN is_deleted TYPE smallint USING (CASE WHEN is_deleted THEN 1 ELSE 0 END);
ALTER TABLE public.trace_mdm_qr_code_record ALTER COLUMN is_deleted SET DEFAULT 0;

ALTER TABLE public.trace_mdm_series ALTER COLUMN is_deleted DROP DEFAULT;
ALTER TABLE public.trace_mdm_series ALTER COLUMN is_deleted TYPE smallint USING (CASE WHEN is_deleted THEN 1 ELSE 0 END);
ALTER TABLE public.trace_mdm_series ALTER COLUMN is_deleted SET DEFAULT 0;

ALTER TABLE public.trace_prod_material ALTER COLUMN is_deleted DROP DEFAULT;
ALTER TABLE public.trace_prod_material ALTER COLUMN is_deleted TYPE smallint USING (CASE WHEN is_deleted THEN 1 ELSE 0 END);
ALTER TABLE public.trace_prod_material ALTER COLUMN is_deleted SET DEFAULT 0;

ALTER TABLE public.trace_prod_material_oevsrp ALTER COLUMN is_deleted DROP DEFAULT;
ALTER TABLE public.trace_prod_material_oevsrp ALTER COLUMN is_deleted TYPE smallint USING (CASE WHEN is_deleted THEN 1 ELSE 0 END);
ALTER TABLE public.trace_prod_material_oevsrp ALTER COLUMN is_deleted SET DEFAULT 0;

ALTER TABLE public.trace_rtm_order_time_record ALTER COLUMN is_deleted DROP DEFAULT;
ALTER TABLE public.trace_rtm_order_time_record ALTER COLUMN is_deleted TYPE smallint USING (CASE WHEN is_deleted THEN 1 ELSE 0 END);
ALTER TABLE public.trace_rtm_order_time_record ALTER COLUMN is_deleted SET DEFAULT 0;

ALTER TABLE public.trace_scanin ALTER COLUMN is_deleted DROP DEFAULT;
ALTER TABLE public.trace_scanin ALTER COLUMN is_deleted TYPE smallint USING (CASE WHEN is_deleted THEN 1 ELSE 0 END);
ALTER TABLE public.trace_scanin ALTER COLUMN is_deleted SET DEFAULT 0;

ALTER TABLE public.trace_trans ALTER COLUMN is_deleted DROP DEFAULT;
ALTER TABLE public.trace_trans ALTER COLUMN is_deleted TYPE smallint USING (CASE WHEN is_deleted THEN 1 ELSE 0 END);
ALTER TABLE public.trace_trans ALTER COLUMN is_deleted SET DEFAULT 0;

-- boolean->smallint columns: 31

-- base_app.id
ALTER TABLE public.base_app ALTER COLUMN id DROP DEFAULT;
ALTER TABLE public.base_app ALTER COLUMN id TYPE bigint USING (id)::bigint;
ALTER TABLE public.base_app ALTER COLUMN id ADD GENERATED BY DEFAULT AS IDENTITY;
DO $$
DECLARE s regclass;
BEGIN
  s := pg_get_serial_sequence(format('%I.%I','public','base_app'), 'id');
  IF s IS NOT NULL THEN
    EXECUTE format('SELECT setval(%L, COALESCE((SELECT MAX(%I) FROM %I.%I),1), true)', s, 'id', 'public', 'base_app');
  END IF;
END $$;

-- base_call_record.id
ALTER TABLE public.base_call_record ALTER COLUMN id DROP DEFAULT;
ALTER TABLE public.base_call_record ALTER COLUMN id TYPE bigint USING (id)::bigint;
ALTER TABLE public.base_call_record ALTER COLUMN id ADD GENERATED BY DEFAULT AS IDENTITY;
DO $$
DECLARE s regclass;
BEGIN
  s := pg_get_serial_sequence(format('%I.%I','public','base_call_record'), 'id');
  IF s IS NOT NULL THEN
    EXECUTE format('SELECT setval(%L, COALESCE((SELECT MAX(%I) FROM %I.%I),1), true)', s, 'id', 'public', 'base_call_record');
  END IF;
END $$;

-- base_customer_gps.id
ALTER TABLE public.base_customer_gps ALTER COLUMN id DROP DEFAULT;
ALTER TABLE public.base_customer_gps ALTER COLUMN id TYPE bigint USING (id)::bigint;
ALTER TABLE public.base_customer_gps ALTER COLUMN id ADD GENERATED BY DEFAULT AS IDENTITY;
DO $$
DECLARE s regclass;
BEGIN
  s := pg_get_serial_sequence(format('%I.%I','public','base_customer_gps'), 'id');
  IF s IS NOT NULL THEN
    EXECUTE format('SELECT setval(%L, COALESCE((SELECT MAX(%I) FROM %I.%I),1), true)', s, 'id', 'public', 'base_customer_gps');
  END IF;
END $$;

-- base_customer_info.id
ALTER TABLE public.base_customer_info ALTER COLUMN id DROP DEFAULT;
ALTER TABLE public.base_customer_info ALTER COLUMN id TYPE bigint USING (id)::bigint;
ALTER TABLE public.base_customer_info ALTER COLUMN id ADD GENERATED BY DEFAULT AS IDENTITY;
DO $$
DECLARE s regclass;
BEGIN
  s := pg_get_serial_sequence(format('%I.%I','public','base_customer_info'), 'id');
  IF s IS NOT NULL THEN
    EXECUTE format('SELECT setval(%L, COALESCE((SELECT MAX(%I) FROM %I.%I),1), true)', s, 'id', 'public', 'base_customer_info');
  END IF;
END $$;

-- base_file.id
ALTER TABLE public.base_file ALTER COLUMN id DROP DEFAULT;
ALTER TABLE public.base_file ALTER COLUMN id TYPE bigint USING (id)::bigint;
ALTER TABLE public.base_file ALTER COLUMN id ADD GENERATED BY DEFAULT AS IDENTITY;
DO $$
DECLARE s regclass;
BEGIN
  s := pg_get_serial_sequence(format('%I.%I','public','base_file'), 'id');
  IF s IS NOT NULL THEN
    EXECUTE format('SELECT setval(%L, COALESCE((SELECT MAX(%I) FROM %I.%I),1), true)', s, 'id', 'public', 'base_file');
  END IF;
END $$;

-- base_menu.id
ALTER TABLE public.base_menu ALTER COLUMN id DROP DEFAULT;
ALTER TABLE public.base_menu ALTER COLUMN id TYPE bigint USING (id)::bigint;
ALTER TABLE public.base_menu ALTER COLUMN id ADD GENERATED BY DEFAULT AS IDENTITY;
DO $$
DECLARE s regclass;
BEGIN
  s := pg_get_serial_sequence(format('%I.%I','public','base_menu'), 'id');
  IF s IS NOT NULL THEN
    EXECUTE format('SELECT setval(%L, COALESCE((SELECT MAX(%I) FROM %I.%I),1), true)', s, 'id', 'public', 'base_menu');
  END IF;
END $$;

-- base_messages.id
ALTER TABLE public.base_messages ALTER COLUMN id ADD GENERATED BY DEFAULT AS IDENTITY;
DO $$
DECLARE s regclass;
BEGIN
  s := pg_get_serial_sequence(format('%I.%I','public','base_messages'), 'id');
  IF s IS NOT NULL THEN
    EXECUTE format('SELECT setval(%L, COALESCE((SELECT MAX(%I) FROM %I.%I),1), true)', s, 'id', 'public', 'base_messages');
  END IF;
END $$;

-- base_role.id
ALTER TABLE public.base_role ALTER COLUMN id DROP DEFAULT;
ALTER TABLE public.base_role ALTER COLUMN id TYPE bigint USING (id)::bigint;
ALTER TABLE public.base_role ALTER COLUMN id ADD GENERATED BY DEFAULT AS IDENTITY;
DO $$
DECLARE s regclass;
BEGIN
  s := pg_get_serial_sequence(format('%I.%I','public','base_role'), 'id');
  IF s IS NOT NULL THEN
    EXECUTE format('SELECT setval(%L, COALESCE((SELECT MAX(%I) FROM %I.%I),1), true)', s, 'id', 'public', 'base_role');
  END IF;
END $$;

-- base_role_menu.id
ALTER TABLE public.base_role_menu ALTER COLUMN id DROP DEFAULT;
ALTER TABLE public.base_role_menu ALTER COLUMN id TYPE bigint USING (id)::bigint;
ALTER TABLE public.base_role_menu ALTER COLUMN id ADD GENERATED BY DEFAULT AS IDENTITY;
DO $$
DECLARE s regclass;
BEGIN
  s := pg_get_serial_sequence(format('%I.%I','public','base_role_menu'), 'id');
  IF s IS NOT NULL THEN
    EXECUTE format('SELECT setval(%L, COALESCE((SELECT MAX(%I) FROM %I.%I),1), true)', s, 'id', 'public', 'base_role_menu');
  END IF;
END $$;

-- base_user.id
ALTER TABLE public.base_user ALTER COLUMN id DROP DEFAULT;
ALTER TABLE public.base_user ALTER COLUMN id TYPE bigint USING (id)::bigint;
ALTER TABLE public.base_user ALTER COLUMN id ADD GENERATED BY DEFAULT AS IDENTITY;
DO $$
DECLARE s regclass;
BEGIN
  s := pg_get_serial_sequence(format('%I.%I','public','base_user'), 'id');
  IF s IS NOT NULL THEN
    EXECUTE format('SELECT setval(%L, COALESCE((SELECT MAX(%I) FROM %I.%I),1), true)', s, 'id', 'public', 'base_user');
  END IF;
END $$;

-- base_user_role.id
ALTER TABLE public.base_user_role ALTER COLUMN id DROP DEFAULT;
ALTER TABLE public.base_user_role ALTER COLUMN id TYPE bigint USING (id)::bigint;
ALTER TABLE public.base_user_role ALTER COLUMN id ADD GENERATED BY DEFAULT AS IDENTITY;
DO $$
DECLARE s regclass;
BEGIN
  s := pg_get_serial_sequence(format('%I.%I','public','base_user_role'), 'id');
  IF s IS NOT NULL THEN
    EXECUTE format('SELECT setval(%L, COALESCE((SELECT MAX(%I) FROM %I.%I),1), true)', s, 'id', 'public', 'base_user_role');
  END IF;
END $$;

-- dn_scan_data.id
ALTER TABLE public.dn_scan_data ALTER COLUMN id DROP DEFAULT;
ALTER TABLE public.dn_scan_data ALTER COLUMN id TYPE bigint USING (id)::bigint;
ALTER TABLE public.dn_scan_data ALTER COLUMN id ADD GENERATED BY DEFAULT AS IDENTITY;
DO $$
DECLARE s regclass;
BEGIN
  s := pg_get_serial_sequence(format('%I.%I','public','dn_scan_data'), 'id');
  IF s IS NOT NULL THEN
    EXECUTE format('SELECT setval(%L, COALESCE((SELECT MAX(%I) FROM %I.%I),1), true)', s, 'id', 'public', 'dn_scan_data');
  END IF;
END $$;

-- interface_invok_log.id
ALTER TABLE public.interface_invok_log ALTER COLUMN id ADD GENERATED BY DEFAULT AS IDENTITY;
DO $$
DECLARE s regclass;
BEGIN
  s := pg_get_serial_sequence(format('%I.%I','public','interface_invok_log'), 'id');
  IF s IS NOT NULL THEN
    EXECUTE format('SELECT setval(%L, COALESCE((SELECT MAX(%I) FROM %I.%I),1), true)', s, 'id', 'public', 'interface_invok_log');
  END IF;
END $$;

-- order_no_record.id
ALTER TABLE public.order_no_record ALTER COLUMN id DROP DEFAULT;
ALTER TABLE public.order_no_record ALTER COLUMN id TYPE bigint USING (id)::bigint;
ALTER TABLE public.order_no_record ALTER COLUMN id ADD GENERATED BY DEFAULT AS IDENTITY;
DO $$
DECLARE s regclass;
BEGIN
  s := pg_get_serial_sequence(format('%I.%I','public','order_no_record'), 'id');
  IF s IS NOT NULL THEN
    EXECUTE format('SELECT setval(%L, COALESCE((SELECT MAX(%I) FROM %I.%I),1), true)', s, 'id', 'public', 'order_no_record');
  END IF;
END $$;

-- order_no_sign.id
ALTER TABLE public.order_no_sign ALTER COLUMN id DROP DEFAULT;
ALTER TABLE public.order_no_sign ALTER COLUMN id TYPE bigint USING (id)::bigint;
ALTER TABLE public.order_no_sign ALTER COLUMN id ADD GENERATED BY DEFAULT AS IDENTITY;
DO $$
DECLARE s regclass;
BEGIN
  s := pg_get_serial_sequence(format('%I.%I','public','order_no_sign'), 'id');
  IF s IS NOT NULL THEN
    EXECUTE format('SELECT setval(%L, COALESCE((SELECT MAX(%I) FROM %I.%I),1), true)', s, 'id', 'public', 'order_no_sign');
  END IF;
END $$;

-- rtm_order_master_data.id
ALTER TABLE public.rtm_order_master_data ALTER COLUMN id DROP DEFAULT;
ALTER TABLE public.rtm_order_master_data ALTER COLUMN id TYPE bigint USING (id)::bigint;
ALTER TABLE public.rtm_order_master_data ALTER COLUMN id ADD GENERATED BY DEFAULT AS IDENTITY;
DO $$
DECLARE s regclass;
BEGIN
  s := pg_get_serial_sequence(format('%I.%I','public','rtm_order_master_data'), 'id');
  IF s IS NOT NULL THEN
    EXECUTE format('SELECT setval(%L, COALESCE((SELECT MAX(%I) FROM %I.%I),1), true)', s, 'id', 'public', 'rtm_order_master_data');
  END IF;
END $$;

-- rtm_order_master_data_details.id
ALTER TABLE public.rtm_order_master_data_details ALTER COLUMN id DROP DEFAULT;
ALTER TABLE public.rtm_order_master_data_details ALTER COLUMN id TYPE bigint USING (id)::bigint;
ALTER TABLE public.rtm_order_master_data_details ALTER COLUMN id ADD GENERATED BY DEFAULT AS IDENTITY;
DO $$
DECLARE s regclass;
BEGIN
  s := pg_get_serial_sequence(format('%I.%I','public','rtm_order_master_data_details'), 'id');
  IF s IS NOT NULL THEN
    EXECUTE format('SELECT setval(%L, COALESCE((SELECT MAX(%I) FROM %I.%I),1), true)', s, 'id', 'public', 'rtm_order_master_data_details');
  END IF;
END $$;

-- rtm_order_tm_master_data.id
ALTER TABLE public.rtm_order_tm_master_data ALTER COLUMN id DROP DEFAULT;
ALTER TABLE public.rtm_order_tm_master_data ALTER COLUMN id TYPE bigint USING (id)::bigint;
ALTER TABLE public.rtm_order_tm_master_data ALTER COLUMN id ADD GENERATED BY DEFAULT AS IDENTITY;
DO $$
DECLARE s regclass;
BEGIN
  s := pg_get_serial_sequence(format('%I.%I','public','rtm_order_tm_master_data'), 'id');
  IF s IS NOT NULL THEN
    EXECUTE format('SELECT setval(%L, COALESCE((SELECT MAX(%I) FROM %I.%I),1), true)', s, 'id', 'public', 'rtm_order_tm_master_data');
  END IF;
END $$;

-- SPE_GY_TRACE_SFTP_ANALYSIS_LOG_DETAIL.ID
ALTER TABLE public."SPE_GY_TRACE_SFTP_ANALYSIS_LOG_DETAIL" ALTER COLUMN "ID" ADD GENERATED BY DEFAULT AS IDENTITY;
DO $$
DECLARE s regclass;
BEGIN
  s := pg_get_serial_sequence(format('%I.%I','public','SPE_GY_TRACE_SFTP_ANALYSIS_LOG_DETAIL'), 'ID');
  IF s IS NOT NULL THEN
    EXECUTE format('SELECT setval(%L, COALESCE((SELECT MAX(%I) FROM %I.%I),1), true)', s, 'ID', 'public', 'SPE_GY_TRACE_SFTP_ANALYSIS_LOG_DETAIL');
  END IF;
END $$;

-- SPE_GY_TRACE_SYNC_QRCODE_REC.ID
ALTER TABLE public."SPE_GY_TRACE_SYNC_QRCODE_REC" ALTER COLUMN "ID" DROP DEFAULT;
ALTER TABLE public."SPE_GY_TRACE_SYNC_QRCODE_REC" ALTER COLUMN "ID" TYPE bigint USING ("ID")::bigint;
ALTER TABLE public."SPE_GY_TRACE_SYNC_QRCODE_REC" ALTER COLUMN "ID" ADD GENERATED BY DEFAULT AS IDENTITY;
DO $$
DECLARE s regclass;
BEGIN
  s := pg_get_serial_sequence(format('%I.%I','public','SPE_GY_TRACE_SYNC_QRCODE_REC'), 'ID');
  IF s IS NOT NULL THEN
    EXECUTE format('SELECT setval(%L, COALESCE((SELECT MAX(%I) FROM %I.%I),1), true)', s, 'ID', 'public', 'SPE_GY_TRACE_SYNC_QRCODE_REC');
  END IF;
END $$;

-- SPE_GY_TRACE_SYNC_QRCODE_VER.ID
ALTER TABLE public."SPE_GY_TRACE_SYNC_QRCODE_VER" ALTER COLUMN "ID" DROP DEFAULT;
ALTER TABLE public."SPE_GY_TRACE_SYNC_QRCODE_VER" ALTER COLUMN "ID" TYPE bigint USING ("ID")::bigint;
ALTER TABLE public."SPE_GY_TRACE_SYNC_QRCODE_VER" ALTER COLUMN "ID" ADD GENERATED BY DEFAULT AS IDENTITY;
DO $$
DECLARE s regclass;
BEGIN
  s := pg_get_serial_sequence(format('%I.%I','public','SPE_GY_TRACE_SYNC_QRCODE_VER'), 'ID');
  IF s IS NOT NULL THEN
    EXECUTE format('SELECT setval(%L, COALESCE((SELECT MAX(%I) FROM %I.%I),1), true)', s, 'ID', 'public', 'SPE_GY_TRACE_SYNC_QRCODE_VER');
  END IF;
END $$;

-- SPE_GY_TRACE_SYNC_TRACE_MASTER.ID
ALTER TABLE public."SPE_GY_TRACE_SYNC_TRACE_MASTER" ALTER COLUMN "ID" DROP DEFAULT;
ALTER TABLE public."SPE_GY_TRACE_SYNC_TRACE_MASTER" ALTER COLUMN "ID" TYPE bigint USING ("ID")::bigint;
ALTER TABLE public."SPE_GY_TRACE_SYNC_TRACE_MASTER" ALTER COLUMN "ID" ADD GENERATED BY DEFAULT AS IDENTITY;
DO $$
DECLARE s regclass;
BEGIN
  s := pg_get_serial_sequence(format('%I.%I','public','SPE_GY_TRACE_SYNC_TRACE_MASTER'), 'ID');
  IF s IS NOT NULL THEN
    EXECUTE format('SELECT setval(%L, COALESCE((SELECT MAX(%I) FROM %I.%I),1), true)', s, 'ID', 'public', 'SPE_GY_TRACE_SYNC_TRACE_MASTER');
  END IF;
END $$;

-- spout_trace_trans.trans_id
ALTER TABLE public.spout_trace_trans ALTER COLUMN trans_id DROP DEFAULT;
ALTER TABLE public.spout_trace_trans ALTER COLUMN trans_id TYPE bigint USING (trans_id)::bigint;
ALTER TABLE public.spout_trace_trans ALTER COLUMN trans_id ADD GENERATED BY DEFAULT AS IDENTITY;
DO $$
DECLARE s regclass;
BEGIN
  s := pg_get_serial_sequence(format('%I.%I','public','spout_trace_trans'), 'trans_id');
  IF s IS NOT NULL THEN
    EXECUTE format('SELECT setval(%L, COALESCE((SELECT MAX(%I) FROM %I.%I),1), true)', s, 'trans_id', 'public', 'spout_trace_trans');
  END IF;
END $$;

-- trace_cdc_outbound.id
ALTER TABLE public.trace_cdc_outbound ALTER COLUMN id DROP DEFAULT;
ALTER TABLE public.trace_cdc_outbound ALTER COLUMN id TYPE bigint USING (id)::bigint;
ALTER TABLE public.trace_cdc_outbound ALTER COLUMN id ADD GENERATED BY DEFAULT AS IDENTITY;
DO $$
DECLARE s regclass;
BEGIN
  s := pg_get_serial_sequence(format('%I.%I','public','trace_cdc_outbound'), 'id');
  IF s IS NOT NULL THEN
    EXECUTE format('SELECT setval(%L, COALESCE((SELECT MAX(%I) FROM %I.%I),1), true)', s, 'id', 'public', 'trace_cdc_outbound');
  END IF;
END $$;

-- trace_lable_pattern.id
ALTER TABLE public.trace_lable_pattern ALTER COLUMN id DROP DEFAULT;
ALTER TABLE public.trace_lable_pattern ALTER COLUMN id TYPE bigint USING (id)::bigint;
ALTER TABLE public.trace_lable_pattern ALTER COLUMN id ADD GENERATED BY DEFAULT AS IDENTITY;
DO $$
DECLARE s regclass;
BEGIN
  s := pg_get_serial_sequence(format('%I.%I','public','trace_lable_pattern'), 'id');
  IF s IS NOT NULL THEN
    EXECUTE format('SELECT setval(%L, COALESCE((SELECT MAX(%I) FROM %I.%I),1), true)', s, 'id', 'public', 'trace_lable_pattern');
  END IF;
END $$;

-- trace_lable_qrcode.id
ALTER TABLE public.trace_lable_qrcode ALTER COLUMN id DROP DEFAULT;
ALTER TABLE public.trace_lable_qrcode ALTER COLUMN id TYPE bigint USING (id)::bigint;
ALTER TABLE public.trace_lable_qrcode ALTER COLUMN id ADD GENERATED BY DEFAULT AS IDENTITY;
DO $$
DECLARE s regclass;
BEGIN
  s := pg_get_serial_sequence(format('%I.%I','public','trace_lable_qrcode'), 'id');
  IF s IS NOT NULL THEN
    EXECUTE format('SELECT setval(%L, COALESCE((SELECT MAX(%I) FROM %I.%I),1), true)', s, 'id', 'public', 'trace_lable_qrcode');
  END IF;
END $$;

-- trace_mdm_manifest.id
ALTER TABLE public.trace_mdm_manifest ALTER COLUMN id DROP DEFAULT;
ALTER TABLE public.trace_mdm_manifest ALTER COLUMN id TYPE bigint USING (id)::bigint;
ALTER TABLE public.trace_mdm_manifest ALTER COLUMN id ADD GENERATED BY DEFAULT AS IDENTITY;
DO $$
DECLARE s regclass;
BEGIN
  s := pg_get_serial_sequence(format('%I.%I','public','trace_mdm_manifest'), 'id');
  IF s IS NOT NULL THEN
    EXECUTE format('SELECT setval(%L, COALESCE((SELECT MAX(%I) FROM %I.%I),1), true)', s, 'id', 'public', 'trace_mdm_manifest');
  END IF;
END $$;

-- trace_mdm_operation_record.id
ALTER TABLE public.trace_mdm_operation_record ALTER COLUMN id DROP DEFAULT;
ALTER TABLE public.trace_mdm_operation_record ALTER COLUMN id TYPE bigint USING (id)::bigint;
ALTER TABLE public.trace_mdm_operation_record ALTER COLUMN id ADD GENERATED BY DEFAULT AS IDENTITY;
DO $$
DECLARE s regclass;
BEGIN
  s := pg_get_serial_sequence(format('%I.%I','public','trace_mdm_operation_record'), 'id');
  IF s IS NOT NULL THEN
    EXECUTE format('SELECT setval(%L, COALESCE((SELECT MAX(%I) FROM %I.%I),1), true)', s, 'id', 'public', 'trace_mdm_operation_record');
  END IF;
END $$;

-- trace_mdm_qr_code.id
ALTER TABLE public.trace_mdm_qr_code ALTER COLUMN id DROP DEFAULT;
ALTER TABLE public.trace_mdm_qr_code ALTER COLUMN id TYPE bigint USING (id)::bigint;
ALTER TABLE public.trace_mdm_qr_code ALTER COLUMN id ADD GENERATED BY DEFAULT AS IDENTITY;
DO $$
DECLARE s regclass;
BEGIN
  s := pg_get_serial_sequence(format('%I.%I','public','trace_mdm_qr_code'), 'id');
  IF s IS NOT NULL THEN
    EXECUTE format('SELECT setval(%L, COALESCE((SELECT MAX(%I) FROM %I.%I),1), true)', s, 'id', 'public', 'trace_mdm_qr_code');
  END IF;
END $$;

-- trace_mdm_qr_code_hash.HASH_ID
ALTER TABLE public.trace_mdm_qr_code_hash ALTER COLUMN "HASH_ID" DROP DEFAULT;
ALTER TABLE public.trace_mdm_qr_code_hash ALTER COLUMN "HASH_ID" TYPE bigint USING ("HASH_ID")::bigint;
ALTER TABLE public.trace_mdm_qr_code_hash ALTER COLUMN "HASH_ID" ADD GENERATED BY DEFAULT AS IDENTITY;
DO $$
DECLARE s regclass;
BEGIN
  s := pg_get_serial_sequence(format('%I.%I','public','trace_mdm_qr_code_hash'), 'HASH_ID');
  IF s IS NOT NULL THEN
    EXECUTE format('SELECT setval(%L, COALESCE((SELECT MAX(%I) FROM %I.%I),1), true)', s, 'HASH_ID', 'public', 'trace_mdm_qr_code_hash');
  END IF;
END $$;

-- trace_mdm_qr_code_record.id
ALTER TABLE public.trace_mdm_qr_code_record ALTER COLUMN id DROP DEFAULT;
ALTER TABLE public.trace_mdm_qr_code_record ALTER COLUMN id TYPE bigint USING (id)::bigint;
ALTER TABLE public.trace_mdm_qr_code_record ALTER COLUMN id ADD GENERATED BY DEFAULT AS IDENTITY;
DO $$
DECLARE s regclass;
BEGIN
  s := pg_get_serial_sequence(format('%I.%I','public','trace_mdm_qr_code_record'), 'id');
  IF s IS NOT NULL THEN
    EXECUTE format('SELECT setval(%L, COALESCE((SELECT MAX(%I) FROM %I.%I),1), true)', s, 'id', 'public', 'trace_mdm_qr_code_record');
  END IF;
END $$;

-- trace_mdm_qr_code_ver.VER_ID
ALTER TABLE public.trace_mdm_qr_code_ver ALTER COLUMN "VER_ID" DROP DEFAULT;
ALTER TABLE public.trace_mdm_qr_code_ver ALTER COLUMN "VER_ID" TYPE bigint USING ("VER_ID")::bigint;
ALTER TABLE public.trace_mdm_qr_code_ver ALTER COLUMN "VER_ID" ADD GENERATED BY DEFAULT AS IDENTITY;
DO $$
DECLARE s regclass;
BEGIN
  s := pg_get_serial_sequence(format('%I.%I','public','trace_mdm_qr_code_ver'), 'VER_ID');
  IF s IS NOT NULL THEN
    EXECUTE format('SELECT setval(%L, COALESCE((SELECT MAX(%I) FROM %I.%I),1), true)', s, 'VER_ID', 'public', 'trace_mdm_qr_code_ver');
  END IF;
END $$;

-- trace_mdm_series.id
ALTER TABLE public.trace_mdm_series ALTER COLUMN id ADD GENERATED BY DEFAULT AS IDENTITY;
DO $$
DECLARE s regclass;
BEGIN
  s := pg_get_serial_sequence(format('%I.%I','public','trace_mdm_series'), 'id');
  IF s IS NOT NULL THEN
    EXECUTE format('SELECT setval(%L, COALESCE((SELECT MAX(%I) FROM %I.%I),1), true)', s, 'id', 'public', 'trace_mdm_series');
  END IF;
END $$;

-- trace_order_out_push_log.id
ALTER TABLE public.trace_order_out_push_log ALTER COLUMN id ADD GENERATED BY DEFAULT AS IDENTITY;
DO $$
DECLARE s regclass;
BEGIN
  s := pg_get_serial_sequence(format('%I.%I','public','trace_order_out_push_log'), 'id');
  IF s IS NOT NULL THEN
    EXECUTE format('SELECT setval(%L, COALESCE((SELECT MAX(%I) FROM %I.%I),1), true)', s, 'id', 'public', 'trace_order_out_push_log');
  END IF;
END $$;

-- trace_prod_material.id
ALTER TABLE public.trace_prod_material ALTER COLUMN id DROP DEFAULT;
ALTER TABLE public.trace_prod_material ALTER COLUMN id TYPE bigint USING (id)::bigint;
ALTER TABLE public.trace_prod_material ALTER COLUMN id ADD GENERATED BY DEFAULT AS IDENTITY;
DO $$
DECLARE s regclass;
BEGIN
  s := pg_get_serial_sequence(format('%I.%I','public','trace_prod_material'), 'id');
  IF s IS NOT NULL THEN
    EXECUTE format('SELECT setval(%L, COALESCE((SELECT MAX(%I) FROM %I.%I),1), true)', s, 'id', 'public', 'trace_prod_material');
  END IF;
END $$;

-- trace_prod_material_oevsrp.id
ALTER TABLE public.trace_prod_material_oevsrp ALTER COLUMN id DROP DEFAULT;
ALTER TABLE public.trace_prod_material_oevsrp ALTER COLUMN id TYPE bigint USING (id)::bigint;
ALTER TABLE public.trace_prod_material_oevsrp ALTER COLUMN id ADD GENERATED BY DEFAULT AS IDENTITY;
DO $$
DECLARE s regclass;
BEGIN
  s := pg_get_serial_sequence(format('%I.%I','public','trace_prod_material_oevsrp'), 'id');
  IF s IS NOT NULL THEN
    EXECUTE format('SELECT setval(%L, COALESCE((SELECT MAX(%I) FROM %I.%I),1), true)', s, 'id', 'public', 'trace_prod_material_oevsrp');
  END IF;
END $$;

-- trace_rtm_order_time_record.id
ALTER TABLE public.trace_rtm_order_time_record ALTER COLUMN id DROP DEFAULT;
ALTER TABLE public.trace_rtm_order_time_record ALTER COLUMN id TYPE bigint USING (id)::bigint;
ALTER TABLE public.trace_rtm_order_time_record ALTER COLUMN id ADD GENERATED BY DEFAULT AS IDENTITY;
DO $$
DECLARE s regclass;
BEGIN
  s := pg_get_serial_sequence(format('%I.%I','public','trace_rtm_order_time_record'), 'id');
  IF s IS NOT NULL THEN
    EXECUTE format('SELECT setval(%L, COALESCE((SELECT MAX(%I) FROM %I.%I),1), true)', s, 'id', 'public', 'trace_rtm_order_time_record');
  END IF;
END $$;

-- trace_scanin.trans_id
ALTER TABLE public.trace_scanin ALTER COLUMN trans_id DROP DEFAULT;
ALTER TABLE public.trace_scanin ALTER COLUMN trans_id TYPE bigint USING (trans_id)::bigint;
ALTER TABLE public.trace_scanin ALTER COLUMN trans_id ADD GENERATED BY DEFAULT AS IDENTITY;
DO $$
DECLARE s regclass;
BEGIN
  s := pg_get_serial_sequence(format('%I.%I','public','trace_scanin'), 'trans_id');
  IF s IS NOT NULL THEN
    EXECUTE format('SELECT setval(%L, COALESCE((SELECT MAX(%I) FROM %I.%I),1), true)', s, 'trans_id', 'public', 'trace_scanin');
  END IF;
END $$;

-- TRACE_STOCK_IN_SYNC_INFO.BATCH_ID
ALTER TABLE public."TRACE_STOCK_IN_SYNC_INFO" ALTER COLUMN "BATCH_ID" ADD GENERATED BY DEFAULT AS IDENTITY;
DO $$
DECLARE s regclass;
BEGIN
  s := pg_get_serial_sequence(format('%I.%I','public','TRACE_STOCK_IN_SYNC_INFO'), 'BATCH_ID');
  IF s IS NOT NULL THEN
    EXECUTE format('SELECT setval(%L, COALESCE((SELECT MAX(%I) FROM %I.%I),1), true)', s, 'BATCH_ID', 'public', 'TRACE_STOCK_IN_SYNC_INFO');
  END IF;
END $$;

-- TRACE_STOCK_IN_SYNC_INFO_DETAIL.ID
ALTER TABLE public."TRACE_STOCK_IN_SYNC_INFO_DETAIL" ALTER COLUMN "ID" ADD GENERATED BY DEFAULT AS IDENTITY;
DO $$
DECLARE s regclass;
BEGIN
  s := pg_get_serial_sequence(format('%I.%I','public','TRACE_STOCK_IN_SYNC_INFO_DETAIL'), 'ID');
  IF s IS NOT NULL THEN
    EXECUTE format('SELECT setval(%L, COALESCE((SELECT MAX(%I) FROM %I.%I),1), true)', s, 'ID', 'public', 'TRACE_STOCK_IN_SYNC_INFO_DETAIL');
  END IF;
END $$;

-- trace_trans.trans_id
ALTER TABLE public.trace_trans ALTER COLUMN trans_id DROP DEFAULT;
ALTER TABLE public.trace_trans ALTER COLUMN trans_id TYPE bigint USING (trans_id)::bigint;
ALTER TABLE public.trace_trans ALTER COLUMN trans_id ADD GENERATED BY DEFAULT AS IDENTITY;
DO $$
DECLARE s regclass;
BEGIN
  s := pg_get_serial_sequence(format('%I.%I','public','trace_trans'), 'trans_id');
  IF s IS NOT NULL THEN
    EXECUTE format('SELECT setval(%L, COALESCE((SELECT MAX(%I) FROM %I.%I),1), true)', s, 'trans_id', 'public', 'trace_trans');
  END IF;
END $$;

-- trans_data_statistics.id
ALTER TABLE public.trans_data_statistics ALTER COLUMN id DROP DEFAULT;
ALTER TABLE public.trans_data_statistics ALTER COLUMN id TYPE bigint USING (id)::bigint;
ALTER TABLE public.trans_data_statistics ALTER COLUMN id ADD GENERATED BY DEFAULT AS IDENTITY;
DO $$
DECLARE s regclass;
BEGIN
  s := pg_get_serial_sequence(format('%I.%I','public','trans_data_statistics'), 'id');
  IF s IS NOT NULL THEN
    EXECUTE format('SELECT setval(%L, COALESCE((SELECT MAX(%I) FROM %I.%I),1), true)', s, 'id', 'public', 'trans_data_statistics');
  END IF;
END $$;

-- w_barcode_bk.id
ALTER TABLE public.w_barcode_bk ALTER COLUMN id DROP DEFAULT;
ALTER TABLE public.w_barcode_bk ALTER COLUMN id TYPE bigint USING (id)::bigint;
ALTER TABLE public.w_barcode_bk ALTER COLUMN id ADD GENERATED BY DEFAULT AS IDENTITY;
DO $$
DECLARE s regclass;
BEGIN
  s := pg_get_serial_sequence(format('%I.%I','public','w_barcode_bk'), 'id');
  IF s IS NOT NULL THEN
    EXECUTE format('SELECT setval(%L, COALESCE((SELECT MAX(%I) FROM %I.%I),1), true)', s, 'id', 'public', 'w_barcode_bk');
  END IF;
END $$;

-- identity columns processed: 43
COMMIT;