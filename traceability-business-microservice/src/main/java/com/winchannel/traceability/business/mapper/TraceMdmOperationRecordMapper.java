package com.winchannel.traceability.business.mapper;


import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.winchannel.traceability.commons.domain.traceability.dto.GetSelectTraceMdmOperationRecordDto;
import com.winchannel.traceability.commons.domain.traceability.model.TraceMdmOperationRecord;
import com.winchannel.traceability.commons.domain.traceability.vo.TraceMdmOperationRecordVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface TraceMdmOperationRecordMapper extends BaseMapper<TraceMdmOperationRecord> {

    List<TraceMdmOperationRecordVo> getTraceMdmOperationRecordList(@Param("statistics") GetSelectTraceMdmOperationRecordDto getSelectTraceMdmOperationRecordDto, @Param("offset")Integer offset, @Param("size")Integer size, @Param("spCodeList") String spCodeList,@Param("list") List<String> list);

    List<TraceMdmOperationRecordVo> getTraceMdmOperationRecordListCount(@Param("statistics") GetSelectTraceMdmOperationRecordDto getSelectTraceMdmOperationRecordDto, @Param("spCodeList") String spCodeList,@Param("list") List<String> list);

}