package com.winchannel.traceability.commons.domain.traceability.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Auther: ly
 * @Date: 2022/03/  10/9:39
 * @Description: TODO
 */
@Data
public class PrinterDto {
    @ApiModelProperty(value = "订单号")
    private String orderCode;

    @ApiModelProperty(value = "订单总数")
    private String quantity;

    @ApiModelProperty(value = "零售商名称")
    private String storeName;

    @ApiModelProperty(value = "打印机型号")
    private String printerName = "Gprinter GP-1324D";
}
