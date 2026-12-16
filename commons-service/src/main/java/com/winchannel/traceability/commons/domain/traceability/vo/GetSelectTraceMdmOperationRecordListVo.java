package com.winchannel.traceability.commons.domain.traceability.vo;

import lombok.Data;

import java.util.List;

@Data
public class GetSelectTraceMdmOperationRecordListVo {
    private Integer total;
    private Integer pageNum;
    private Integer pageSize;
    private Integer size;
    private Integer pages;
    private List<TraceMdmOperationRecordVo> list;
}
