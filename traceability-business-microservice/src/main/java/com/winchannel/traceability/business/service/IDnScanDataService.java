package com.winchannel.traceability.business.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.winchannel.traceability.commons.domain.traceability.dto.BaseParamsDto;
import com.winchannel.traceability.commons.domain.traceability.model.DnScanData;
import com.winchannel.traceability.commons.response.ResponseResult;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author dyq
 * @since 2023-02-18
 */
public interface IDnScanDataService extends IService<DnScanData> {
    /**
     *  查询未完成的仓库发货单数据
     * @param baseParamsDto
     * @return
     */
    ResponseResult getUncompletedSapDnCodeList(BaseParamsDto baseParamsDto);

    void saveDnScanData(DnScanData dnScanData);
}
