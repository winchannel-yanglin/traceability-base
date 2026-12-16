1.更新长尾dot为空 --UPDATE a set a.production_week = b.production_week   from trace_mdm_qr_code a join trace_prod_material  b on  a.bead_barcode = b.tire_serial_no
WHERE
	a.is_deleted = 0
AND a.order_type = 1
AND a.production_week IS NULL
AND a.bead_barcode IN (
	SELECT
		bead_barcode
	FROM
		trace_mdm_qr_code
	WHERE
		is_deleted = 0
	AND order_type = 1
	AND production_week IS NULL
) 2.条码标签编码修改 (lable_code - 标签编码) SELECT
                                     *
                                 FROM
                                     [dbo].[trace_lable_qrcode]
                                 WHERE
                                     [lable_code] = '578632dj' --update trace_lable_qrcode set lable_code = '2157655' where lable_code = '578632dj'
                                     3.删除重复的hash数据 --数据检查
SELECT
    qr_code
FROM
    trace_mdm_qr_code_hash
GROUP BY
    qr_code
HAVING
        COUNT (qr_code) > 1 SELECT
			*
FROM
    trace_mdm_qr_code_hash
WHERE
    hash_id IN (
    SELECT
    MIN (hash_id)
    FROM
    trace_mdm_qr_code_hash
    GROUP BY
    qr_code
    HAVING
    COUNT (qr_code) > 1
    ) SELECT
          *
      FROM
          trace_mdm_qr_code_hash
      WHERE
              qr_code = 'hFjaIVnLDZrLJEqUGUhPIr';

-- 执行删除操作-删除重复的hash数据
--delete from trace_mdm_qr_code_hash  where hash_id in (
SELECT
    MIN (hash_id)
FROM
    trace_mdm_qr_code_hash WITH (nolock)
GROUP BY
    qr_code
HAVING
    COUNT (qr_code) > 1
    ) 4.补全中外运的缺失条码原数据 --insert into trace_prod_material (tire_serial_no,material_no,production_week,is_deleted,created_time,created_by)
SELECT
    BARCODE AS tire_serial_no,
    SAPMATCODE AS material_no,
    '5222' AS production_week,
    0 AS is_deleted,
    GETDATE() AS created_time,
    'dyq' AS created_by
FROM
    SPE_GY_TRACE_SYNC_TRACE_MASTER
WHERE
        BARCODE IN (
        SELECT
            q.bead_barcode -- q.created_time
        FROM
            trace_mdm_qr_code q
        WHERE
                (
                    SELECT
                        COUNT (1) AS num
                    FROM
                        trace_prod_material p
                    WHERE
                            q.bead_barcode = p.tire_serial_no
                ) = 0
    ) 5.操作仓库数据、服务商数据（删除修改） 操作trace_mdm_qr_code (
		条码二维码绑定信息表
	) 、trace_trans (
		仓库出入库、服务商出入库、转库记录表
	) 、order_no_record (标签表) 、dn_scan_data (
		仓库用户扫描发货单表
	) 四张表即可 6.导出长尾月份数据 操作longtail_data_export文件输入查询条件即可 SELECT
    TOP 100 *
FROM
    longtail_data_export
WHERE
    1 = 1 7.补全 dot 为三位的数据 --update trace_mdm_qr_code  set production_week = '0'+production_week where is_deleted = 0 and  LEN(production_week)= 3   -- and id =205036
    8.长尾更新dot wei 空 --更新前数据检查
SELECT
    bead_barcode,
    production_week
FROM
    trace_mdm_qr_code
WHERE
        is_deleted = 0
  AND order_type = 1
  AND bead_barcode = '2330747738' --  and production_week is null
  --UPDATE a set a.production_week = b.production_week   from trace_mdm_qr_code a join trace_prod_material  b on  a.bead_barcode = b.tire_serial_no
    WHERE
			a.is_deleted = 0
		AND a.order_type = 0
		AND a.production_week IS NULL
		AND a.bead_barcode IN (
			SELECT
				bead_barcode
			FROM
				trace_mdm_qr_code
			WHERE
				is_deleted = 0
			AND production_week IS NULL
			AND order_type = 1
		) 9.导入缺失的数据 (
			label0628为一个临时表
		) --导入前数据检查
SELECT
    *
FROM
    trace_lable_pattern
WHERE
        lable_code IN (
        SELECT
            lable_code
        FROM
    [dbo].[label0628]
    ) --INSERT INTO [dbo].[trace_lable_pattern] ([created_by], [is_deleted], [version], [lable_code],[tire_sap_code])
SELECT
    'dyq' AS created_by,
    0 AS is_deleted,
    0 AS version,
    lable_code,
    tire_sap_code
FROM
    [dbo].[label0628] 10.仓库人扫码枪看到100条，PC后台只看到90条,
				处理的方式如下 --查询对应DO单和skuCode对应条数，查看创建人是否一样
--user202202160001:哈尔滨百淋德轮胎有限公司(SP)
--user202108300997:常熟外库(CDC)
SELECT
    TOP 10 *
FROM
    base_user
WHERE
        code IN (
                 'user202202160001',
                 'user202108300990',
                 'user202108300997'
        ) SELECT
						*
FROM
    [dbo].[trace_mdm_qr_code]
WHERE
    source = 'warehouse_link'
  AND [gy_do_number] = '470955501'
  AND sku_code = '78009388'
  AND created_by = 'user202112260888'
  AND production_week = '1923' --询问仓库操作人使用的是哪个账号，随后将创建人修改为他使用的账号
--update trace_mdm_qr_code set created_by = 'user202112260888'  WHERE [gy_do_number] = '470955501' and created_by = 'user202202170087' and sku_code = '578842' -- and  production_week = '1923'
SELECT
    *
FROM
    base_user
