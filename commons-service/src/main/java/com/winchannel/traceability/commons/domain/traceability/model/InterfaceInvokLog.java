package com.winchannel.traceability.commons.domain.traceability.model;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.winchannel.traceability.commons.domain.base.model.Base;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @Auther: ly
 * @Date: 2022/07/  14/16:15
 * @Description: TODO
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@TableName("interface_invok_log")
public class InterfaceInvokLog extends Base implements Serializable {


    @ApiModelProperty("调用地址")
    private String invokUrl;

    @ApiModelProperty("调用参数")
    private String request;

    @ApiModelProperty("返回参数")
    private String response;


}
