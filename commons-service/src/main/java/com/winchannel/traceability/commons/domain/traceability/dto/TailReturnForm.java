package com.winchannel.traceability.commons.domain.traceability.dto;

import com.winchannel.traceability.commons.domain.base.dto.BasePageRequest;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotEmpty;

/**
 * @author renlf
 * @Description
 * @Date 2022/5/24
 **/
@Data
public class TailReturnForm extends BasePageRequest {

    public interface Detail{};

    @ApiModelProperty(value = "服务商编码")
    private String spCode;
    @ApiModelProperty(value = "服务商名称")
    private String spName;
    @ApiModelProperty(value = "订单号")
    @NotEmpty(groups = {Detail.class},message = "订单号不能为空")
    private String orderNo;


}
