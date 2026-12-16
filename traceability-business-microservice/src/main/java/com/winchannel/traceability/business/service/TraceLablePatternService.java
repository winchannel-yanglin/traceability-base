package com.winchannel.traceability.business.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.winchannel.traceability.commons.domain.traceability.dto.LablePatternListPageDto;
import com.winchannel.traceability.commons.domain.traceability.model.TraceLablePattern;
import com.winchannel.traceability.commons.domain.upload.dto.TraceLablePatternImportDto;
import com.winchannel.traceability.commons.response.ResponseResult;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * @author liuhaowen
 * @Title:
 * @Package
 * @Description:
 * @date 2021/8/1114:53
 */
public interface TraceLablePatternService extends IService<TraceLablePattern> {
    ResponseResult selectLablePatter(LablePatternListPageDto lablePatternListPageDto);
    ResponseResult importLablePatter(List<ArrayList<String>> row);

    ResponseResult uploadPat(MultipartFile multipartFile) throws IOException;

    void downloadPat() throws IOException;

    List<TraceLablePattern> saveTraceLablePatternByCSV(List<Map<String,Object>> list);

    ResponseResult saveLablePatter(TraceLablePattern traceLablePattern);

    void downloadSftp() throws Exception;

    ResponseResult uploadTraceLablePattern(List<TraceLablePatternImportDto> list);

    List<TraceLablePattern> getBySapCode(String sapCode);
}
