
--SELECT top 10 * from trace_mdm_qr_code
-- SELECT top 100 * from trace_trans

--1335
SELECT  * from trace_mdm_qr_code where grouping_qr_code='WA234250006'

SELECT  * from trace_mdm_qr_code where grouping_qr_code='WA234250006' and sap_material_number='584907' --WA23420016

SELECT  * from trace_trans where gy_do_number='WA23425006'


update trace_mdm_qr_code set is_deleted=1 where grouping_qr_code='WA234250006' and sap_material_number='584907'


SELECT  * from trace_mdm_qr_code where grouping_qr_code='WA234220016'
-- 查询中外运服务商入库信息
SELECT
	t.sku_code,
	COUNT (*) AS skuNum,
	MAX (tp.PROD_NAME) AS skuName
FROM
	trace_mdm_qr_code t
LEFT JOIN trace_mdm_product tp ON t.sku_code = tp.EXT_CODE
WHERE
	t.is_deleted = 0
AND t.grouping_qr_code = 'WA234250006'
GROUP BY
	t.sku_code



select * from trace_mdm_product where EXT_CODE is null  -- = '584907'

update trace_mdm_product set EXT_CODE = PROD_CODE where EXT_CODE is null







SELECT  * FROM [dbo].[SPE_GY_TRACE_SYNC_TRACE_MASTER] WHERE SHIPNUMBER3PL = 'WA233110061' --    RTMORDER is not null


SELECT  rp_code FROM [dbo].[trace_prod_material_oevsrp] WHERE [rp_code] in( '518080', '529448', '543197', '532403', '543209', '547603', '533287', '533334', '544415', '545855', '588452', '588452', '575965', '545186', '576019', '580907', '549514', '576240',
 '545857', '544448', '578599', '578631', '577113', '547127', '530694', '543091', '543114', '529864', '541378', '537807', '537807', '531397', '537712', '537712', '577505', '577505',
 '528328', '528328', '545201', '545201', '577457', '577457', '582362', '582362', '579069', '579069', '579084', '579084', '543205', '543205', '543205', '530715', '530715', '530825',
 '530825', '543216', '543216', '530689', '530689', '542982', '542982', '546971', '546971', '531425', '531425', '538150', '540615', '540615', '540615', '540615', '546124', '546124',
 '544676', '544676', '582182', '582182', '582972', '582972', '528772', '543179', '543179', '542249', '542249', '542249', '580336', '580336', '580336', '574603', '528074', '531355',
 '531355', '534173', '534173', '527289', '527289', '543019', '543019', '529808', '529808', '543436', '543436', '544693', '544693', '542122', '542122', '533053', '533053', '542959',
 '542959', '532140', '532140', '542958', '542958', '531104', '531104', '543101', '543101', '543016', '531476', '531476', '545887', '548371', '540641', '580762', '580762', '534447',
 '534447', '539738', '539738', '526030', '526030', '526029', '526029', '531203', '531203', '539454', '546521', '546357', '546357', '546357', '546357', '546325', '546325', '546325',
 '546325', '579091', '547403', '533313', '583081', '583083', '533121', '543203', '543207', '543436', '544693', '546190', '543127', '543127', '545878', '577111', '541821', '541819',
 '545816', '545818', '545814', '580293', '549764', '580295', '545712', '534177', '534177', '542990', '542990', '542990', '548207', '548207', '549925', '549925', '582087', '582087',
 '543480', '546379', '576355', '543834', '546463', '546355', '549614', '539494', '539494', '544948', '544948', '539498', '541474', '541474', '543344', '535789', '535791', '535973',
 '535975', '543193', '576053', '579320', '543181', '576055', '579284', '546894', '578740', '578869', '578802', '548950', '579031', '579021', '543142', '543142', '531605', '545440',
 '541457', '547405', '540560', '547140', '547140', '574613', '574613', '575963', '575963', '548028', '548028', '548089', '547255', '547255', '576109', '547449', '548221', '548221',
 '584899', '581572', '581572', '543430', '543432', '578933', '531015', '531015', '548367', '548369', '549558', '576105', '547587', '544554', '544554', '544554', '544554', '544864',
 '544864', '544864', '544864', '574327', '575903', '546971', '541680', '577066', '574125', '580253', '548416', '548271', '576996', '576059', '584173', '584171', '584359', '584358',
 '577228', '577400', '577337', '577335', '584246', '584321', '584351', '584353', '584324', '584370', '584307', '584475', '584385', '584643', '548239', '548414', '577104', '577190',
 '583568', '583567', '583840', '583569', '583026', '583070', '580497', '578771', '584383', '584382', '584400', '584248', '584165', '584163', '584225', '584223', '576217', '578181',
 '544417', '577237', '575972', '574198', '574198', '574123', '580494', '580494', '575953', '575953', '548984', '578798', '579101', '533270', '529010', '529010', '531743', '531743',
 '531743', '529028', '529028', '504698', '504698', '518053', '528775', '530670', '536926', '536928', '549797', '549797', '576057', '576149', '525796', '522942', '523519', '525904',
 '566000', '517272', '526027', '526027', '526653', '526653', '530195', '529200', '529200', '529200', '541216', '541216', '578842', '577516', '584389', '547456', '582800', '574351',
 '574351', '578568', '539153', '532858', '539131', '533119', '533119', '581746', '577505', '577505', '543014', '543014', '578714', '578773', '578791', '578717', '577068', '578563',
 '578719', '584903', '584905', '584901', '584909', '584907', '584913', '584911', '586294', '586294', '587138', '587138', '577228', '583644', '583661', '580570', '580570', '587024',
 '587024', '587054', '587054', '587093', '587205', '576240', '576240', '583004', '583004', '583004', '583004', '544554', '544554', '544554', '544554', '583066', '583053', '584756',
 '585001', '585941', '585192', '584426', '584460', '585013', '585158', '577400', '583690', '583653', '584993', '585011', '586187', '545438', '531487', '580960', '582905', '582905',
 '587712', '587712', '580261', '580263', '577350', '586350', '580961', '587105', '587105', '587163', '587163', '577457', '577457', '583835', '583835', '582564', '582564', '531476',
 '531476', '583696', '583696', '587769', '586239', '587233', '586931', '586934', '587675', '587676', '587206', '587235', '583014', '583016', '587225', '587225', '587245', '587245',
 '586329', '583028', '586761', '531355', '531355', '594258', '586916', '588494', '588368', '588361', '593996', '594180', '594370', '588715', '588715', '588672', '588672', '588524',
 '588524', '588674', '588704', '588536', '588536', '593769', '593769', '593791', '591834', '591834', '593746', '593766', '593766', '592095', '592095', '593763', '593763', '588513',
 '588529', '588529', '588185', '588226', '588316', '588441', '588443', '588508', '588520', '588554', '588556', '588469', '588492', '588497', '588499', '588515', '587701', '576059',
 '578771', '548271', '548414', '577190', '588710', '588653', '592188', '593110', '588724', '588731', '588890', '588892', '588558', '588655', '588662', '594372', '587854', '588352',
 '588352', '593975', '593889', '593991', '588646', '594190', '594257', '594077', '588821', '579023', '584909', '584908', '584907'
)  order by rp_code

--更新二维码标签信息信息

SELECT  * FROM [dbo].[trace_lable_qrcode] WHERE [lable_code] = '594258 dj'


update trace_lable_qrcode set lable_code = '2177862' where lable_code = '594258 dj'

SELECT  * FROM [dbo].[trace_lable_qrcode] WHERE [lable_code] = '2177953'

SELECT  * FROM [dbo].[trace_lable_qrcode] WHERE [lable_code] = '595745dj'

update trace_lable_qrcode set lable_code = '2177953' where lable_code = '595745dj'



SELECT   * FROM [dbo].[SPE_GY_TRACE_SYNC_TRACE_MASTER] WHERE [RTMORDER] in(
'L2303211048503392945', 'L2303211050105035791', 'L2303231612069935934', 'L2304061312517836573', 'L2304061327140832817',
 'L2304071315070743602', 'L2304111328390435239', 'L2304111329058618413', 'L2304111343166158162', 'L2304111416170299265',
 'L2304201537557156320', 'L2303311651060987540', 'L2304171426438576435', 'L2303291120477825031',
 'L2304160956268601756', 'L2304171626301936420', 'L2304191325499751650', 'L2304211225264854570', 'L2304211225264854570'
) AND [ISUPDATE] = '0'


SELECT TOP 1000  * FROM [dbo].[trace_mdm_qr_code] WHERE [rtm_order] = 'L2304171426438576435' AND [is_deleted] LIKE '%0%' AND [order_type] LIKE '%0%'

update trace_mdm_qr_code set [timestamp] ='20230418102258' WHERE [rtm_order] = 'L2304171426438576435' AND [is_deleted] LIKE '%0%' AND [source] LIKE '%cdc_rdc_link%'


SELECT TOP 1000  * FROM [dbo].[trace_mdm_qr_code] WHERE [rtm_order] = 'L2304171426438576435' AND [is_deleted] LIKE '%0%' AND [source] LIKE '%cdc_rdc_link%'



