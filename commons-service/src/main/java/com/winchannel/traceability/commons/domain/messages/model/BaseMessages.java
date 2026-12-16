package com.winchannel.traceability.commons.domain.messages.model;

import com.baomidou.mybatisplus.annotation.TableName;
import com.winchannel.traceability.commons.domain.base.model.Base;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @author liuhaowen
 * @Title:
 * @Package
 * @Description:
 * @date 2021/7/2810:37
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@TableName("base_messages")
public class BaseMessages extends Base implements Serializable {

    @ApiModelProperty(value = "消息标题")
    private String messageTitle;

    @ApiModelProperty(value = "消息内容")
    private String messageContent;

    @ApiModelProperty(value = "消息发送人")
    private String messageToUser;


    @ApiModelProperty(value = "消息抄送人")
    private String messageCc;
}
