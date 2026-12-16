package com.winchannel.traceability.commons.domain.traceability.model;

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
 * @date 2021/6/179:20
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@TableName("trace_prod_material")
public class TraceProdMaterial extends Base implements Serializable {

    @ApiModelProperty(value = "轮胎条形码")
    private String tireSerialNo;

    @ApiModelProperty(value = "物料编码")
    private String materialNo;

    @ApiModelProperty(value = "例如1121 表示产品出厂时间是21年的第11周")
    private String productionWeek;

    @ApiModelProperty(value = "数据来源  1：进口轮胎 2：国产轮胎 4:页面导入")
    private Integer source;
}