SELECT bead_barcode FROM [dbo].[trace_mdm_qr_code] WHERE [rtm_order] = 'L2303291120477825031' AND [is_deleted] LIKE '%0%' GROUP BY bead_barcode

SELECT lable_code FROM [dbo].[trace_lable_qrcode] WHERE [lable_code] = '589363' --group by lable_code

update trace_lable_qrcode  set lable_code = '2157664' WHERE lable_code = '589363'



SELECT bead_barcode FROM [dbo].[trace_trans] WHERE [trans_type] = 'out' AND [gy_do_number] = '477390365' group by bead_barcode

SELECT * FROM [dbo].[trace_trans] WHERE [trans_type] = 'out' AND [gy_do_number] = '477390365'  and bead_barcode not in (
	SELECT bead_barcode FROM [dbo].[trace_mdm_qr_code] WHERE [gy_do_number] = '477390365'
)

INSERT INTO [Traceability].[dbo].[trace_lable_pattern] ( [created_time], [updated_time], [updated_by], [created_by], [is_deleted], [version],
 [lable_code], [pattern_english_name], [pattern_chinese_name], [pattern_describe], [pattern_fasture],
 [pattern_sct], [pattern_prod_standards], [pattern_size], [origin], [tire_sap_code])
VALUES ( '2023-05-29 05:54:49.447', NULL, NULL, NULL, '0', '0', '218875', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '596022');


SELECT * FROM [dbo].[trace_mdm_qr_code] WHERE [order_type] LIKE '%0%' AND [gy_do_number] LIKE '%470822862%'

SELECT id FROM [dbo].[trace_mdm_qr_code] WHERE [order_type] LIKE '%0%' AND [gy_do_number] LIKE '%470822861%'

update [dbo].[trace_mdm_qr_code] set [timestamp] = '1683700172244' , source = 'warehouse_link' ,[order_type] = '1'
 WHERE [id] in(
	SELECT id FROM [dbo].[trace_mdm_qr_code] WHERE [order_type] LIKE '%0%' AND [gy_do_number] LIKE '%470822861%'
)

-- 添加索引信息
exec sp_helpindex trace_trans

exec sp_helpindex trace_mdm_qr_code

select * from trace_trans

select * from trace_mdm_qr_code

create index GYDONUMBERASC on trace_trans(gy_do_number)

create index GYDONUMBERASC on trace_mdm_qr_code(gy_do_number)



SELECT   bead_barcode FROM [dbo].[trace_trans]
 WHERE [trans_type] = 'spout' AND [gy_do_number] = '477391375' AND [is_deleted] = '0' ORDER BY [trans_id] DESC

select * from trace_trans where is_deleted = '0' and trans_type = 'in' and cust_name  = '重庆嘉彬商贸有限公司'  and    bead_barcode in (
	SELECT   bead_barcode FROM [dbo].[trace_trans]
 WHERE [trans_type] = 'spout' AND [gy_do_number] = '477391375' AND [is_deleted] = '0'
)

update trace_trans set is_deleted = '0' where is_deleted = '1' and trans_type = 'in' and cust_name  = '重庆嘉彬商贸有限公司'  and    bead_barcode in (
	SELECT   bead_barcode FROM [dbo].[trace_trans]
 WHERE [trans_type] = 'spout' AND [gy_do_number] = '477391375' AND [is_deleted] = '0'
)


SELECT   bead_barcode FROM [dbo].[trace_trans]
 WHERE [trans_type] = 'spout' AND [gy_do_number] = '477391375' AND [is_deleted] = '1'

update trace_trans set is_deleted = '1'   WHERE [trans_type] = 'spout' AND [gy_do_number] = '477391375' AND [is_deleted] = '0'


SELECT  * FROM [dbo].[trace_mdm_qr_code] WHERE [grouping_qr_code] = 'WA235110098' and is_deleted= '0' and  bead_barcode in
(
	'2327555836', '2327555833', '2327556305', '2327556302', '2327556283', '2327556277', '2327556276', '2327556274', '2327556233', '2327556221', '2327556217', '2327556216', '2327556213', '2327556189', '2327556177', '2327556174',
'2327557364', '2327557362', '2327557361', '2327557360', '2327557358', '2327557796', '2327557778', '2327557777', '2327557776', '2327555513', '2327555892', '2327555428', '2327555882', '2327555880', '2327555864', '2327555860',
'2327555808', '2327555804', '2327555803', '2327555800', '2327555799', '2327555326', '2327555322', '2327607443', '2327606910', '2327607220', '2327607683', '2327607681', '2327607677', '2327607214', '2327607213', '2327607212',
'2327607209', '2327607207', '2327555675', '2327555668', '2327555650', '2327555649', '2327555638', '2327555634', '2327555610', '2327555511', '2327555494', '2327555905', '2327555904', '2327555901', '2327555898', '2327555895',
'2327607532', '2327607531', '2327607530', '2327607529', '2327607528', '2327607527', '2327607522', '2327607521', '2327607440', '2327607439', '2327607438', '2329100092', '2329116049', '2329115093', '2329115092', '2329115091',
'2329115075', '2329321788', '2329321780', '2329321774', '2329321758', '2329321757', '2329321955', '2329116004', '2329115989', '2329115944', '2329115687', '2329116047', '2329100315', '2329100294', '2329116551', '2329116544',
'2329116543', '2329116519', '2329100590', '2329100526', '2329116608', '2329116570', '2329116558', '2329116547', '2329116546', '2329116523', '2329116522', '2329100545', '2329100525', '2329100760', '2329100734', '2329100721',
'2329116526', '2329116293', '2329100582', '2329100538', '2329100537', '2329100531', '2329100726', '2329100725', '2329100710', '2329100708', '2329100698', '2329100697', '2329100648', '2329060980', '2329060977', '2329060974',
'2329060998', '2326316038', '2329127759', '2329127754', '2329127709', '2329253960', '2329127705', '2329253957', '2329127662', '2329127522', '2329127842', '2329127824', '2329127795', '2329127777', '2329127760', '2326316052',
'2326316048', '2326316028', '2326316071', '2326316022', '2326316065', '2326316064', '2327361489', '2327361488', '2327361490', '2327361479', '2327361476', '2327361474', '2327769066', '2327557296', '2327557741', '2327557740',
'2327557720', '2327557719', '2327557703', '2327557702', '2327557682', '2327557681', '2327557680', '2327557678', '2327557674', '2327557672', '2327557671', '2327557669', '2327557668', '2327557667', '2327557665', '2327557659',
'2327557654', '2327557473', '2327557401', '2327557353', '2327557352', '2327557350', '2327607665', '2327607658', '2327607656', '2327607655', '2327607654', '2327607651', '2327607208', '2327607206', '2327607205', '2327607204',
'2327607211', '2327607657', '2327607653', '2327607652', '2327607625', '2327607624', '2327607623', '2327607619', '2327607618', '2327607616', '2327607568', '2327607556', '2327607542', '2327555420', '2327555419', '2327607436',
'2327606353', '2327607251', '2327607242', '2327607225', '2327607240', '2327607226', '2327607696', '2327607694', '2327607690', '2327607689', '2327607686', '2327607682', '2327607680', '2327555589', '2327555588', '2327555587',
'2327555572', '2327555570', '2327555565', '2327555894', '2327555890', '2327555889', '2327555886', '2327555884', '2329100524', '2329100523', '2329100741', '2329100740', '2329100739', '2329100723', '2329100722', '2329100718',
'2329115140', '2329115139', '2329115137', '2329115131', '2329115130', '2329115126', '2329100288', '2329100284', '2329100280', '2329100274', '2329100270', '2329100265', '2329100260', '2329100259', '2329100253', '2329100246',
'2329100241', '2329100635', '2329116509', '2329116501', '2329116500', '2329116484', '2329116483', '2329116473', '2329116472', '2329116470', '2329116466', '2329116437', '2329116432', '2329116431', '2329116398', '2329116396',
'2326316063', '2326316062', '2326316024', '2326316023', '2326316020', '2326316165', '2326316161', '2326316160', '2326316158', '2326316122', '2329068571', '2329068566', '2329068564', '2329068558', '2329068553', '2329068550',
'2329068548', '2326694436', '2326694435', '2326694434', '2326694426', '2326694422', '2326694418', '2326694411', '2326694407', '2327361396', '2327361346', '2327361486', '2327361338', '2327361337', '2327361333', '2327361332',
'2327361865', '2327361860', '2327361859', '2327361817', '2327361520', '2327361513', '2328650464', '2328650712', '2328650419', '2328650614', '2327361500', '2327361499', '2327361487', '2327361477', '2327361473', '2327361862',
'2327361496', '2327361491', '2327557347', '2327557342', '2327557305', '2327557301', '2327557299', '2327557284', '2327557283', '2327557257', '2327557043', '2327557024', '2327557469', '2327557461', '2327557459', '2327557457',
'2327557429', '2327557423', '2327557349', '2327556731', '2318965891', '2327557023', '2327557428', '2327557478', '2327557455', '2327557553', '2327557539', '2327555417', '2327555416', '2327555415', '2327555413', '2327555399',
'2327555398', '2327555397', '2327555396', '2327555393', '2327555382', '2327555379', '2327555376', '2327555375', '2327555374', '2327555373', '2327555599', '2327555598', '2327555578', '2327555546', '2327555797', '2327555772',
'2327555758', '2327555757', '2327555756', '2327555755', '2327555883', '2327555866', '2327555865', '2327555859', '2327555784', '2327555783', '2327555782', '2327555781', '2327555779', '2327555778', '2327555776', '2327555775',
'2327555759', '2327555683', '2327555624', '2327555609', '2327555985', '2327555979', '2327555958', '2327555956', '2327555955', '2327555935', '2327555916', '2327555902', '2327555893', '2329100239', '2329100235', '2329100282',
'2329144411', '2329115124', '2329115120', '2329115096', '2329100271', '2329100268', '2329100263', '2329100258', '2329100257', '2329100251', '2329100249', '2329100247', '2329100240', '2329100223', '2329100220', '2329100207',
'2329100205', '2329100195', '2329100113', '2329115148', '2329115147', '2329116129', '2326694404', '2326694267', '2326694401', '2326694522', '2326694515', '2326694514', '2326694513', '2326694511', '2326694510', '2326694506',
'2326694503', '2326694495', '2326694494', '2326694323', '2326694491', '2326694489', '2326694488', '2326694273', '2326694566', '2326694397', '2326694387', '2326694384', '2326639392', '2326639350', '2327222808', '2327361342',
'2327361341', '2327361339', '2327361861', '2327361857', '2327361522', '2327361509', '2328650531', '2328650530', '2328650583', '2328650454', '2327361263', '2327361262', '2327361061', '2327360981', '2327361200', '2327361199',
'2327361198', '2327361196', '2327361195', '2327361193', '2327361192', '2327361191', '2327361034', '2327361425', '2327557529', '2327557526', '2327557053', '2327557050', '2327557048', '2327557521', '2327557518', '2327557476',
'2327557426', '2327557369', '2327557368', '2327557291', '2327557286', '2327557233', '2327557193', '2327557571', '2327557560', '2327557558', '2327557557', '2327557556', '2327557453', '2327557452', '2327557450', '2327557377',
'2327557376', '2327555752', '2327555751', '2327555749'

)

