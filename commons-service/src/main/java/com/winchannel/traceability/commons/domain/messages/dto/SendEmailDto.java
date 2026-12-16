package com.winchannel.traceability.commons.domain.messages.dto;

import com.winchannel.traceability.commons.domain.traceability.model.TraceMdmQrCode;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * @author liuhaowen
 * @Title:
 * @Package
 * @Description:
 * @date 2021/7/2810:57
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class SendEmailDto implements Serializable {
    @ApiModelProperty(value = "消息标题")
    private String messageTitle;

    @ApiModelProperty(value = "消息内容")
    private String messageContent;

    @ApiModelProperty(value = "消息发送人多个逗号隔开")
    private String messageToUser;

    @ApiModelProperty(value = "消息抄送人人多个逗号隔开")
    private String cc;

    @ApiModelProperty(value = "丢失BarCode集合")
    private List<TraceMdmQrCode> missBarList;

    @ApiModelProperty(value = "丢失SKU集合")
    private List<TraceMdmQrCode> missQrList;

    @ApiModelProperty(value = "丢失QrAndLabel集合")
    private List<TraceMdmQrCode> missQrAndLabelList;
}
