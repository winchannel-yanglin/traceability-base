package com.winchannel.traceability.commons.domain.traceability.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;

/**
 * @Auther: 你的名字
 * @Date: 2021/11/05/15:55
 * @Description:
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@TableName("trans_data_statistics")
public class TransDataStatistics implements Serializable {

    private static final long serialVersionUID = 1L;
    @ApiModelProperty(value = "id")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    @ApiModelProperty(value = "sap物料编码")
    private String sapMaterialNumber;
    @ApiModelProperty(value = "SAP发货单")
    private String gyDoNumber;
    @ApiModelProperty(value = "条形码")
    private String beadBarcode;
    @ApiModelProperty(value = "二维码")
    private String qrCode;
    @ApiModelProperty(value = "CDC装箱清单")
    private String groupingQrCode;
    @ApiModelProperty(value = "cdc出库 库名")
    private String cdcOutFactoryName;
    @ApiModelProperty(value = "cdc出库 Lat坐标")
    private String cdcOutGpsLat;
    @ApiModelProperty(value = "cdc出库 Lon坐标")
    private String cdcOutGpsLon;
    @ApiModelProperty(value = "sp出库 库名")
    private String spInFactoryName;
    @ApiModelProperty(value = "sp出库 Lat坐标")
    private String spInGpsLat;
    @ApiModelProperty(value = "sp入库 Lon坐标")
    private String spInGpsLon;
    @ApiModelProperty(value = "sp入库 库名")
    private String spOutFactoryName;
    @ApiModelProperty(value = "sp出库 Lat坐标")
    private String spOutGpsLat;
    @ApiModelProperty(value = "sp出库 Lon坐标")
    private String spOutGpsLon;
    @ApiModelProperty(value = "服务商编码")
    private String spCode;
    @ApiModelProperty(value = "服务商名称")
    private String spName;
    @ApiModelProperty(value = "服务商入库时间")
    private String spInboundTime;
    @ApiModelProperty(value = "服务商出库时间")
    private String spOutboundTime;
    @ApiModelProperty(value = "订单编号")
    private String orderNo;
    @ApiModelProperty(value = "门店出库 库名")
    private String rtlInFactoryName;
    @ApiModelProperty(value = "门店出库 Lat坐标")
    private String rtlInGpsLat;
    @ApiModelProperty(value = "门店入库 Lon坐标")
    private String rtlInGpsLon;
    @ApiModelProperty(value = "门店入库 库名")
    private String rtlOutFactoryName;
    @ApiModelProperty(value = "门店出库 Lat坐标")
    private String rtlOutGpsLat;
    @ApiModelProperty(value = "门店出库 Lon坐标")
    private String rtlOutGpsLon;
    @ApiModelProperty(value = "名称")
    private String custName;
    @ApiModelProperty(value = "门店入库时间")
    private String retailInboundTime;
    @ApiModelProperty(value = "门店商出库时间")
    private String retailOutboundTime;
    @ApiModelProperty(value = "完成标志")
    private String completeFlag;
    @ApiModelProperty(value = "积分标识 默认1无 2有")
    private String integralFlag;
    @ApiModelProperty(value = "DTO")
    private String productionWeek;
    @ApiModelProperty(value = "创建时间")
    private Date createdTime;
}