update trace_mdm_qr_code set is_deleted = '0'  WHERE [grouping_qr_code] = 'WA235110098' and is_deleted= '1'

update trace_mdm_qr_code set is_deleted = '0'  WHERE [grouping_qr_code] = 'WA235110098' and is_deleted= '1' and  bead_barcode in
(
	'2327555836', '2327555833', '2327556305', '2327556302', '2327556283', '2327556277', '2327556276', '2327556274', '2327556233', '2327556221', '2327556217', '2327556216', '2327556213', '2327556189', '2327556177', '2327556174',
'2327557364', '2327557362', '2327557361', '2327557360', '2327557358', '2327557796', '2327557778', '2327557777', '2327557776', '2327555513', '2327555892', '2327555428', '2327555882', '2327555880', '2327555864', '2327555860',
'2327555808', '2327555804', '2327555803', '2327555800', '2327555799', '2327555326', '2327555322', '2327607443', '2327606910', '2327607220', '2327607683', '2327607681', '2327607677', '2327607214', '2327607213', '2327607212',
'2327607209', '2327607207', '2327555675', '2327555668', '2327555650', '2327555649', '2327555638', '2327555634', '2327555610', '2327555511', '2327555494', '2327555905', '2327555904', '2327555901', '2327555898', '2327555895',
'2327607532', '2327607531', '2327607530', '2327607529', '2327607528', '2327607527', '2327607522', '2327607521', '2327607440', '2327607439', '2327607438', '2329100092', '2329116049', '2329115093', '2329115092', '2329115091',
'2329115075', '2329321788', '2329321780', '2329321774', '2329321758', '2329321757', '2329321955', '2329116004', '2329115989', '2329115944', '2329115687', '2329116047', '2329100315', '2329100294', '2329116551', '2329116544',
'2329116543', '2329116519', '2329100590', '2329100526', '2329116608', '2329116570', '2329116558', '2329116547', '2329116546', '2329116523', '2329116522', '2329100545', '2329100525', '2329100760', '2329100734', '2329100721',
'2329116526', '2329116293', '2329100582', '2329100538', '2329100537', '2329100531', '2329100726', '2329100725', '2329100710', '2329100708', '2329100698', '2329100697', '2329100648', '2329060980', '2329060977', '2329060974',
'2329060998', '2326316038', '2329127759', '2329127754', '2329127709', '2329253960', '2329127705', '2329253957', '2329127662', '2329127522', '2329127842', '2329127824', '2329127795', '2329127777', '2329127760', '2326316052',
'2326316048', '2326316028', '2326316071', '2326316022', '2326316065', '2326316064', '2327361489', '2327361488', '2327361490', '2327361479', '2327361476', '2327361474', '2327769066', '2327557296', '2327557741', '2327557740',
'2327557720', '2327557719', '2327557703', '2327557702', '2327557682', '2327557681', '2327557680', '2327557678', '2327557674', '2327557672', '2327557671', '2327557669', '2327557668', '2327557667', '2327557665', '2327557659',
'2327557654', '2327557473', '2327557401', '2327557353', '2327557352', '2327557350', '2327607665', '2327607658', '2327607656', '2327607655', '2327607654', '2327607651', '2327607208', '2327607206', '2327607205', '2327607204',
'2327607211', '2327607657', '2327607653', '2327607652', '2327607625', '2327607624', '2327607623', '2327607619', '2327607618', '2327607616', '2327607568', '2327607556', '2327607542', '2327555420', '2327555419', '2327607436',
'2327606353', '2327607251', '2327607242', '2327607225', '2327607240', '2327607226', '2327607696', '2327607694', '2327607690', '2327607689', '2327607686', '2327607682', '2327607680', '2327555589', '2327555588', '2327555587',
'2327555572', '2327555570', '2327555565', '2327555894', '2327555890', '2327555889', '2327555886', '2327555884', '2329100524', '2329100523', '2329100741', '2329100740', '2329100739', '2329100723', '2329100722', '2329100718',
'2329115140', '2329115139', '2329115137', '2329115131', '2329115130', '2329115126', '2329100288', '2329100284', '2329100280', '2329100274', '2329100270', '2329100265', '2329100260', '2329100259', '2329100253', '2329100246',
'2329100241', '2329100635', '2329116509', '2329116501', '2329116500', '2329116484', '2329116483', '2329116473', '2329116472', '2329116470', '2329116466', '2329116437', '2329116432', '2329116431', '2329116398', '2329116396',
'2326316063', '2326316062', '2326316024', '2326316023', '2326316020', '2326316165', '2326316161', '2326316160', '2326316158', '2326316122', '2329068571', '2329068566', '2329068564', '2329068558', '2329068553', '2329068550',
'2329068548', '2326694436', '2326694435', '2326694434', '2326694426', '2326694422', '2326694418', '2326694411', '2326694407', '2327361396', '2327361346', '2327361486', '2327361338', '2327361337', '2327361333', '2327361332',
'2327361865', '2327361860', '2327361859', '2327361817', '2327361520', '2327361513', '2328650464', '2328650712', '2328650419', '2328650614', '2327361500', '2327361499', '2327361487', '2327361477', '2327361473', '2327361862',
'2327361496', '2327361491', '2327557347', '2327557342', '2327557305', '2327557301', '2327557299', '2327557284', '2327557283', '2327557257', '2327557043', '2327557024', '2327557469', '2327557461', '2327557459', '2327557457',
'2327557429', '2327557423', '2327557349', '2327556731', '2318965891', '2327557023', '2327557428', '2327557478', '2327557455', '2327557553', '2327557539', '2327555417', '2327555416', '2327555415', '2327555413', '2327555399',
'2327555398', '2327555397', '2327555396', '2327555393', '2327555382', '2327555379', '2327555376', '2327555375', '2327555374', '2327555373', '2327555599', '2327555598', '2327555578', '2327555546', '2327555797', '2327555772',
'2327555758', '2327555757', '2327555756', '2327555755', '2327555883', '2327555866', '2327555865', '2327555859', '2327555784', '2327555783', '2327555782', '2327555781', '2327555779', '2327555778', '2327555776', '2327555775',
'2327555759', '2327555683', '2327555624', '2327555609', '2327555985', '2327555979', '2327555958', '2327555956', '2327555955', '2327555935', '2327555916', '2327555902', '2327555893', '2329100239', '2329100235', '2329100282',
'2329144411', '2329115124', '2329115120', '2329115096', '2329100271', '2329100268', '2329100263', '2329100258', '2329100257', '2329100251', '2329100249', '2329100247', '2329100240', '2329100223', '2329100220', '2329100207',
'2329100205', '2329100195', '2329100113', '2329115148', '2329115147', '2329116129', '2326694404', '2326694267', '2326694401', '2326694522', '2326694515', '2326694514', '2326694513', '2326694511', '2326694510', '2326694506',
'2326694503', '2326694495', '2326694494', '2326694323', '2326694491', '2326694489', '2326694488', '2326694273', '2326694566', '2326694397', '2326694387', '2326694384', '2326639392', '2326639350', '2327222808', '2327361342',
'2327361341', '2327361339', '2327361861', '2327361857', '2327361522', '2327361509', '2328650531', '2328650530', '2328650583', '2328650454', '2327361263', '2327361262', '2327361061', '2327360981', '2327361200', '2327361199',
'2327361198', '2327361196', '2327361195', '2327361193', '2327361192', '2327361191', '2327361034', '2327361425', '2327557529', '2327557526', '2327557053', '2327557050', '2327557048', '2327557521', '2327557518', '2327557476',
'2327557426', '2327557369', '2327557368', '2327557291', '2327557286', '2327557233', '2327557193', '2327557571', '2327557560', '2327557558', '2327557557', '2327557556', '2327557453', '2327557452', '2327557450', '2327557377',
'2327557376', '2327555752', '2327555751', '2327555749'

)




