package com.winchannel.traceability.commons.domain.traceability.model;

import com.baomidou.mybatisplus.annotation.TableName;
import com.winchannel.traceability.commons.domain.base.model.Base;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@AllArgsConstructor
@NoArgsConstructor
@Data
@TableName("trace_mdm_manifest")
public class TraceMdmManifest extends Base implements Serializable {

    private String gyDoNumber;

    private String prodCode;

    private String prodName;

    private String prodNum;

    private String itemNo;

    private String actualProdNum;

    private String groupingQrCode;

    private String completeFlag;

}