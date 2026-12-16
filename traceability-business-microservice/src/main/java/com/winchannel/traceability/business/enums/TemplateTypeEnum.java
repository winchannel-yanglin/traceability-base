package com.winchannel.traceability.business.enums;

/**
 * 导入模板类型枚举
 */
public enum TemplateTypeEnum {


    TEMPLATE_TYPE_1("1", "标签导入模板"),
    TEMPLATE_TYPE_2("2", "QR与标签导入模板"),
    TEMPLATE_TYPE_3("3", "物料导入模板"),
    TEMPLATE_TYPE_4("4", "花纹导入模板"),
    TEMPLATE_TYPE_5("5", "OE和RP关系导入模板"),
    TEMPLATE_TYPE_6("6", "二维码主数据导入模板"),
    TEMPLATE_TYPE_7("7", "条形码主数据导入模板");

    TemplateTypeEnum(String code, String text) {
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