SELECT   * FROM [dbo].[trace_trans] WHERE [gy_do_number] LIKE 'WA235110098' ORDER BY [trans_id] DESC


-- 查询服务商sap为空的信息

SELECT   * FROM [dbo].[base_customer_info] WHERE [cust_type]  = 'SP' and [rtm_plant] is  NULL


SELECT   * FROM [dbo].[trace_mdm_qr_code] WHERE [grouping_qr_code] = 'WA235190112'
AND [is_deleted] = '0' AND [order_type] = '0' and source = 'cdc_rdc_link' -- group by bead_barcode

-- 删除重复的hash数据
select * from trace_mdm_qr_code_hash  where hash_id in (
select min(hash_id) from trace_mdm_qr_code_hash group by qr_code having count(qr_code)>1
)
select * from trace_mdm_qr_code_hash where qr_code = 'hFjaIVnLDZrLJEqUGUhPIr';

delete from trace_mdm_qr_code_hash  where hash_id in (
	select min(hash_id) from trace_mdm_qr_code_hash group by qr_code having count(qr_code)>1
)



----------------------长尾订单数据导出----start-------------------------------

WITH tr1 AS (
	SELECT
		g.gps_lon,
		g.gps_lat,
		order_no,
		sap_custno,
		cust_name,
		qr_code,
		time_stamp,
		bead_barcode
	FROM
		trace_trans
	LEFT JOIN base_customer_gps g ON g.id = trace_trans.customer_gps_id
	WHERE
		cust_type = 'SP'
	AND trans_type = 'in'
	AND trace_trans.is_deleted = 0
),
 tr2 AS (
	SELECT
		g.gps_lon,
		g.gps_lat,
		order_no,
		sap_custno,
		cust_name,
		qr_code,
		time_stamp,
		bead_barcode,
		r.order_confirmation_time,
		r.order_shipment_time,
		r.order_delivery_time
	FROM
		trace_trans
	LEFT JOIN base_customer_gps g ON g.id = trace_trans.customer_gps_id
	LEFT JOIN trace_rtm_order_time_record r ON r.order_code = trace_trans.order_no
	WHERE
		cust_type = 'CDC'
	AND trans_type IN ('out', 'return')
	AND trace_trans.is_deleted = 0
),
 tr3 AS (
	SELECT
		g.gps_lon,
		g.gps_lat,
		order_no,
		trace_trans.cust_name,
		qr_code,
		time_stamp,
		bead_barcode,
		c.rel_type
	FROM
		trace_trans
	LEFT JOIN base_customer_gps g ON g.id = trace_trans.customer_gps_id
	LEFT JOIN base_customer_info c ON trace_trans.sap_custno = c.cust_code
	WHERE
		trace_trans.cust_type = 'REL'
	AND trans_type = 'in'
	AND trace_trans.is_deleted = 0
),
 tr4 AS (
	SELECT
		g.gps_lon,
		g.gps_lat,
		order_no,
		trace_trans.cust_name,
		qr_code,
		time_stamp,
		bead_barcode,
		c.rel_type
	FROM
		trace_trans
	LEFT JOIN base_customer_gps g ON g.id = trace_trans.customer_gps_id
	LEFT JOIN base_customer_info c ON trace_trans.sap_custno = c.cust_code
	WHERE
		trace_trans.cust_type = 'REL'
	AND trans_type = 'out'
	AND trace_trans.is_deleted = 0
),
 tr5 AS (
	SELECT
		top 1
		g.gps_lon,
		g.gps_lat,
		trace_trans.order_no,
		trace_trans.cust_name,
		trace_trans.qr_code,
		trace_trans.time_stamp,
		trace_trans.bead_barcode,
		g.factory_name,
		i.rtm_plant
	FROM
		trace_trans
	LEFT JOIN base_customer_gps g ON g.id = trace_trans.customer_gps_id
	LEFT JOIN base_customer_info i ON i.cust_code = trace_trans.sap_custno
	WHERE
		trace_trans.cust_type IN ('CDC', 'SP')
	AND trace_trans.trans_type = 'out'
	AND trace_trans.is_deleted = 0 order by trace_trans.created_time desc
),
 tr6 AS (
	SELECT
		COUNT (tr.bead_barcode) AS return_num,
		tr.bead_barcode
	FROM
		trace_trans tr
	WHERE
		tr.cust_type IN ('SP', 'CDC')
	AND tr.trans_type = 'return'
	AND tr.is_deleted = 0
	GROUP BY
		tr.bead_barcode
) SELECT
	qr.id,
	qr.sap_material_number,
	qr.gy_do_number,
	qr.bead_barcode,
	qr.qr_code,
	qr.grouping_qr_code,
	CASE
WHEN t5.rtm_plant IS NULL THEN
	dict.warehouse_code
ELSE
	LEFT (t5.rtm_plant, 4)
END rtm_plant,
 CASE
WHEN t5.cust_name IS NULL THEN
	dict.warehouse_name
ELSE
	t5.cust_name
END cdc_out_factory_name,
 qr. TIMESTAMP AS cdc_outbound_time,
 t5.gps_lat AS cdc_out_gps_lat,
 t5.gps_lon AS cdc_out_gps_lon,
 t1.sap_custno sp_in_factory_no,
 t1.cust_name AS sp_in_factory_name,
 t1.gps_lat AS sp_in_gps_lat,
 t1.gps_lon AS sp_in_gps_lon,
 t2.sap_custno sp_out_factory_no,
 t2.cust_name AS sp_out_factory_name,
 t2.gps_lat AS sp_out_gps_lat,
 t2.gps_lon AS sp_out_gps_lon,
 rtm.sp_code,
 rtm.sp_name,
 t1.time_stamp AS sp_inbound_time,
 t2.time_stamp AS sp_outbound_time,
 qr.rtm_order AS orderNo,
 t7.order_confirmation_time,
 t7.order_shipment_time,
 t7.order_delivery_time,
 t3.cust_name AS rtl_in_factory_name,
 t3.rel_type AS rel_in_rel_type,
 t3.gps_lat AS rtl_in_gps_lat,
 t3.gps_lon AS rtl_in_gps_lon,
 t4.cust_name AS rtl_out_factory_name,
 t4.rel_type AS rel_out_rel_type,
 t4.gps_lat AS rtl_out_gps_lat,
 t4.gps_lon AS rtl_out_gps_lon,
 t3.cust_name,
 t3.time_stamp AS retail_inbound_time,
 t4.time_stamp AS retail_outbound_time,
 qr.complete_flag,
 qr.integral_flag,
 qr.production_week,
 CASE
WHEN t6.return_num IS NULL THEN
	0
ELSE
	t6.return_num
END return_num,
 CASE
WHEN qr.collusion_flag = '2' THEN
	'Y'
WHEN qr.collusion_flag = '1' THEN
	'N'
ELSE
	''
END collusion_flag,
 CASE
WHEN qr.rel_collusion_flag = '1' THEN
	'Y'
WHEN qr.rel_collusion_flag = '0' THEN
	'N'
ELSE
	'N'
END rel_collusion_flag,
 qr.source
FROM
	warehouse_dict dict
INNER JOIN rtm_order_master_data rtm ON dict.warehouse_code = rtm.cdc_code
AND dict.is_delete = '0'
AND rtm.is_deleted = 0
RIGHT JOIN trace_mdm_qr_code qr ON rtm.order_no = qr.rtm_order
LEFT JOIN tr1 t1 ON qr.bead_barcode = t1.bead_barcode
LEFT JOIN tr2 t2 ON qr.bead_barcode = t2.bead_barcode
AND qr.order_code = t2.order_no
LEFT JOIN tr3 t3 ON qr.bead_barcode = t3.bead_barcode
LEFT JOIN tr4 t4 ON qr.bead_barcode = t4.bead_barcode
LEFT JOIN tr5 t5 ON qr.bead_barcode = t5.bead_barcode
LEFT JOIN tr6 t6 ON qr.bead_barcode = t6.bead_barcode
LEFT JOIN trace_rtm_order_time_record t7 ON rtm.order_no = t7.order_code
AND t7.is_deleted = 0
WHERE
	qr.is_deleted = 0
	AND (
				(qr.source = 'cdc_rdc_link'
						AND CONVERT(nvarchar(8),qr.timestamp,120) >=  '20230301'
						AND CONVERT(nvarchar(8),qr.timestamp,120)<=  '20230430')
				or
				( qr.source = 'warehouse_link'
					AND try_convert(BIGINT, qr.timestamp) >=  1677600000000
					AND try_convert(BIGINT, qr.timestamp) <=  1682784000000
				)   )
	--AND qr.rtm_order=  'L2304211225264854570'
	--and qr.bead_barcode = '2179834576'
	AND qr.order_type = 1