WHERE
        type = 'CDC' SELECT
							TOP 10000 *
FROM
    trace_mdm_qr_code
WHERE
    updated_by IN (
    SELECT
    code
    FROM
    base_user
    WHERE
    cust_id = '7502'
    )
  AND source = 'warehouse_link'
  AND created_by IS NULL SELECT
                             TOP 10000 *
                         FROM
                             trace_mdm_qr_code
                         WHERE
                             created_by IS NULL
                           AND source = 'warehouse_link' SELECT
							*
                         FROM
                             [dbo].[base_user]
                         WHERE
                             code = 'user202108300997' SELECT
                                                           *
                                                       FROM
                                                           [dbo].[base_user]
                                                       WHERE
                                                           code = 'user202202160001' SELECT
                                                                                         *
                                                                                     FROM
                                                                                         trace_trans
                                                                                     WHERE
                                                                                             bead_barcode = '103508067' 11.定位位置 已增加、base_customer_info 登陆主信息已添加，需要手动添加账号信息 (base_user) 的处理方式 --INSERT INTO [Traceability].[dbo].[base_user] ( [cust_id], [code], [name], [sex], [mobile], [email], [type], [status], [password], [last_login_time],
									[created_time],
									[updated_time],
									[updated_by],
									[created_by],
									[is_deleted],
									[version],
									[picture_url],
									[is_upload_logs]
)
                                                                                     VALUES
                                                                                         (
                                                                                         '4264',
                                                                                         'user202202170373',
                                                                                         '江苏康众汽配有限公司',
                                                                                         '1',
                                                                                         '18678063999',
                                                                                         NULL,
                                                                                         'SP',
                                                                                         '1',
                                                                                         'goodyear1234567',
                                                                                         '2022-05-17 10:48:47.123',
                                                                                         '2022-03-02 14:39:11.667',
                                                                                         '2022-05-17 10:48:47.127',
                                                                                         NULL,
                                                                                         NULL,
                                                                                         '0',
                                                                                         '1',
                                                                                         NULL,
                                                                                         '0'
                                                                                         );

12.清理trace_mdm_qr_code_hash表重复数据 --1.查询hash表qr_code重复的数据
SELECT
    *
FROM
    trace_mdm_qr_code_hash
WHERE
        hash_id IN (
        SELECT
            hash_id c
        FROM
            (
                SELECT
                    row_number () OVER (
						partition BY qr_code
						ORDER BY
							created_time DESC
					) AS rn ,*
                FROM
                    trace_mdm_qr_code_hash WITH (nolock)
            ) ci
        WHERE
                ci.rn > 1 --and ci.version='01'
    ) --2.备份hash表qr_code重复的数据
--select * into trace_mdm_qr_code_hash_copy20231021 from (
SELECT
    row_number () OVER (
			partition BY qr_code
			ORDER BY
				created_time DESC
		) AS rn ,*
FROM
    trace_mdm_qr_code_hash WITH (nolock)
) ci
WHERE
    ci.rn > 1 --and ci.version='01'
--3.清理hash表qr_code重复的数据
--DELETE from trace_mdm_qr_code_hash where hash_id in (
SELECT
    hash_id trace_mdm_qr_code_hash
FROM
    (
        SELECT
            row_number () OVER (
					partition BY qr_code
					ORDER BY
						created_time DESC
				) AS rn ,*
        FROM
            trace_mdm_qr_code_hash WITH (nolock)
    ) ci
WHERE
        ci.rn > 1 --and ci.version='01'
    ) 13.订单一共四条轮胎，出库了三条，另一条没有出库记录 (trace_trans) ，且已操作不了出库 (
	order_no_record : sp出库订单信息b (
		订单完成会新增一条记录信息
	)
) --1.处理方式:需要手动处理，将order_no_record表里面对应订单数据删除（is_deleted改为1即可）,以后即可将剩余的继续出库
--update order_no_record set is_deleted=1 where order_no='W2308151531483335041'
14.标签代码 (标签编码) 修改 - 583644dj 修改为 2178870 --1.数据检查
SELECT
    *
FROM
    trace_lable_qrcode
WHERE
        lable_code = '583835dj' --2.数据备份
        --select * into trace_lable_qrcode_20230815 from trace_lable_qrcode where lable_code='586239'
        --3.数据修改
        --update trace_lable_qrcode set lable_code = '2178868' where lable_code='583835dj'
    15.条码主数据对应的SKU 579045 dj 修改成 578631 --1.数据检查
SELECT
    *
FROM
    trace_prod_material
WHERE
        material_no = '579045 dj' --2.数据备份
--select * into trace_prod_material_20230815 from trace_prod_material where material_no='578599'
--3.数据修改
--update trace_prod_material set material_no = '2174232' where material_no='579045 dj'
SELECT
    *
FROM
    trace_prod_material_20230815 16.仓库重复出库 (
				导致入库时提示“存在仓库未出库的条形码”
			) ==> 原因：仓库没提交在缓存里的 --1.数据检查
SELECT
    *
FROM
    trace_trans
WHERE
        gy_do_number = '477426837'
  AND trans_type = 'out' --2.数据备份
SELECT
    * INTO trace_trans_20230817
FROM
    trace_trans
WHERE
        trans_id IN (
        SELECT
            trans_id
        FROM
            trace_trans
        WHERE
                gy_do_number = '477426837'
          AND trans_type = 'out'
    ) --3.重复出库记录清理
--delete from trace_trans where trans_id in(
SELECT
    trans_id
FROM
    (
        SELECT
            ROW_NUMBER () OVER (
								partition BY bead_barcode
								ORDER BY
									created_time DESC
							) AS rn ,*
        FROM
            trace_trans
        WHERE
                gy_do_number = '477426837'
          AND is_deleted = '0'
          AND trans_type = 'out'
    ) gy
WHERE
        gy.rn > 1
    ) --4.检查出库表和条码二维码表数量是否相等
