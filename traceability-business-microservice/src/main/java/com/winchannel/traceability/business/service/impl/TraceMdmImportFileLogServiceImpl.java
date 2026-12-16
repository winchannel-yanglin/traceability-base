package com.winchannel.traceability.business.service.impl;


import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.winchannel.traceability.business.mapper.TraceMdmImportFileLogMapper;
import com.winchannel.traceability.business.service.TraceMdmImportFileLogService;
import com.winchannel.traceability.commons.constant.Constant;
import com.winchannel.traceability.commons.domain.traceability.dto.TraceImportFileLogListPageDto;
import com.winchannel.traceability.commons.domain.traceability.model.TraceMdmImportFileLog;
import com.winchannel.traceability.commons.response.ResponseResult;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 * 服务实现类
 * </p>
 */
@Service
@Slf4j
public class TraceMdmImportFileLogServiceImpl extends ServiceImpl<TraceMdmImportFileLogMapper, TraceMdmImportFileLog> implements TraceMdmImportFileLogService {

    @Override
    public ResponseResult traceMdmImportFileLogListPage(TraceImportFileLogListPageDto traceImportFileLogListPageDto) {
        log.info("select traceMdmImportFileLog list of params:{}", traceImportFileLogListPageDto);
        Integer pageNum = traceImportFileLogListPageDto.getPageNum() == null ? 1 : traceImportFileLogListPageDto.getPageNum();
        Integer pageSize = traceImportFileLogListPageDto.getPageSize() == null || traceImportFileLogListPageDto.getPageSize() == 0 ? 20 : traceImportFileLogListPageDto.getPageSize();
        Page<TraceMdmImportFileLog> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<TraceMdmImportFileLog> lambdaQueryWrapper = Wrappers.<TraceMdmImportFileLog>lambdaQuery()
                    ;
        if(StringUtils.isNotBlank(traceImportFileLogListPageDto.getStartTime())){
            lambdaQueryWrapper.ge(TraceMdmImportFileLog::getFileImportTime,traceImportFileLogListPageDto.getStartTime());
        }
        if(StringUtils.isNotBlank(traceImportFileLogListPageDto.getEndTime())){
            lambdaQueryWrapper.le(TraceMdmImportFileLog::getFileImportTime,traceImportFileLogListPageDto.getEndTime());
        }
       // Page<TraceMdmImportFileLog> traceProdMaterialPage = this.page(page, lambdaQueryWrapper);
        int count = this.count(lambdaQueryWrapper);
        int offset = (pageNum - 1) * pageSize;
        lambdaQueryWrapper.eq(TraceMdmImportFileLog::getIsDeleted, Constant.IS_DELETED.NOT_DELETED);
        lambdaQueryWrapper.orderByDesc(TraceMdmImportFileLog::getId);
        lambdaQueryWrapper.last("offset "+offset+" ROWS FETCH NEXT "+pageSize+" ROWS ONLY;");
        List<TraceMdmImportFileLog> list = this.list(lambdaQueryWrapper);
        page.setSize(count);
        page.setRecords(list);
        return ResponseResult.seccess(page);
   }
}
