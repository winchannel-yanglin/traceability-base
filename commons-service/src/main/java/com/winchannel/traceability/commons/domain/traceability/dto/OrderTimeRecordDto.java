package com.winchannel.traceability.commons.domain.traceability.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * @Auther: ly
 * @Date: 2022/03/  09/12:33
 * @Description: TODO
 */
@Data
public class OrderTimeRecordDto {

    @ApiModelProperty(value = "RTM确认时间开始")
    private String orderConfirmationTimeStart;

    @ApiModelProperty(value = "RTM确认时间结束")
    private String orderConfirmationTimeEnd;

    @ApiModelProperty(value = "订单号")
    private String orderCode;

    @ApiModelProperty(value = "零售商名称")
    private String storeName;

    @ApiModelProperty(value = "数量")
    private Integer pageSize = 20;

    @ApiModelProperty(value = "页数")
    private Integer pageNum =1;

    @ApiModelProperty(value = "订单类型 gy-固特异  cooper-固铂 longtail-固特异长尾")
    private String orderCategory;
}