SELECT
    *
FROM
    trace_trans
WHERE
        gy_do_number = '477426837'
  AND trans_type = 'out'
  AND is_deleted = '0' SELECT
	*
FROM
    trace_mdm_qr_code
WHERE
    gy_do_number = '477426837'
  AND is_deleted = '0' SELECT
                           *
                       FROM
                           trace_mdm_qr_code
                       WHERE
                               gy_do_number = '477426837'
                         AND is_deleted = '0'
                         AND qr_code NOT IN (
                           SELECT
                               qr_code
                           FROM
                               trace_trans
                           WHERE
                                   gy_do_number = '477426837'
                             AND trans_type = 'out'
                             AND is_deleted = '0'
                       ) 17.扫码枪展示的入库数量和实际的对不上（外运同步） SPE_GY_TRACE_SYNC_TRACE_MASTER : ISUPDATE (1 : 已处理 ; 0 : 未处理) SELECT
                           *
                       FROM
                           SPE_GY_TRACE_SYNC_TRACE_MASTER
                       WHERE
                           SHIPNUMBER3PL = 'WA239270043' SELECT
                                                             *
                                                         FROM
                                                             trace_mdm_qr_code
                                                         WHERE
                                                                 grouping_qr_code = 'WA239270043' --1.先查这个表数据：SPE_GY_TRACE_SYNC_TRACE_MASTER
--2.定位到外运同步的sftp文件，检查数量是否对的上(/gy-ap-cn-qr-prod-s3-01/remark/tracemaster)
--重新解析路径:/gy-ap-cn-qr-prod-s3-01/tracemaster
--3.对比SPE_GY_TRACE_SYNC_TRACE_MASTER和trace_trans表，查看缺啥，删除对应bear_code重新导入sftp文件进行解析(数量对不上的情况)
SELECT
    ISUPDATE ,*
FROM
    SPE_GY_TRACE_SYNC_TRACE_MASTER
WHERE
        SHIPNUMBER3PL = 'WA23B244011'
  AND sapmatcode = '588194'
  AND QRCODE NOT IN (
    SELECT
        qr_code
    FROM
        trace_trans
    WHERE
            gy_do_number = 'WA23B244011'
      AND sku_code = '588194'
) --4.若外运给的8条，我们这trace_trans里面只有五条，则查trace_mdm_qr_code、trace_trans表，通过dead_barcode查找，直接删除，删除后会自动解析（is_delete=1）
SELECT
    is_deleted ,*
FROM
    trace_mdm_qr_code
WHERE
        bead_barcode IN (
        SELECT
            BARCODE
        FROM
            SPE_GY_TRACE_SYNC_TRACE_MASTER
        WHERE
                SHIPNUMBER3PL = 'WA238230080'
          AND sapmatcode = '532421'
          AND QRCODE NOT IN (
            SELECT
                qr_code
            FROM
                trace_trans
            WHERE
                    gy_do_number = 'WA238230080'
              AND sku_code = '532421'
        )
    ) --5.对比SPE_GY_TRACE_SYNC_TRACE_MASTER和trace_mdm_qr_code表，查看缺啥，删除对应bear_code重新导入sftp文件进行解析(数量对不上的情况)
SELECT
    ISUPDATE ,*
FROM
    SPE_GY_TRACE_SYNC_TRACE_MASTER
WHERE
        SHIPNUMBER3PL = 'WA23B244011'
  AND sapmatcode = '588194'
  AND QRCODE NOT IN (
    SELECT
        qr_code
    FROM
        trace_mdm_qr_code
    WHERE
            grouping_qr_code = 'WA23B244011'
      AND sap_material_number = '588194'
) 18.服务商出库，操作后弹窗提示 "服务器内部异常!" ，查看日志：java.lang.IllegalStateException : Duplicate KEY 477408220 (存在重复的qrcode) --1.日期查询:cat -n business-microservice.3.log  |grep "spCreateOutTrans error" -C 50
--2.根据gy_do_number查询表trace_mdm_qr_code QR_CODE重复的记录
SELECT
    *
FROM
    (
        SELECT
            row_number () OVER (
							partition BY qr_code
							ORDER BY
								created_time DESC
						) AS index_id ,*
        FROM
            trace_mdm_qr_code
        WHERE
                gy_do_number = '477464787'
    ) qr
WHERE
        qr.index_id > 1 --3.按照创建时间降序排序，保留最新的一条（is_deleted=1）
    19.RTM新注册门店导入溯源系统 (
					插入前判断 "手机号" 是否重复，且以服务商为准
				) --依次插入以下三个表
SELECT
    TOP 1000 *
FROM
    base_customer_info
WHERE
        id = '4507' SELECT
						TOP 1000 *
FROM
    base_user
WHERE
    mobile = '18678063999' SELECT
                               TOP 1000 *
                           FROM
                               base_customer_gps
                           WHERE
                                   cust_id = '4507' --1.导入前先检查手机号是否已存在，存在则以服务商为主(防止用户登录异常)
SELECT
    *
FROM
    base_user
WHERE
        mobile IN (
                   '18612728856',
                   '15199694094'
        ) --2.base_customer_info数据插入
        --INSERT INTO base_customer_info ([cust_code], [ext_code], [cust_type], [cust_name], [state], [created_time], [updated_time], [updated_by], [created_by], [is_deleted], [version], [parent_code], [rtm_plant], [rel_type])
    VALUES
								(
									'78002674',
									'78002674',
									'REL',
									'沈阳市大东区鸿福达轮胎经销部',
									'1',
									'2021-08-30 13:57:46.797',
									NULL,
									NULL,
									NULL,
									'0',
									'0',
									'104283',
									NULL,
									'Z01'
								) ; = "INSERT INTO base_customer_info ([cust_code], [ext_code], [cust_type], [cust_name], [state], [created_time], [updated_time], [updated_by], [created_by], [is_deleted], [version], [parent_code], [rtm_plant], [rel_type])
