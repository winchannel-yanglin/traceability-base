package com.winchannel.traceability.commons.domain.upload.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 服务商多仓信息导出vo
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MoreSpcdcDataExport implements Serializable {

    /**
     * 服务商SAPCode
     */
    @ApiModelProperty(value = "sapCode")
    @ExcelProperty(value = "服务商SAPCode", index = 0)
    @ColumnWidth(value = 25)
    private String sapCustno;

    /**
     * 服务商名称
     */
    @ApiModelProperty(value = "服务商名称")
    @ExcelProperty(value = "服务商名称", index = 1)
    @ColumnWidth(value = 50)
    private String custName;

    /**
     * 仓库名称
     */
    @ApiModelProperty(value = "仓库名称")
    @ExcelProperty(value = "仓库名称", index = 2)
    @ColumnWidth(value = 50)
    private String customerGpsFactoryName;

    /**
     * RTM订单编号
     */
    @ApiModelProperty(value = "RTM订单编号")
    @ExcelProperty(value = "RTM订单编号", index = 3)
    @ColumnWidth(value = 50)
    private String orderNo;

    /**
     * SKU编码
     */
    @ApiModelProperty(value = "SKU编码")
    @ExcelProperty(value = "SKU编码", index = 4)
    @ColumnWidth(value = 25)
    private String skuCode;

    /**
     * 条数（QTY）
     */
    @ApiModelProperty(value = "条数（QTY）")
    @ExcelProperty(value = "条数（QTY）", index = 5)
    @ColumnWidth(value = 20)
    private String skuCount;

    /**
     * SP扫码出库时间
     */
    @ApiModelProperty(value = "SP扫码出库时间")
    @ExcelProperty(value = "SP扫码出库时间", index = 6)
    @ColumnWidth(value = 20)
    private String timeStamp;




}
