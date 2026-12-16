--1.出库完成推送记录表
CREATE TABLE trace_order_out_push_log(
    id bigint PRIMARY KEY IDENTITY NOT NULL,       --主键ID
    order_no NVARCHAR(64) NULL,                    --订单号
    trans_type NVARCHAR(20) NULL,                  --操作类型
    submit_ship_goods_date NVARCHAR(64) NULL,      --发货时间
    cancel_date NVARCHAR(64) NULL,                 --取消时间
    code NVARCHAR(10) NULL,                        --响应编码
    msg NVARCHAR(300) NULL,                        --响应消息
    success_flag NVARCHAR(4) NULL,                 --推送成功标识（0：待推送；1：推送成功；2：推送失败）
    created DATETIME    NULL,                      --创建时间
    updated DATETIME    NULL                       --创建时间
);
CREATE INDEX IDX_OUT_ORDER_NO
    ON trace_order_out_push_log(order_no);
CREATE INDEX IDX_SUCCESS_FLAG
    ON trace_order_out_push_log(success_flag);

--旧密码 加密初始化
update base_user set password='994d5f9f8b54f3a614b09a8c40e2ac357337130ac9e70c8ab9799a4f72ab4b89cfc803bff1392b74' where password='goodyear1234567';

--服务商仓库定位表，新增入参
--是否允许关联
ALTER TABLE base_customer_gps ADD is_allow_relevance varchar(4) DEFAULT '1';
--是否允许替换
ALTER TABLE base_customer_gps ADD is_allow_replace varchar(4) DEFAULT '1';
--数据初始化
update base_customer_gps set is_allow_relevance = '1',is_allow_replace = '1';

INSERT INTO base_app ([last_version], [software_path], [grp], [platform], [tips], [release], [force], [created_time], [updated_time], [updated_by], [created_by], [is_deleted], [version], [created_version])
VALUES ('2.3.7', 'https://download.winmdm.com/b2b/wicp/traceability/traceablity-2025-0605-1842-2.3.7.apk', 'Android', 'winretailsaler', '本次更新:【优化】优化用户体验', '1', '1', GETDATE(), NULL, N'', 'admin', '0', '0', '');
注意：插入一条新记录之前，一定要把上一条删除掉（is_deleted='1'）

标签sftp同步失败，邮件提醒收件人更换：
位置在文件 business-microservice.yml中
emailToUserErrorData:
去掉收件人邮箱（已离职、负责人更换）：wangchuang@winchannel.net、yuxiaoxia@winchannel.net、liminghui@winchannel.net
邮箱lydia_shang@goodyear.com替换为（负责人更换）：yuan_xu@goodyear.com

--配置文件调整-20250703
(1).business-microservice.yml
#LableQrcode主数据同步 备份目录（mail形式传入）
mailBackPath: /gy-ap-cn-qr-prod-s3-01/remark/mail/
#条形码主数据文件 备份目录
barCodeBackPath: /gy-ap-cn-qr-prod-s3-01/remark/inbox/