VALUES ('" && "','" && "','REL','" && "',1,GETDATE(),null,null,null,0,0,'" && "',null,'" && "');" --3.base_user数据插入
								--INSERT INTO base_user ([cust_id], [code], [name], [sex], [mobile],[type], [status], [password], [last_login_time], [created_time], [updated_time], [is_deleted], [version], [is_upload_logs])
							VALUES
								(
									'999999',
									'"&&"',
									'"&&"',
									'1',
									'"&&"',
									'REL',
									'1',
									'goodyear1234567',
									NULL,
									GETDATE(),
									GETDATE(),
									'0',
									'22',
									'0'
								) ; --更新base_user
								--update bu set bu.cust_id=bci.id
FROM
								base_user bu
							INNER JOIN base_customer_info bci ON bu.name = bci.cust_name
							AND bci.cust_type = 'REL'
							WHERE
								bu.type = 'REL'
							AND bu.cust_id = 999999
							AND bu.created_time > '2023-11-22 03:45:19.703' --更新base_customer_gps
							--update bu set bug.cust_id=bci.id
							FROM
								base_customer_gps bug
							INNER JOIN base_customer_info bci ON bug.factory_name = bci.cust_name
							AND bci.cust_type = 'REL'
							WHERE
								bug.cust_id = 888888 20.SAP推送记录查询 SELECT
                                                                      TOP 200 *
                                                                  FROM
                                                                      base_call_record
                                                                  WHERE
                                                                          grouping_qr_code = '477449675'
                                                                     OR gy_do_number = '477449675'
                                                                  ORDER BY
                                                                      created_time DESC SELECT
										TOP 200 *
                                                                  FROM
                                                                      base_call_record
                                                                  ORDER BY
                                                                      created_time DESC SAP返回示例： { "MT_Goods_Receipt_Response_RTM_CN" :{ "DATA" :{ "MESSAGE" : "PL Stock in transit exceeded by 50 PC : 579320 A7BD 7BD0 RP",
										"NUMBER" : "022",
										"ID" : "M7",
										"TYPE" : "E" }}, "responseCode" : 200 } ================= getSapDnCodeList --------jsonBean 返回数据:
										{ "MT_Delivery_Query_Response_RTM_CN" :{ "Line" :{ "LINE_ITM" : "000010",
										"QTY" : "10.000",
										"SAP_DESC" : "225/55R16 95Y EXCELLENCE AO FP",
										"SAP_MATERIAL" : "525904" }, "DO_NUMBER" : "0477368349",
										"SHIPTO" : "A76C" }, "responseCode" : 200 } --请求外运接口日志
SELECT
    TOP 100 *
FROM
    interface_invok_log
WHERE
        request LIKE '%285312041809%'
ORDER BY
    created_time DESC 21.溯源用户登录提示“服务器内部错误” --原因可能是手机号重复了，服务商和门店用的同一个手机号，只需要删除门店的账号，保留服务商的账号(is_deleted=1)
SELECT
    TOP 10 *
FROM
    base_user
WHERE
        mobile = '13983183808' SELECT
													TOP 10 *
FROM
    base_customer_info
WHERE
    id IN (
    SELECT
    cust_id
    FROM
    base_user
    WHERE
    mobile = '13983183808'
  AND type = 'REL'
    ) SELECT
          TOP 10 *
      FROM
          base_customer_gps
      WHERE
              id IN (
              SELECT
                  cust_id
              FROM
                  base_user
              WHERE
                      mobile = '13983183808'
                AND type = 'REL'
          ) 22. "477409814" 发货单 - 转库记录清除 (
															轮胎流转状态恢复到入库状态
														) 注意：可通过SAP发货单号查询全量数据统计列表，导出为Excel后，将二维码复制出来进行操作 (1 ).清理出入库表trace_trans里面非入库的记录（硬删除） --delete from trace_trans where trans_id in(
SELECT
    trans_id
FROM
    trace_trans
WHERE
        qr_code IN (
                    'yKCrgDOSwwSxincTXFKfke',
                    'yqtqjdchlkNuBUIuZKGXWG',

        )
  AND trans_type <> 'in'
    )(2 ).将trace_trans表入库记录修改为 “未删除”（is_delete = '0' ） --update trace_trans set is_deleted='0' where trans_id in(
SELECT
    trans_id
FROM
    trace_trans
WHERE
        qr_code IN (
                    'yKCrgDOSwwSxincTXFKfke',
                    'yqtqjdchlkNuBUIuZKGXWG',

        )
  AND trans_type = 'in'
    ) 23.标签二维码重复清理（数据量太多，慎重操作） --delete from trace_lable_qrcode where id in (
SELECT
    id
FROM
    (
        SELECT
            row_number () OVER (
				partition BY intercept_qr_code
				ORDER BY
					created_time DESC
			) AS index_id ,*
        FROM
            trace_lable_qrcode WITH (nolock)
        WHERE
            is_deleted = 0
    ) tlq
WHERE
        tlq.index_id > 1
    ) 24.新增溯源升级提示 --update base_app set is_deleted='1'