ORDER BY
	qr.id DESC  ;


----------------------长尾订单数据导出--------------end---------------------

----------------------导入缺失的条形码数据，以sql的形式-------------------------

INSERT INTO [dbo].[trace_prod_material] ( [tire_serial_no], [material_no], [production_week], [created_time], [is_deleted], [version], [source] )
( select *,GETDATE(),'0',0,3 from [Missing GY barcodeNew] );


-- 出入库提示需要做的准备工作

SELECT * FROM [dbo].[spout_trace_trans]

delete from spout_trace_trans where  1=1

SELECT  * FROM [dbo].[base_customer_gps] order by created_time desc

update base_customer_gps set permission_type = '1' where permission_type is null




--
-- 长尾更新dot wei 空

select DISTINCT tire_serial_no, production_week from trace_prod_material where tire_serial_no in (
	select bead_barcode from trace_mdm_qr_code where is_deleted = 0 and order_type = 1 and production_week is null
)

select a.* from ( select bead_barcode,production_week from trace_mdm_qr_code where is_deleted = 0 and order_type = 1 and production_week is null) a
inner join (
select DISTINCT tire_serial_no as bead_barcode, production_week from trace_prod_material where tire_serial_no in (
	select bead_barcode from trace_mdm_qr_code where is_deleted = 0 and order_type = 1 and production_week is null
) )b on a.bead_barcode = b.bead_barcode




UPDATE a set a.production_week = b.production_week   from trace_mdm_qr_code a join trace_prod_material  b on  a.bead_barcode = b.tire_serial_no
where a.is_deleted = 0 and a.order_type = 1 and a.production_week is null and a.bead_barcode in (
	select bead_barcode from trace_mdm_qr_code where is_deleted = 0 and order_type = 1 and production_week is null
)

 select bead_barcode, production_week from trace_mdm_qr_code where is_deleted = 0 and order_type = 1 and bead_barcode= '2330747738' --  and production_week is null


INSERT INTO [Traceability].[dbo].[base_app] ( [last_version], [software_path], [grp], [platform], [tips], [release], [force], [created_time],
 [updated_time], [updated_by], [created_by], [is_deleted], [version], [created_version])
VALUES ( '2.1.9', 'https://download.winmdm.com/b2b/wicp/traceability/traceablity-2023-0606-1943-2.1.9.apk', 'Android', 'winretailsaler',
 '【优化】优化用户体验', '1', '1', '2022-12-08 08:39:32.000', NULL, N'', '测试', '1', '0', '');

-- longtail 导出

WITH tr1 AS (
	SELECT
		g.gps_lon,
		g.gps_lat,
		order_no,
		sap_custno,
		cust_name,
		qr_code,
		time_stamp,
		bead_barcode
	FROM
		trace_trans
	LEFT JOIN base_customer_gps g ON g.id = trace_trans.customer_gps_id
	WHERE
		cust_type = 'SP'
	AND trans_type = 'in'
	AND trace_trans.is_deleted = 0
),
 tr2 AS (
	SELECT
		g.gps_lon,
		g.gps_lat,
		order_no,
		sap_custno,
		cust_name,
		qr_code,
		time_stamp,
		bead_barcode,
		r.order_confirmation_time,
		r.order_shipment_time,
		r.order_delivery_time
	FROM
		trace_trans
	LEFT JOIN base_customer_gps g ON g.id = trace_trans.customer_gps_id
	LEFT JOIN trace_rtm_order_time_record r ON r.order_code = trace_trans.order_no
	WHERE
		cust_type = 'CDC'
	AND trans_type IN ('out', 'return')
	AND trace_trans.is_deleted = 0
),
 tr3 AS (
	SELECT
		g.gps_lon,
		g.gps_lat,
		order_no,
		trace_trans.cust_name,
		qr_code,
		time_stamp,
		bead_barcode,
		c.rel_type
	FROM
		trace_trans
	LEFT JOIN base_customer_gps g ON g.id = trace_trans.customer_gps_id
	LEFT JOIN base_customer_info c ON trace_trans.sap_custno = c.cust_code
	WHERE
		trace_trans.cust_type = 'REL'
	AND trans_type = 'in'
	AND trace_trans.is_deleted = 0
),
 tr4 AS (
	SELECT
		g.gps_lon,
		g.gps_lat,
		order_no,
		trace_trans.cust_name,
		qr_code,
		time_stamp,
		bead_barcode,
		c.rel_type
	FROM
		trace_trans
	LEFT JOIN base_customer_gps g ON g.id = trace_trans.customer_gps_id
	LEFT JOIN base_customer_info c ON trace_trans.sap_custno = c.cust_code
	WHERE
		trace_trans.cust_type = 'REL'
	AND trans_type = 'out'
	AND trace_trans.is_deleted = 0
),
 tr5 AS (
	SELECT
		top 1
		g.gps_lon,
		g.gps_lat,
		trace_trans.order_no,
		trace_trans.cust_name,
		trace_trans.qr_code,
		trace_trans.time_stamp,
		trace_trans.bead_barcode,
		g.factory_name,
		i.rtm_plant
	FROM
		trace_trans
	LEFT JOIN base_customer_gps g ON g.id = trace_trans.customer_gps_id
	LEFT JOIN base_customer_info i ON i.cust_code = trace_trans.sap_custno
	WHERE
		trace_trans.cust_type IN ('CDC', 'SP')
	AND trace_trans.trans_type = 'out'
	AND trace_trans.is_deleted = 0 order by trace_trans.created_time desc
),
 tr6 AS (
	SELECT
		COUNT (tr.bead_barcode) AS return_num,
		tr.bead_barcode
	FROM
		trace_trans tr
	WHERE
		tr.cust_type IN ('SP', 'CDC')
	AND tr.trans_type = 'return'
	AND tr.is_deleted = 0
	GROUP BY
		tr.bead_barcode
) SELECT
	qr.id,
	qr.sap_material_number,
	qr.gy_do_number,
	qr.bead_barcode,
	qr.qr_code,
	qr.grouping_qr_code,
	CASE
WHEN t5.rtm_plant IS NULL THEN
	dict.warehouse_code
ELSE
	LEFT (t5.rtm_plant, 4)
END rtm_plant,
 CASE
WHEN t5.cust_name IS NULL THEN
	dict.warehouse_name
ELSE
	t5.cust_name
END cdc_out_factory_name,
 qr. TIMESTAMP AS cdc_outbound_time,
 t5.gps_lat AS cdc_out_gps_lat,
 t5.gps_lon AS cdc_out_gps_lon,
 t1.sap_custno sp_in_factory_no,
 t1.cust_name AS sp_in_factory_name,
 t1.gps_lat AS sp_in_gps_lat,
 t1.gps_lon AS sp_in_gps_lon,
 t2.sap_custno sp_out_factory_no,
 t2.cust_name AS sp_out_factory_name,
 t2.gps_lat AS sp_out_gps_lat,
 t2.gps_lon AS sp_out_gps_lon,
 rtm.sp_code,
 rtm.sp_name,
 t1.time_stamp AS sp_inbound_time,
 t2.time_stamp AS sp_outbound_time,
 qr.rtm_order AS orderNo,
 t7.order_confirmation_time,
 t7.order_shipment_time,
 t7.order_delivery_time,
 t3.cust_name AS rtl_in_factory_name,
 t3.rel_type AS rel_in_rel_type,
 t3.gps_lat AS rtl_in_gps_lat,
 t3.gps_lon AS rtl_in_gps_lon,
 t4.cust_name AS rtl_out_factory_name,
 t4.rel_type AS rel_out_rel_type,
 t4.gps_lat AS rtl_out_gps_lat,
 t4.gps_lon AS rtl_out_gps_lon,
 t3.cust_name,
 t3.time_stamp AS retail_inbound_time,
 t4.time_stamp AS retail_outbound_time,
 qr.complete_flag,
 qr.integral_flag,
 qr.production_week,
 CASE
WHEN t6.return_num IS NULL THEN
	0
ELSE
	t6.return_num
END return_num,
 CASE
WHEN qr.collusion_flag = '2' THEN
	'Y'
WHEN qr.collusion_flag = '1' THEN
	'N'
ELSE
	''
END collusion_flag,
 CASE
WHEN qr.rel_collusion_flag = '1' THEN
	'Y'
