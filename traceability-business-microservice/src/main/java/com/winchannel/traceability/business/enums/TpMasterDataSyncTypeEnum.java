package com.winchannel.traceability.business.enums;

/**
 * 第三方主数据同步类型枚举
 */
public enum TpMasterDataSyncTypeEnum {


    SYNC_SFTP_LABLE_QRCODE("SYNC_SFTP_LABLE_QRCODE", "QR与标签主数据-SFTP形式"),
    SYNC_MAIL_LABLE_QRCODE("SYNC_MAIL_LABLE_QRCODE", "QR与标签主数据-邮件形式"),
    SYNC_SFTP_LABLE_PATTERN("SYNC_SFTP_LABLE_PATTERN", "标签主数据-SFTP形式"),
    SYNC_SFTP_MDM_PRODUCT("SYNC_SFTP_MDM_PRODUCT", "物料主数据-SFTP形式"),
    SYNC_SFTP_BARCODE_SOURCE_1("SYNC_SFTP_BARCODE_SOURCE_1", "条形码主数据-SFTP形式来源1"),
    SYNC_SFTP_BARCODE_SOURCE_2("SYNC_SFTP_BARCODE_SOURCE_2", "条形码主数据-SFTP形式来源2"),
    SYNC_SFTP_TRACE_MASTER("SYNC_SFTP_TRACE_MASTER", "外运同步条码二维码绑定信息&&出库、退货状态-SFTP形式"),
    SYNC_SFTP_QR_CODE_REC("SYNC_SFTP_QR_CODE_REC", "二维码主数据-SFTP形式");

    TpMasterDataSyncTypeEnum(String code, String text) {
        this.code = code;
        this.text = text;
    }

    private String code;
    private String text;

    public String getCode() {
        return code;
    }

    public String getText() {
        return text;
    }

}