--INSERT INTO [Traceability].[dbo].[base_app] ([last_version], [software_path], [grp], [platform], [tips], [release], [force], [created_time], [updated_time], [updated_by], [created_by], [is_deleted], [version], [created_version])
VALUES
    (
    '2.3.1',
    'https://download.winmdm.com/b2b/wicp/traceability/traceablity-2024-0425-1450-2.3.1.apk',
    'Android',
    'winretailsaler',
    '本次更新:【优化】优化用户体验  ',
    '1',
    '1',
    GETDATE(),
    NULL,
    '',
    'superQuan',
    '0',
    '0',
    ''
    ) ; 注意：插入一条新记录之前，一定要把上一条删除掉（is_deleted = '1' ） /**

update base_app set is_deleted='1'
INSERT INTO [Traceability].[dbo].[base_app] ([last_version], [software_path], [grp], [platform], [tips], [release], [force], [created_time], [updated_time], [updated_by], [created_by], [is_deleted], [version], [created_version])
VALUES ('2.2.2', 'https://download.winmdm.com/b2b/wicp/traceability/traceablity-2024-0425-1450-2.3.1.apk', 'Android', 'winretailsaler', '本次更新:【优化】优化用户体验  ', '1', '1', GETDATE(), NULL, N'', 'superQuan', '0', '0', '');

**/
	25.订单已取消，且未出库，服务商整单退货、逐条退货列表展示，可是点击提示“退单完成请勿重复操作 ! ” --INSERT INTO [Traceability].[dbo].[order_no_record] ([order_no], [created_time], [created_by], [is_deleted], [version], [updated_time], [updated_by], [order_status])
VALUES
	(
		'W2309220916362583576',
		'2023-09-21 15:18:25.797',
		'user202202170373a',
		'0',
		'0',
		NULL,
		NULL,
		'2'
	) ; 26.沈阳服务商 - 创建溯源服务商账号 (
		18802999697 云南广顺发供应链管理有限责任公司
	) --base_customer_info
	--133463:cust_code(SAP_CODE)
	--INSERT INTO [Traceability].[dbo].[base_customer_info] ([cust_code], [ext_code], [cust_type], [cust_name], [state], [created_time], [updated_time], [updated_by], [created_by], [is_deleted], [version], [parent_code], [rtm_plant], [rel_type])
VALUES
	(
		'133768',
		'133768',
		'SP',
		'宁夏浩睿驰商贸有限公司',
		'1',
		GETDATE(),
		GETDATE(),
		'user2020202020',
		'user2020202020',
		'0',
		'10',
		NULL,
		'A7DD',
		NULL
	) ; --base_user
	--INSERT INTO [Traceability].[dbo].[base_user] ([cust_id], [code], [name], [sex], [mobile], [email], [type], [status], [password], [last_login_time], [created_time], [updated_time], [updated_by], [created_by], [is_deleted], [version], [picture_url], [is_upload_logs])
VALUES
    (
        '11088',
        'user202312191927',
        '宁夏浩睿驰商贸有限公司',
        '1',
        '13995375541',
        NULL,
        'SP',
        '1',
        'goodyear1234567',
        NULL,
        GETDATE(),
        GETDATE(),
        NULL,
        'user2020202020',
        '0',
        '22',
        NULL,
        '0'
    ) ; --base_customer_gps
--INSERT INTO [Traceability].[dbo].[base_customer_gps] ([cust_id], [gps_lon], [gps_lat], [created_time], [updated_time], [updated_by], [created_by], [is_deleted], [version], [factory_name], [factory_address], [factory_type], [permission_type])
VALUES
    (
        '11088',
        '106.337639',
        '38.492423',
        GETDATE(),
        NULL,
        NULL,
        'user2020202020',
        '0',
        '2',
        '宁夏浩睿驰商贸有限公司',
        '宁夏银川市兴庆区大新镇新渠稍2队满春中干路北侧厂房',
        '1',
        '1'
    ) ; 27.查询订单出库 溯源处理后未同步RTM订单 SELECT
		*
	FROM
		rtm_order_master_data om
	WHERE
		order_no IN (
			'T2126616819343194569',
			'T2127148647797248888',
			'T3861470017138872731',
			'T3860800272785765109',
			'T3861036605334120927',
			'T3861365359567853135',
			'T2129779527970121193',
			'T2129532096039108182',
			'T3863271746960662929',
			'T2130196260604179156',
			'T2129664036255351482',
			'T2129592864079843991',
			'T2130654036824927369',
			'T2131104217199181298',
			'T3863612451921964632'
		)
	AND EXISTS (
		SELECT
			1
		FROM
			SPE_GY_TRACE_SYNC_TRACE_MASTER tm
		WHERE
			tm.rtmorder = om.order_no
		AND isupdate = 1
	) --修改对应标识，15-45分重新解析
	/**

update SPE_GY_TRACE_SYNC_TRACE_MASTER set ISUPDATE=0
WHERE RTMORDER IN(
'T2126616819343194569',
'T2127148647797248888',
'T3861470017138872731',
'T3860800272785765109',
'T3861036605334120927',
'T3861365359567853135',
'T2129779527970121193',
'T2129532096039108182',
'T3863271746960662929',
'T2130196260604179156',
'T2129664036255351482',
'T2129592864079843991',
'T2130654036824927369',
'T2131104217199181298',
'T3863612451921964632'
) AND ISUPDATE=1 and order_type=2

UPDATE trace_mdm_qr_code set is_deleted=1
where rtm_order in(
'T2126616819343194569',
'T2127148647797248888',
'T3861470017138872731',
'T3860800272785765109',
'T3861036605334120927',
'T3861365359567853135',
'T2129779527970121193',
'T2129532096039108182',
'T3863271746960662929',
'T2130196260604179156',
'T2129664036255351482',
'T2129592864079843991',
'T2130654036824927369',
'T2131104217199181298',
'T3863612451921964632'
) AND is_deleted=0 and order_type=2

UPDATE trace_trans set is_deleted=1
where order_no in(
'T2126616819343194569',
'T2127148647797248888',
'T3861470017138872731',
'T3860800272785765109',
'T3861036605334120927',
'T3861365359567853135',
'T2129779527970121193',
'T2129532096039108182',
'T3863271746960662929',
'T2130196260604179156',
'T2129664036255351482',
'T2129592864079843991',
'T2130654036824927369',
'T2131104217199181298',
'T3863612451921964632') AND is_deleted=0

*/
	28.外运同步出库报文未解析处理 --数据软删除处理
	--update trace_mdm_qr_code set is_deleted=1 where id in(
SELECT
    id
FROM
    trace_mdm_qr_code tr
WHERE
        tr.bead_barcode IN (
        SELECT
            BARCODE
        FROM
            SPE_GY_TRACE_SYNC_TRACE_MASTER
        WHERE
                isupdate = 0
          AND order_type = 2
          AND status = 'outbound'
          AND rtmorder IN ('287182247495')
    )
  AND tr.is_deleted = '0' --and tr.rtm_status is null and tr.rtm_order is null
    ) --数据恢复