WHEN qr.rel_collusion_flag = '0' THEN
	'N'
ELSE
	'N'
END rel_collusion_flag,
 qr.source
FROM
	warehouse_dict dict
INNER JOIN rtm_order_master_data rtm ON dict.warehouse_code = rtm.cdc_code
AND dict.is_delete = '0'
AND rtm.is_deleted = 0
RIGHT JOIN trace_mdm_qr_code qr ON rtm.order_no = qr.rtm_order
LEFT JOIN tr1 t1 ON qr.bead_barcode = t1.bead_barcode
LEFT JOIN tr2 t2 ON qr.bead_barcode = t2.bead_barcode
AND qr.order_code = t2.order_no
LEFT JOIN tr3 t3 ON qr.bead_barcode = t3.bead_barcode
LEFT JOIN tr4 t4 ON qr.bead_barcode = t4.bead_barcode
LEFT JOIN tr5 t5 ON qr.bead_barcode = t5.bead_barcode
LEFT JOIN tr6 t6 ON qr.bead_barcode = t6.bead_barcode
LEFT JOIN trace_rtm_order_time_record t7 ON rtm.order_no = t7.order_code
AND t7.is_deleted = 0
WHERE
	qr.is_deleted = 0
	AND (
				(qr.source = 'cdc_rdc_link'
						AND CONVERT(nvarchar(8),qr.timestamp,120) >=  '20230501'
						AND CONVERT(nvarchar(8),qr.timestamp,120)<=  '20230531')
				or
				( qr.source = 'warehouse_link'
					AND try_convert(BIGINT, qr.timestamp) >=  1682870400000
					AND try_convert(BIGINT, qr.timestamp) <=  1685462400000
				)   )
	--AND qr.rtm_order=  'L2304211225264854570'
	--and qr.bead_barcode = '2179834576'
	AND qr.order_type = 1


ORDER BY
	qr.id DESC  ;


--skucode --531355 531204   531205 532287 523519 525904 526029 526030 532287 542243 526029  -- top 100下的后十个
select top 20 * from trace_lable_qrcode where lable_code in(
	select lable_code from trace_lable_pattern  where  tire_sap_code in ('540641')
) order by created_time desc

select * from  trace_mdm_qr_code_hash where qr_code in (

'byOPCWupaLZWDoyVkfHtXx',
'dbnwCbzZXqKABJrYJtCOim',
'iUtPxZKiuFiBJwuMfiLzbv',
'uyBBaJbIMiKMQiqoFuDDgY',
'hQawGUbAWFGALLyFYkyyYo',
'NBagSirbBNMlkhVwXhhCkQ'



)


SELECT top 20 *  FROM trace_prod_material  where material_no   = '540641'
order by created_time desc

select * from trace_prod_material where tire_serial_no in (
'2352654891',
'2352654941',
'2352654942',
'2352654943',
'2352654944',
'2352654945',
'2352654947',
'2352654948',
'2352612386',
'2352654798'

)

--错误标签信息

select min(HASH_ID) from trace_mdm_qr_code_hash where QR_CODE in(
'CrIgeCJSiBddyipGlAXgQd',
'qPvwcbzTvliNXXwxJpBuyC',
'DlPWFMSjPoIfWcNAaCVjmh',
'wUXeucebEaUSwNEjVHVGny',
'IZxFKAMdeeQNvbExQZGenr',
'okphFYvrkqUxEXjUODOoQu',
'BEilBdAEGHwjDvektGmaJf',
'AMHUFORvVsRGURoexfNIGf',
'lamGddMMYnMDLjETvWPSVU',
'lDuKDLreldHPMaYUYZqyms',
'bQEJkxgBvugnqvtcyhrPYt',
'bZtVjWqkiRcAGXqplttLgW',
'rHoaLZGYqWrVMwHRShXKgU',
'azDIhoLkcGmTYrXVIvYDNa',
'LGMignHCnFcCheDfyJaZgQ',
'UftZZgdEpOPNvdGqaYpoAJ',
'uidIVCHAMCCEYLWxnkFzxA',
'zsjsFSQKhBlqVLufhvhpsk',
'hwuNEHIInRBjjiAaXeBlaF',
'CIuHvEhkSosmAdjHryDTFe',
'PRrUMxMwjnyMQHSWEFLWvX',
'vaSJNgMJhISiiEOOQjhPQg',
'RhjGOPgiIykQjOrXMJldxZ',
'PvLdPUWbUNxLmKfryaqFhb',
'JvJBzoGbjCxWPqSLuGIePF',
'YcFWoRzkOgtKcUdrUFGCCY',
'CMFYdVwLeurOAeYqhqmvdL',
'cMkTSpSymZFThOkVZFFrYX',
'SedmpJXiSNYfBOmCYNxXXd',
'COxNpvYRqfRzbbmeZkVPRW',
'vuGHMcmaODAsEtPaYTfXxb'
) group by QR_CODE


select * from trace_mdm_qr_code_hash  where HASH_ID in (
'14571441',
'14571445',
'14571435',
'14571453',
'14571369',
'14571430',
'14571436',
'14571429',
'14571454',
'14571451',
'14571442',
'14571450',
'14571437',
'14571444',
'14571368',
'14571431',
'14571434',
'14571448',
'14571367',
'14571433',
'14571447',
'14571370',
'14571452',
'14571449',
'14571438',
'14571432',
'14571443',
'14571439',
'14571446',
'14571440',
'14571371'
)


select QR_CODE from trace_mdm_qr_code_hash where CONVERT(VARCHAR(10),CREATED_TIME,120) ='2022-11-05'  group by  QR_CODE  having count(QR_CODE) >=2

select min(HASH_ID) from trace_mdm_qr_code_hash where CONVERT(VARCHAR(10),CREATED_TIME,120) ='2022-11-05'  group by  QR_CODE  having count(QR_CODE) >=2



delete from  trace_mdm_qr_code_hash where HASH_ID in(
	select min(HASH_ID) from trace_mdm_qr_code_hash where CONVERT(VARCHAR(10),CREATED_TIME,120) ='2022-11-05'  group by  QR_CODE  having count(QR_CODE) >=2
)










 select count(1) from spe_gy_trace_sync_qrcode_rec where CONVERT(VARCHAR(10),CREATED,120) ='2022-11-05'



582942

INSERT INTO trace_lable_qrcode( [created_time], [updated_time], [updated_by], [created_by], [is_deleted], [version], [lable_code], [qr_code], [describe], [speed], [pattern_code], [intercept_qr_code]) VALUES ( '2022-12-25 00:12:18.887', NULL, NULL, NULL, '0', '0', '2151978', 'https://qr.goodyear.com.cn/qr?q=01!10!CHN!tpDWmbqPgdyifLIXrNfzDd!2B7113', NULL, NULL, NULL, 'tpDWmbqPgdyifLIXrNfzDd');
INSERT INTO trace_lable_qrcode( [created_time], [updated_time], [updated_by], [created_by], [is_deleted], [version], [lable_code], [qr_code], [describe], [speed], [pattern_code], [intercept_qr_code]) VALUES ( '2022-12-25 00:12:18.887', NULL, NULL, NULL, '0', '0', '2151978', 'https://qr.goodyear.com.cn/qr?q=01!10!CHN!hKTFOMlmeLPPePoHqTKbtt!F846CE', NULL, NULL, NULL, 'hKTFOMlmeLPPePoHqTKbtt');
INSERT INTO trace_lable_qrcode( [created_time], [updated_time], [updated_by], [created_by], [is_deleted], [version], [lable_code], [qr_code], [describe], [speed], [pattern_code], [intercept_qr_code]) VALUES ( '2022-12-25 00:12:18.883', NULL, NULL, NULL, '0', '0', '2151978', 'https://qr.goodyear.com.cn/qr?q=01!10!CHN!RvxiNRDkfdTPCuRMVvJlay!81E8D4', NULL, NULL, NULL, 'RvxiNRDkfdTPCuRMVvJlay');
INSERT INTO trace_lable_qrcode( [created_time], [updated_time], [updated_by], [created_by], [is_deleted], [version], [lable_code], [qr_code], [describe], [speed], [pattern_code], [intercept_qr_code]) VALUES ( '2022-12-25 00:12:18.883', NULL, NULL, NULL, '0', '0', '2151978', 'https://qr.goodyear.com.cn/qr?q=01!10!CHN!AJgCcIArGzgpCsAjcCKPhN!8D61FE', NULL, NULL, NULL, 'AJgCcIArGzgpCsAjcCKPhN');
INSERT INTO trace_lable_qrcode( [created_time], [updated_time], [updated_by], [created_by], [is_deleted], [version], [lable_code], [qr_code], [describe], [speed], [pattern_code], [intercept_qr_code]) VALUES ( '2022-12-25 00:12:18.880', NULL, NULL, NULL, '0', '0', '2151978', 'https://qr.goodyear.com.cn/qr?q=01!10!CHN!ExQVYrvWTRscphkqcIzrvL!132321', NULL, NULL, NULL, 'ExQVYrvWTRscphkqcIzrvL');
INSERT INTO trace_lable_qrcode( [created_time], [updated_time], [updated_by], [created_by], [is_deleted], [version], [lable_code], [qr_code], [describe], [speed], [pattern_code], [intercept_qr_code]) VALUES ( '2022-12-25 00:12:18.877', NULL, NULL, NULL, '0', '0', '2151978', 'https://qr.goodyear.com.cn/qr?q=01!10!CHN!sueruAFeDApLjSENPCJpFp!40DCA7', NULL, NULL, NULL, 'sueruAFeDApLjSENPCJpFp');