--新增SFTP主数据文件解析记录日志表
CREATE TABLE SPE_GY_TRACE_SFTP_ANALYSIS_LOG
(
    ID NVARCHAR(60) PRIMARY KEY NOT NULL,           --主键ID（随机生成）
    ANALYSIS_FILE_TYPE   NVARCHAR(128)   NULL,      --解析文件类型
    FILE_NAME   NVARCHAR(128)   NULL,               --文件名称
    IS_EXIST_ERROR_DATA  NVARCHAR(2)  NULL,         --是否存在错误数据（1：是；0：否）
    TOTAL_ANALYSIS_COUNT int NULL,                  --解析总条数
    SUCCESS_ANALYSIS_COUNT int NULL,                --解析成功条数
    FAIL_ANALYSIS_COUNT int NULL,                   --解析失败条数
    CREATED_TIME   DATETIME NULL,                   --创建时间
    UPDATED_TIME   DATETIME NULL                    --更新时间
);
EXEC sp_addextendedproperty 'MS_Description', '解析文件类型', 'SCHEMA', 'dbo', 'TABLE', 'SPE_GY_TRACE_SFTP_ANALYSIS_LOG', 'COLUMN', 'analysis_file_type';
EXEC sp_addextendedproperty 'MS_Description', '文件名称', 'SCHEMA', 'dbo', 'TABLE', 'SPE_GY_TRACE_SFTP_ANALYSIS_LOG', 'COLUMN', 'file_name';
EXEC sp_addextendedproperty 'MS_Description', '是否存在错误数据（1：是；0：否）', 'SCHEMA', 'dbo', 'TABLE', 'SPE_GY_TRACE_SFTP_ANALYSIS_LOG', 'COLUMN', 'is_exist_error_data';
EXEC sp_addextendedproperty 'MS_Description', '解析总条数', 'SCHEMA', 'dbo', 'TABLE', 'SPE_GY_TRACE_SFTP_ANALYSIS_LOG', 'COLUMN', 'total_analysis_count';
EXEC sp_addextendedproperty 'MS_Description', '解析成功条数', 'SCHEMA', 'dbo', 'TABLE', 'SPE_GY_TRACE_SFTP_ANALYSIS_LOG', 'COLUMN', 'success_analysis_count';
EXEC sp_addextendedproperty 'MS_Description', '解析失败条数', 'SCHEMA', 'dbo', 'TABLE', 'SPE_GY_TRACE_SFTP_ANALYSIS_LOG', 'COLUMN', 'fail_analysis_count';
EXEC sp_addextendedproperty 'MS_Description', '创建时间', 'SCHEMA', 'dbo', 'TABLE', 'SPE_GY_TRACE_SFTP_ANALYSIS_LOG', 'COLUMN', 'created_time';
EXEC sp_addextendedproperty 'MS_Description', '更新时间', 'SCHEMA', 'dbo', 'TABLE', 'SPE_GY_TRACE_SFTP_ANALYSIS_LOG', 'COLUMN', 'updated_time';

--SFTP主数据文件解析记录日志明细表
CREATE TABLE SPE_GY_TRACE_SFTP_ANALYSIS_LOG_DETAIL
(
    ID  BIGINT IDENTITY(1,1) PRIMARY KEY,           --主键自增ID
    SFTP_ANALYSIS_ID  NVARCHAR(60)  NOT NULL,       --SFTP解析ID
    ROW_NUM int NULL,                               --行号
    ANALYSIS_RECORD_INFO NTEXT  NULL,               --解析异常数据
    CREATED_TIME   DATETIME NULL                    --创建时间
);
EXEC sp_addextendedproperty 'MS_Description', 'SFTP解析ID', 'SCHEMA', 'dbo', 'TABLE', 'SPE_GY_TRACE_SFTP_ANALYSIS_LOG_DETAIL', 'COLUMN', 'sftp_analysis_id';
EXEC sp_addextendedproperty 'MS_Description', '行号', 'SCHEMA', 'dbo', 'TABLE', 'SPE_GY_TRACE_SFTP_ANALYSIS_LOG_DETAIL', 'COLUMN', 'row_num';
EXEC sp_addextendedproperty 'MS_Description', '解析异常数据信息', 'SCHEMA', 'dbo', 'TABLE', 'SPE_GY_TRACE_SFTP_ANALYSIS_LOG_DETAIL', 'COLUMN', 'analysis_record_info';
EXEC sp_addextendedproperty 'MS_Description', '创建时间', 'SCHEMA', 'dbo', 'TABLE', 'SPE_GY_TRACE_SFTP_ANALYSIS_LOG_DETAIL', 'COLUMN', 'created_time';

--溯源优化升级记录-20250714
溯源优化后端需进行部分更改，更改内容如下：
1.使用新的镜像，镜像为以下服务
(1)traceabilityService服务：wincharbordev.winchannel.net/guteyi/traceability-business-microservice:guteyi.250710.1812.188

2.配置文件
(1)business-microservice.yml
#LableQrcode主数据同步 备份目录（mail形式传入）
mailBackPath: /gy-ap-cn-qr-prod-s3-01/remark/mail/
#条形码主数据文件 备份目录
barCodeBackPath: /gy-ap-cn-qr-prod-s3-01/remark/inbox/

注意：位置放在mailPath下面，跟mailPath平级