--update trace_mdm_qr_code set is_deleted=0 where id in(
'3649365',
 '3659270'
) 29.订单在零售商APP "扫码进度" 扫超了 (
	一共20条，结果显示扫了30条
) --以下sql需要再RTM数据库执行
SELECT
    TOP 10 SCAN_NUM ,*
FROM
    CRM_WS_ORDER_SCAN
WHERE
        ORDER_NO = 'W2311191351302542183' SELECT
		SKU_TOTAL_QTY ,*
FROM
    CRM_WS_ORDER
WHERE
    ORDER_NO = 'W2311191351302542183' SELECT
                                          RTM_BILL_VBELN ,*
                                      FROM
                                          SPE_GY_SYNC_ORDER_TRACE
                                      WHERE
                                              RTM_PLATFORM_NUM = 'W2311191351302542183'
                                      ORDER BY
                                          CREATED DESC --update CRM_WS_ORDER_SCAN set SCAN_NUM=20 where ORDER_NO='W2311191351302542183'
                                          30.服务商门店迁移 (
				云南汇来工贸有限公司 所有门店都 迁移到 云南广顺发供应链管理有限责任公司
			) SELECT
                                                            *
              FROM
                                                            base_customer_info
              WHERE
                                                                parent_code = '102186' SELECT
					*
              FROM
                                                            base_customer_info
              WHERE
                                                            parent_code = '133768' --update base_customer_info set parent_code='133768' where parent_code='102186'
                                                            31.服务商入库提示：存在仓库未出库的条形码 (1 ).查询相关日志 获取具体是哪个条形码没有出库 cat - n business - microservice.0.log | grep "存在仓库未出库的条形码" - C 20 (2 ).根据gy_do_number和bead_barcode查询trace_trans表，看CDC仓库出库记录是否缺失（可同时查trace_mdm_qr_code表数据进行对比）(3) 将trace_trans表缺失的CDC仓库出库补上即可（有时间后只需要修改is_deleted = 0即可） SELECT
                                                                                                                                                                                                                                                                                                                                          TOP 10 *
                                                                                                                                                                                                                                                                                                                                      FROM
                                                                                                                                                                                                                                                                                                                                          trace_mdm_qr_code_hash
                                                                                                                                                                                                                                                                                                                                      WHERE
                                                                                                                                                                                                                                                                                                                                              qr_code = 'TFUxstFBukLjzMBLRsEYvR' 32.服务商出库，扫条码的时候提示条码不存在（ "服务器内部错误!" ） (1 ).查询日志，确定是哪个条形码 cat - n business - microservice.2.log | grep "W2312161153268653408" - C 10 (2 ).根据条形码查trace_mdm_qr_code表，查询sku_code(3 ).根据sku_code查trace_mdm_product，看对眼物料信息是否已维护（未维护则直接联系赵燕进行维护） 33.仓库出库（ "服务器内部错误!" ） (1 ).原因可能是仓库绑定加出库,
						二维码 / 条形码校验,
						二维码重复了 (trace_mdm_qr_code_hash) 34.外运同步的转库数据未被处理（之前被别的仓库操作过） (
							注：清理后 整点25或45分时会自动处理
						) --1.查询未处理数据
SELECT
    *
FROM
    SPE_GY_TRACE_SYNC_TRACE_MASTER
WHERE
        SHIPNUMBER3PL = 'WA23C270090'
  AND ISUPDATE = '0' --2.刪除之前仓库操作的条码二维码绑定数据(trace_mdm_qr_code)
SELECT
    *
FROM
    trace_mdm_qr_code
WHERE
        bead_barcode IN (
        SELECT
            BARCODE
        FROM
            SPE_GY_TRACE_SYNC_TRACE_MASTER
        WHERE
                SHIPNUMBER3PL = 'WA23C270090'
          AND ISUPDATE = '0'
    )
  AND is_deleted = '0' --and sp_name='广州RDC'
--update trace_mdm_qr_code set is_deleted = '1',updated_time=GETDATE() where ID in(
SELECT
    ID
FROM
    trace_mdm_qr_code
WHERE
        bead_barcode IN (
        SELECT
            BARCODE
        FROM
            SPE_GY_TRACE_SYNC_TRACE_MASTER
        WHERE
                SHIPNUMBER3PL = 'WA23C270090'
          AND ISUPDATE = '0'
    )
  AND is_deleted = '0'
    ) --3.删除之前仓库操作的转库数据(trace_trans)
SELECT
    *
FROM
    trace_trans
