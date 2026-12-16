package com.winchannel.traceability.business.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.winchannel.traceability.commons.domain.traceability.dto.DataStatisticsDto;
import com.winchannel.traceability.commons.domain.traceability.model.TransDataStatistics;
import com.winchannel.traceability.commons.domain.traceability.vo.DataStatisticsVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;


/**
 * @Auther: 你的名字
 * @Date: 2021/11/05/16:04
 * @Description:
 */
@Mapper
public interface TransDataStatisticsMapper extends BaseMapper<TransDataStatistics> {
    List<DataStatisticsVo> getDataStatistics(@Param("statistics") DataStatisticsDto dataStatisticsDto, @Param("spCodeList") String spCodeList,@Param("offset")Integer offset,@Param("size")Integer size);

    Integer  getDataStatisticsCount(@Param("statistics") DataStatisticsDto dataStatisticsDto,@Param("spCodeList") String spCodeList);
}
