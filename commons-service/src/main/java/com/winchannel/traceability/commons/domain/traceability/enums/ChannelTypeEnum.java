package com.winchannel.traceability.commons.domain.traceability.enums;

/**
 * @author zwq
 * @Description 渠道类型
 * @Date 2024/6/30
 **/
public enum ChannelTypeEnum {


    CHANNEL_TYPE_1("1", "RTM"),
    CHANNEL_TYPE_2("2", "中外运");

    ChannelTypeEnum(String code, String text) {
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