WHERE
        bead_barcode IN (
        SELECT
            BARCODE
        FROM
            SPE_GY_TRACE_SYNC_TRACE_MASTER
        WHERE
                SHIPNUMBER3PL = 'WA23C270090'
          AND ISUPDATE = '0'
    )
  AND is_deleted = '0'
  AND cust_type = 'SP' --update trace_trans set is_deleted = '1',updated_time=GETDATE() where trans_id in(
SELECT
    trans_id
FROM
    trace_trans
WHERE
        bead_barcode IN (
        SELECT
            BARCODE
        FROM
            SPE_GY_TRACE_SYNC_TRACE_MASTER
        WHERE
                SHIPNUMBER3PL = 'WA23C270090'
          AND ISUPDATE = '0'
    )
  AND is_deleted = '0'
  AND cust_type = 'SP'
    ) 35.仓库入库，输入发货单号后，提示如下：您扫描的发货单号不存在,
 请核对 ! --1.日志查询(/api/traceability/qrCode/getDnCodeList)
cat - n business - microservice.3.log | grep "您扫描的发货单号不存在,请核对" --2.组装sql 数据查询
SELECT
    t.sku_code,
    COUNT (*) AS skuNum,
    MAX (tp.PROD_NAME) AS skuName
FROM
    trace_mdm_qr_code t
        LEFT JOIN trace_mdm_product tp ON t.sku_code = tp.EXT_CODE
WHERE
        t.is_deleted = 0
  AND t.grouping_qr_code = 'WA23C287011'
GROUP BY
    t.sku_code 36.溯源 开通仓库权限 凌伟 18221262702 SELECT
    TOP 100 *
FROM
    base_customer_info
WHERE
    cust_type = 'CDC'
ORDER BY
    id DESC SELECT
                TOP 100 *
            FROM
                base_user
            WHERE
                    type = 'CDC'
              AND cust_id = '11091'
            ORDER BY
                id DESC SELECT
				TOP 100 *
            FROM
                base_customer_gps
            WHERE
                cust_id = '1531'
            ORDER BY
                id DESC --INSERT INTO base_customer_info ([cust_code], [ext_code], [cust_type], [cust_name], [state], [created_time], [updated_time], [updated_by], [created_by], [is_deleted], [version], [parent_code], [rtm_plant], [rel_type])
            VALUES
                (
                'A7MA',
                'A7MA',
                'CDC',
                '凌伟',
                '1',
                GETDATE(),
                NULL,
                NULL,
                'user2020202020',
                '0',
                '0',
                NULL,
                'A7MA,A7MB',
                NULL
                ) ; --INSERT INTO base_user ([cust_id], [code], [name], [sex], [mobile], [email], [type], [status], [password], [last_login_time], [created_time], [updated_time], [updated_by], [created_by], [is_deleted], [version], [picture_url], [is_upload_logs])
VALUES
    (
        '11091',
        'user202406130959',
        '凌伟',
        '1',
        '18221262702',
        NULL,
        'CDC',
        '1',
        'goodyear1234567',
        NULL,
        GETDATE(),
        NULL,
        NULL,
        NULL,
        '0',
        '1',
        NULL,
        '0'
    ) ; --INSERT INTO base_customer_gps ([cust_id], [gps_lon], [gps_lat], [created_time], [updated_time], [updated_by], [created_by], [is_deleted], [version], [factory_name], [factory_address], [factory_type], [permission_type])
VALUES
    (
        '11091',
        '116.832667',
        '36.817991',
        GETDATE(),
        NULL,
        NULL,
        NULL,
        '0',
        '0',
        '山东仓',
        '山东省德州市齐河县海易现代智能物流产业园',
        '1',
        '1'
    ) ; 37.查询手机号重复服务商信息 SELECT
					mobile,
					name,
					type ,*
				FROM
					base_user
				WHERE
					mobile IN (
						SELECT
							mobile
						FROM
							base_user
						WHERE
							is_deleted = 0
						GROUP BY
							mobile
						HAVING
							COUNT (mobile) > 1
					)
				AND type = 'SP' 38.查询门店轮胎生产日期 SELECT
                                                          tr.sap_custno,
                                                          tr.cust_name,
                                                          tr.bead_barcode,
                                                          tr.sku_code,
                                                          tr.created_time,
                                                          tm.production_week
                                              FROM
                                                          trace_trans tr
                                                              INNER JOIN trace_prod_material tm ON tm.tire_serial_no = tr.bead_barcode
                                              WHERE
                                                              tr.trans_type = 'out'
                                                AND tr.cust_type = 'REL'
                                                AND tr.sap_custno IN (
                                                                      '78005821',
                                                                      '78005822',
                                                                      '78005823',
                                                                      '78005824',
                                                                      '78005825',
                                                                      '78005826',
                                                                      '78005827',
                                                                      '78005828',
                                                                      '78005829',
                                                                      '78005830'
                                                  ) SELECT
					*
                                              FROM
                                                          trace_mdm_qr_code
                                              WHERE
                                                          gy_do_number = '477451385'
                                                AND source = 'cdc_rdc_link'
                                                AND is_deleted = '1' 39.删除重复的物流主数据（删除旧的） SELECT
                                                                                             *
                                                                                         FROM
                                                                                             (
                                                                                                 SELECT
                                                                                                     row_number () OVER (
								partition BY prod_code
								ORDER BY
									created_time DESC
							) AS index_id ,*
                                                                                                 FROM
                                                                                                     trace_mdm_product
                                                                                             ) tp
                                                                                         WHERE
                                                                                                 tp.index_id > 1 SELECT
						TOP 100 *
                                                                                         FROM
                                                                                             trace_mdm_product
                                                                                         WHERE
                                                                                             prod_code = '574807' --delete from trace_mdm_product where prod_id in(
SELECT
    prod_id
FROM
    (
        SELECT
            row_number () OVER (
										partition BY prod_code
										ORDER BY
											created_time DESC
									) AS index_id ,*
        FROM
            trace_mdm_product
    ) tp
WHERE
        tp.index_id > 1
    ) 40.删除转库单，回到上一步入库状态 --1.入库记录恢复
SELECT
    *
FROM
    trace_trans