INSERT INTO trace_mdm_qr_code_hash ( [VERSION], [SALE_COUNTRY], [QR_CODE], [HASH], [CREATE_DATE], [CREATED_TIME], [CREATED_BY], [UPDATED_TIME], [UPDATED_BY], [SKU_CODE]) VALUES ( '01', 'CHN', 'AJgCcIArGzgpCsAjcCKPhN', '8D61FE', NULL, '2022-11-05 00:45:27.783', NULL, '2022-11-05 00:45:27.783', NULL, NULL);
INSERT INTO trace_mdm_qr_code_hash ( [VERSION], [SALE_COUNTRY], [QR_CODE], [HASH], [CREATE_DATE], [CREATED_TIME], [CREATED_BY], [UPDATED_TIME], [UPDATED_BY], [SKU_CODE]) VALUES ( '01', 'CHN', 'ExQVYrvWTRscphkqcIzrvL', '132321', NULL, '2022-11-05 00:45:27.787', NULL, '2022-11-05 00:45:27.787', NULL, NULL);
INSERT INTO trace_mdm_qr_code_hash ( [VERSION], [SALE_COUNTRY], [QR_CODE], [HASH], [CREATE_DATE], [CREATED_TIME], [CREATED_BY], [UPDATED_TIME], [UPDATED_BY], [SKU_CODE]) VALUES ( '01', 'CHN', 'hKTFOMlmeLPPePoHqTKbtt', 'F846CE', NULL, '2022-11-05 00:45:27.780', NULL, '2022-11-05 00:45:27.780', NULL, NULL);
INSERT INTO trace_mdm_qr_code_hash ( [VERSION], [SALE_COUNTRY], [QR_CODE], [HASH], [CREATE_DATE], [CREATED_TIME], [CREATED_BY], [UPDATED_TIME], [UPDATED_BY], [SKU_CODE]) VALUES ( '01', 'CHN', 'RvxiNRDkfdTPCuRMVvJlay', '81E8D4', NULL, '2022-11-05 00:45:27.783', NULL, '2022-11-05 00:45:27.783', NULL, NULL);
INSERT INTO trace_mdm_qr_code_hash ( [VERSION], [SALE_COUNTRY], [QR_CODE], [HASH], [CREATE_DATE], [CREATED_TIME], [CREATED_BY], [UPDATED_TIME], [UPDATED_BY], [SKU_CODE]) VALUES ( '01', 'CHN', 'sueruAFeDApLjSENPCJpFp', '40DCA7', NULL, '2022-11-05 00:45:27.787', NULL, '2022-11-05 00:45:27.787', NULL, NULL);
INSERT INTO trace_mdm_qr_code_hash ( [VERSION], [SALE_COUNTRY], [QR_CODE], [HASH], [CREATE_DATE], [CREATED_TIME], [CREATED_BY], [UPDATED_TIME], [UPDATED_BY], [SKU_CODE]) VALUES ( '01', 'CHN', 'tpDWmbqPgdyifLIXrNfzDd', '2B7113', NULL, '2022-11-05 00:45:27.780', NULL, '2022-11-05 00:45:27.780', NULL, NULL);



INSERT INTO [Traceability].[dbo].[trace_prod_material] ( [tire_serial_no], [material_no], [production_week], [created_time], [created_by], [updated_time], [updated_by], [is_deleted], [version], [source]) VALUES ( '7153239572', '582942', '621', '2021-09-07 08:00:04.320', NULL, NULL, NULL, '0', '0', NULL);
INSERT INTO [Traceability].[dbo].[trace_prod_material] ( [tire_serial_no], [material_no], [production_week], [created_time], [created_by], [updated_time], [updated_by], [is_deleted], [version], [source]) VALUES ( '7153239886', '582942', '621', '2021-09-07 08:00:04.320', NULL, NULL, NULL, '0', '0', NULL);
INSERT INTO [Traceability].[dbo].[trace_prod_material] ( [tire_serial_no], [material_no], [production_week], [created_time], [created_by], [updated_time], [updated_by], [is_deleted], [version], [source]) VALUES ( '7153239928', '582942', '621', '2021-09-07 08:00:04.320', NULL, NULL, NULL, '0', '0', NULL);
INSERT INTO [Traceability].[dbo].[trace_prod_material] ( [tire_serial_no], [material_no], [production_week], [created_time], [created_by], [updated_time], [updated_by], [is_deleted], [version], [source]) VALUES ( '7153239675', '582942', '621', '2021-09-07 08:00:04.320', NULL, NULL, NULL, '0', '0', NULL);
INSERT INTO [Traceability].[dbo].[trace_prod_material] ( [tire_serial_no], [material_no], [production_week], [created_time], [created_by], [updated_time], [updated_by], [is_deleted], [version], [source]) VALUES ( '7153239746', '582942', '621', '2021-09-07 08:00:04.320', NULL, NULL, NULL, '0', '0', NULL);
INSERT INTO [Traceability].[dbo].[trace_prod_material] ( [tire_serial_no], [material_no], [production_week], [created_time], [created_by], [updated_time], [updated_by], [is_deleted], [version], [source]) VALUES ( '7153239152', '582942', '621', '2021-09-07 08:00:04.320', NULL, NULL, NULL, '0', '0', NULL);




INSERT INTO trace_lable_qrcode ( [created_time], [updated_time], [updated_by], [created_by], [is_deleted], [version], [lable_code], [qr_code], [describe], [speed], [pattern_code], [intercept_qr_code]) VALUES ( '2021-08-30 16:51:42.363', NULL, NULL, NULL, '0', '0', '2125596', 'https://qr.goodyear.com.cn/qr?q=01!20!CHN!KnEGQhbaPotDTOxSopjtuq!01452F', NULL, NULL, NULL, 'KnEGQhbaPotDTOxSopjtuq');
INSERT INTO trace_lable_qrcode ( [created_time], [updated_time], [updated_by], [created_by], [is_deleted], [version], [lable_code], [qr_code], [describe], [speed], [pattern_code], [intercept_qr_code]) VALUES ( '2021-08-30 16:51:42.363', NULL, NULL, NULL, '0', '0', '2125596', 'https://qr.goodyear.com.cn/qr?q=01!20!CHN!TTpWQFTaHIVMkxjdlJSjBl!8AFBD3', NULL, NULL, NULL, 'TTpWQFTaHIVMkxjdlJSjBl');
INSERT INTO trace_lable_qrcode ( [created_time], [updated_time], [updated_by], [created_by], [is_deleted], [version], [lable_code], [qr_code], [describe], [speed], [pattern_code], [intercept_qr_code]) VALUES ( '2021-08-30 16:51:42.363', NULL, NULL, NULL, '0', '0', '2125596', 'https://qr.goodyear.com.cn/qr?q=01!20!CHN!jqtceWcRfjgMLPBhtDwMEE!AB9F7A', NULL, NULL, NULL, 'jqtceWcRfjgMLPBhtDwMEE');
INSERT INTO trace_lable_qrcode ( [created_time], [updated_time], [updated_by], [created_by], [is_deleted], [version], [lable_code], [qr_code], [describe], [speed], [pattern_code], [intercept_qr_code]) VALUES ( '2021-08-30 16:51:42.360', NULL, NULL, NULL, '0', '0', '2125596', 'https://qr.goodyear.com.cn/qr?q=01!20!CHN!tJZoYMUNIKnrzokpnnKFWJ!1CBE55', NULL, NULL, NULL, 'tJZoYMUNIKnrzokpnnKFWJ');
INSERT INTO trace_lable_qrcode ( [created_time], [updated_time], [updated_by], [created_by], [is_deleted], [version], [lable_code], [qr_code], [describe], [speed], [pattern_code], [intercept_qr_code]) VALUES ( '2021-08-30 16:51:42.360', NULL, NULL, NULL, '0', '0', '2125596', 'https://qr.goodyear.com.cn/qr?q=01!20!CHN!HulwvUorXFaCEkFfazorTM!14B78A', NULL, NULL, NULL, 'HulwvUorXFaCEkFfazorTM');


