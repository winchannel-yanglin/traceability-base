package com.winchannel.traceability.commons.domain.traceability.model;

import com.baomidou.mybatisplus.annotation.TableField;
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
 * @date 2021/8/1114:59
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@TableName("trace_lable_qrcode")
public class TraceLableQrcode extends Base implements Serializable {

    @ApiModelProperty(value = "标签编码")
    private String lableCode;

    @ApiModelProperty(value = "qr编码")
    private String qrCode;

    @ApiModelProperty(value = "描述")
    private String describe;

    @ApiModelProperty(value = "速度")
    private String speed;

    @ApiModelProperty(value = "花纹code")
    private String patternCode;

    @ApiModelProperty(value = "截取的qr编码")
    private String interceptQrCode;
}
