package com.winchannel.traceability.commons.domain.traceability.vo;

import io.swagger.annotations.ApiModel;
import lombok.Data;

import java.util.List;

/**
 * @Auther: zwq
 * @Date: 2024/05/28/10:58
 * @Description: 售后退货订单Vo
 */

@ApiModel(value = "售后退货订单Vo")
@Data
public class QueryAfterSaleReturnOrderVo {
     private Integer total;
     private Integer pageNum;
     private Integer pageSize;
     private Integer size;
     private Integer pages;
     private List<AfterSaleReturnOrderVo> list;
}