INSERT INTO trace_mdm_qr_code_hash ( [VERSION], [SALE_COUNTRY], [QR_CODE], [HASH], [CREATE_DATE], [CREATED_TIME], [CREATED_BY], [UPDATED_TIME], [UPDATED_BY], [SKU_CODE]) VALUES ( '01', 'CHN', 'HulwvUorXFaCEkFfazorTM', '14B78A', NULL, '2021-09-02 03:14:04.410', NULL, NULL, NULL, NULL);
INSERT INTO trace_mdm_qr_code_hash ( [VERSION], [SALE_COUNTRY], [QR_CODE], [HASH], [CREATE_DATE], [CREATED_TIME], [CREATED_BY], [UPDATED_TIME], [UPDATED_BY], [SKU_CODE]) VALUES ( '01', 'CHN', 'jqtceWcRfjgMLPBhtDwMEE', 'AB9F7A', NULL, '2021-09-02 03:14:04.410', NULL, NULL, NULL, NULL);
INSERT INTO trace_mdm_qr_code_hash ( [VERSION], [SALE_COUNTRY], [QR_CODE], [HASH], [CREATE_DATE], [CREATED_TIME], [CREATED_BY], [UPDATED_TIME], [UPDATED_BY], [SKU_CODE]) VALUES ( '01', 'CHN', 'KnEGQhbaPotDTOxSopjtuq', '01452F', NULL, '2021-09-02 03:14:04.410', NULL, NULL, NULL, NULL);
INSERT INTO trace_mdm_qr_code_hash ( [VERSION], [SALE_COUNTRY], [QR_CODE], [HASH], [CREATE_DATE], [CREATED_TIME], [CREATED_BY], [UPDATED_TIME], [UPDATED_BY], [SKU_CODE]) VALUES ( '01', 'CHN', 'tJZoYMUNIKnrzokpnnKFWJ', '1CBE55', NULL, '2021-09-02 03:14:04.410', NULL, NULL, NULL, NULL);
INSERT INTO trace_mdm_qr_code_hash ( [VERSION], [SALE_COUNTRY], [QR_CODE], [HASH], [CREATE_DATE], [CREATED_TIME], [CREATED_BY], [UPDATED_TIME], [UPDATED_BY], [SKU_CODE]) VALUES ( '01', 'CHN', 'TTpWQFTaHIVMkxjdlJSjBl', '8AFBD3', NULL, '2021-09-02 03:14:04.410', NULL, NULL, NULL, NULL);


INSERT INTO trace_prod_material ( [tire_serial_no], [material_no], [production_week], [created_time], [created_by], [updated_time], [updated_by], [is_deleted], [version], [source]) VALUES ( '2361203158', '532286', '0118', '2021-08-30 06:54:01.460', NULL, NULL, NULL, '0', '0', NULL);
INSERT INTO trace_prod_material ( [tire_serial_no], [material_no], [production_week], [created_time], [created_by], [updated_time], [updated_by], [is_deleted], [version], [source]) VALUES ( '2361203184', '532286', '0118', '2021-08-30 06:54:01.460', NULL, NULL, NULL, '0', '0', NULL);
INSERT INTO trace_prod_material ( [tire_serial_no], [material_no], [production_week], [created_time], [created_by], [updated_time], [updated_by], [is_deleted], [version], [source]) VALUES ( '2361203185', '532286', '0118', '2021-08-30 06:54:01.460', NULL, NULL, NULL, '0', '0', NULL);
INSERT INTO trace_prod_material ( [tire_serial_no], [material_no], [production_week], [created_time], [created_by], [updated_time], [updated_by], [is_deleted], [version], [source]) VALUES ( '2361203188', '532286', '0118', '2021-08-30 06:54:01.460', NULL, NULL, NULL, '0', '0', NULL);
INSERT INTO trace_prod_material ( [tire_serial_no], [material_no], [production_week], [created_time], [created_by], [updated_time], [updated_by], [is_deleted], [version], [source]) VALUES ( '2361203191', '532286', '0118', '2021-08-30 06:54:01.460', NULL, NULL, NULL, '0', '0', NULL);
'https://qr.goodyear.com.cn/qr?q=01!10!CHN!tpDWmbqPgdyifLIXrNfzDd!2B7113',
'https://qr.goodyear.com.cn/qr?q=01!10!CHN!hKTFOMlmeLPPePoHqTKbtt!F846CE',
'https://qr.goodyear.com.cn/qr?q=01!10!CHN!RvxiNRDkfdTPCuRMVvJlay!81E8D4',
'https://qr.goodyear.com.cn/qr?q=01!10!CHN!AJgCcIArGzgpCsAjcCKPhN!8D61FE',
'https://qr.goodyear.com.cn/qr?q=01!10!CHN!ExQVYrvWTRscphkqcIzrvL!132321',
'https://qr.goodyear.com.cn/qr?q=01!10!CHN!sueruAFeDApLjSENPCJpFp!40DCA7',


'7153239572'
'7153239886'
'7153239928'
'7153239675'
'7153239746'
'7153239152'




'https://qr.goodyear.com.cn/qr?q=01!20!CHN!KnEGQhbaPotDTOxSopjtuq!01452F',
'https://qr.goodyear.com.cn/qr?q=01!20!CHN!TTpWQFTaHIVMkxjdlJSjBl!8AFBD3',
'https://qr.goodyear.com.cn/qr?q=01!20!CHN!jqtceWcRfjgMLPBhtDwMEE!AB9F7A',
'https://qr.goodyear.com.cn/qr?q=01!20!CHN!tJZoYMUNIKnrzokpnnKFWJ!1CBE55',
'https://qr.goodyear.com.cn/qr?q=01!20!CHN!HulwvUorXFaCEkFfazorTM!14B78A',


'2361203158',
'2361203184',
'2361203185',
'2361203188',
'2361203191',

-- 添加条码信息 ------

-- 本地测试 上传文件信息（二维码标签信息）
TraceLableQrcodeServiceImpl.java
 public void downloadSftp() throws Exception {
        long startTime = System.currentTimeMillis();
        Map<String,List<Map<String, Object>>> map =new HashMap();
        //List<File> xlsx = fileSystemService.downloadFileList(lableQrcodeSftpPath, "csv", false);
        List<File> xlsx = new ArrayList<>();
        xlsx.add(new File("C:\\Users\\admin\\Desktop\\测试文件\\CHN_LBLPRIN_QRCODE_230009.csv"));
        log.info("----------TraceLableQrcodeServiceImpl----------downloadSftp----------csv number :"+xlsx.size());
        log.info("TraceLableQrcodeServiceImpl----------downloadSftp----------csv number :  end " + (System.currentTimeMillis() - startTime) + " ms");
        //组装数据
        for (int i = 0; i < xlsx.size(); i++) {
            File file = xlsx.get(i);
            MultipartFile multipartFile = FileUtil.fileToMultipartFile(file);
            String name = multipartFile.getOriginalFilename();
            byte[] bate = multipartFile.getBytes();
            List<Map<String, Object>> row = CSVUtils.getlableQrcodeResource(bate);
            map.put(name,row);
            fileSystemService.uploadFile((getlableQrcodeSftpBackupsPath() + name).trim(),file);
        }
        log.info("----------TraceLableQrcodeServiceImpl----------downloadSftp----------map :"+map.keySet());
        log.info("----------TraceLableQrcodeServiceImpl----------downloadSftp----------map :  end " + (System.currentTimeMillis() - startTime) + " ms");
        //存入数据
        if(!map.isEmpty()){
            for (Map.Entry<String, List<Map<String, Object>>> entry :map.entrySet()){
                List<Map<String, Object>> value = entry.getValue();
                for (Map<String, Object> lqr:value){
                    List<String> qrCodeList = Arrays.asList(lqr.get("qrCode").toString().split("!"));
                    TraceLableQrcode cd= new TraceLableQrcode();
                    cd.setLableCode(lqr.get("labelCode").toString());
                    cd.setQrCode(lqr.get("qrCode").toString());
                    cd.setInterceptQrCode(qrCodeList.get(3));
                    baseMapper.insert(cd);
                }
            }
            //成功循环删除文件
            for (String key :map.keySet()){
                fileSystemService.deleteFile(lableQrcodeSftpPath+key);
            }
            log.info("----------TraceLableQrcodeServiceImpl----------downloadSftp----------insert end :"+(System.currentTimeMillis() - startTime) + " ms");
        }
    }


--1.标签打印修改，天猫订单打印小标签，添加DO单号，trace_rtm_order_time_record表新增rtmDelivVbeln字段
--DO单号
ALTER TABLE trace_rtm_order_time_record ADD rtm_deliv_vbeln NVARCHAR(60) NULL;

--天猫订单（二期） 历史数据初始化
--1.数据查询
select
    cw.ORDER_NO,
    st.RTM_DELIV_VBELN
from CRM_WS_ORDER cw
         inner join SPE_GY_ORDER_TRACE st on cw.ORDER_NO=st.RTM_PLATFORM_NUM
where cw.ORDER_SOURCE='TM'  AND st.RTM_DELIV_VBELN is not null

--2.创建临时表
CREATE TABLE RTM_DO_TEMPORARY(
    ORDER_NO varchar(60) NOT NULL,
    RTM_DELIV_VBELN varchar(60) NULL
)

--3.数据更新
UPDATE tr
SET tr.rtm_deliv_vbeln=rt.RTM_DELIV_VBELN
    from trace_rtm_order_time_record tr
inner join RTM_DO_TEMPORARY rt on tr.order_code=rt.ORDER_NO
where tr.order_source='TM'