WHERE
        trans_type = 'in'
  AND is_deleted = '1'
  AND qr_code IN (
    SELECT
        qr_code
    FROM
        trace_trans
    WHERE
            gy_do_number = '477459191'
      AND trans_type = 'spout'
      AND is_deleted = '0'
) --update trace_trans set is_deleted='0' where trans_id in(
SELECT
    trans_id
FROM
    trace_trans
WHERE
        trans_type = 'in'
  AND is_deleted = '1'
  AND qr_code IN (
    SELECT
        qr_code
    FROM
        trace_trans
    WHERE
            gy_do_number = '477459191'
      AND trans_type = 'spout'
      AND is_deleted = '0'
)
    ) --2.硬删除转库单
SELECT
    *
FROM
    trace_trans
WHERE
        gy_do_number = '477459191'
  AND trans_type = 'spout'
  AND is_deleted = 0 SELECT
	*
FROM
    trace_mdm_qr_code
WHERE
    gy_do_number = '477459191' --delete from  trace_trans where  gy_do_number='477459191' and trans_type='spout' and is_deleted=0
--update spout_trace_trans set is_deleted=1 where gy_do_number='477459191' and is_deleted=0
--服务商入库调整
SELECT
    *
FROM
    trace_mdm_qr_code
WHERE
        gy_do_number = '477464313' SELECT
			*
FROM
    trace_trans
WHERE
    gy_do_number = '477464313' --update trace_mdm_qr_code set sp_code='127372',sp_name='湖北天欣源商贸有限公司' where gy_do_number='477464313'
--重试置灰
SELECT
    *
FROM
    trace_order_out_push_log
WHERE
        1 = 1
  AND success_flag != '1'
ORDER BY
    id DESC SELECT
                order_no
            FROM
                trace_order_out_push_log WITH (nolock)
            WHERE
                trans_type = 'out'
              AND (
                success_flag = '0'
               OR (
                success_flag = '2'
              AND code = '3000'
                )
                )
            ORDER BY
                created DESC --update trace_order_out_push_log set success_flag=1 where code='3003'
SELECT
    *
FROM
    trace_order_out_push_log_20240930 --外运上传数据清理
--select * into SPE_GY_TRACE_SYNC_TRACE_MASTER_20241015_1 from SPE_GY_TRACE_SYNC_TRACE_MASTER where SHIPNUMBER3PL  = 'WA249198040'
--select * into trace_mdm_qr_code_20241015_1 from trace_mdm_qr_code where bead_barcode in(
SELECT
    BARCODE
FROM
    SPE_GY_TRACE_SYNC_TRACE_MASTER
WHERE
        SHIPNUMBER3PL = 'WA249198040'
    ) --select * into trace_trans_20241015_1  from trace_trans where bead_barcode in(
SELECT
    BARCODE
FROM
    SPE_GY_TRACE_SYNC_TRACE_MASTER
WHERE
        SHIPNUMBER3PL = 'WA249198040'
    ) --delete from SPE_GY_TRACE_SYNC_TRACE_MASTER where SHIPNUMBER3PL  = 'WA249198040'
--delete from trace_mdm_qr_code where bead_barcode in(
SELECT
    BARCODE
FROM
    SPE_GY_TRACE_SYNC_TRACE_MASTER
WHERE
        SHIPNUMBER3PL = 'WA249198040'
    ) --delete  from trace_trans where bead_barcode in(
SELECT
    BARCODE
FROM
    SPE_GY_TRACE_SYNC_TRACE_MASTER
WHERE
        SHIPNUMBER3PL = 'WA249198040'
    ) --1.新建临时表
--CREATE TABLE trace_rcode_temp(
ID NUMERIC (20) NOT NULL,
 --ID
SKU_CODE NVARCHAR (20) NULL,
 --物料代码
SKU_NAME NVARCHAR (120) NULL,
 --物料名称
QR_CODE NVARCHAR (120) NULL,
 --二维码
LONG_QR_CODE NVARCHAR (300) NULL --网址二维码
) SELECT
          *
  FROM
          trace_rcode_temp --2.数据清理
--delete from trace_rcode_temp
SELECT
    *
FROM
    trace_rcode_temp --3.数据插入
--insert into trace_rcode_temp (ID,SKU_CODE,SKU_NAME,QR_CODE) values('1','595948','255/45R19 104V ELECTRICDRIVE T0 XL SCT','qAApoWPHjkogbiYPHEHrxf'
SELECT
    *
FROM
    trace_rcode_temp
ORDER BY
    id ASC SELECT
				TOP 100 *
FROM
    trace_lable_qrcode --4.更新二维码长链接
    --UPDATE tt set tt.LONG_QR_CODE=tq.qr_code
FROM
    trace_rcode_temp tt WITH (nolock)
    INNER JOIN trace_lable_qrcode tq WITH (nolock) ON tt.QR_CODE = tq.intercept_qr_code --5.数据抽查
SELECT
    TOP 100 *
FROM
    trace_lable_qrcode
WHERE
        intercept_qr_code IN (
                              'bVpAphqNknvaDbpXvYyXhG',
                              'XCFMfdnQZbknpZYqlnErou',
                              'cIsJghrvhzQXXCZukwFnDu'
        ) --6.导出数据
SELECT
    TOP 100 *
FROM
    trace_lable_qrcode
ORDER BY
    id ASC = "insert into trace_rcode_temp (ID,SKU_CODE,SKU_NAME,QR_CODE) values('" && "','" && "','" && "','" && "')" = "INSERT INTO trace_prod_material_oevsrp ([created_time], [created_by], [updated_time], [updated_by], [is_deleted], [version], [bt], [dpic], [sap_oe_code], [rp_code]) VALUES (GETDATE(), 'user2020202020', NULL, NULL, '0', '0', '" && "', '" && "', '" && "', '" && "')"