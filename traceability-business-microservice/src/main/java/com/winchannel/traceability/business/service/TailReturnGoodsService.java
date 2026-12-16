package com.winchannel.traceability.business.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.winchannel.traceability.commons.domain.checkinandout.dto.AfterSaleScanDto;
import com.winchannel.traceability.commons.domain.checkinandout.dto.GetSelectBindingDto;
import com.winchannel.traceability.commons.domain.traceability.dto.*;
import com.winchannel.traceability.commons.domain.traceability.vo.GetWholeOrderReturnDetailsVo;
import com.winchannel.traceability.commons.domain.traceability.vo.TailListVo;
import com.winchannel.traceability.commons.response.ResponseResult;

import java.util.List;

/**
 * @author renlf
 * @Description
 * @Date 2022/5/24
 **/
public interface TailReturnGoodsService {

    List<TailListVo> getWholeOrderReturnList(TailReturnForm form) throws JsonProcessingException;

    GetWholeOrderReturnDetailsVo getWholeOrderReturnDetails(TailReturnForm form);

    ResponseResult tailCancellationOfOrder(GetSpCancellationOfOrderDto getSpCancellationOfOrderDto);


    List<TailListVo> getSingleOrderReturnList(TailReturnForm form) throws JsonProcessingException;

    List<TailListVo> singleDetails(TailReturnForm form);

    ResponseResult singleScan(GetSelectBindingDto getSelectBindingDto) throws Exception;

    ResponseResult singleScanNew(GetSelectBindingDto getSelectBindingDto) throws Exception;

    ResponseResult tailCancellationOfOrderSingle(GetSpCancellationOfOrderSingleDto getSpCancellationOfOrderSingleDto) throws Exception;

    Boolean tailCancelToFail(TailReturnForm form);


    ResponseResult waitingCancelOrderToCancelSuccess(PcWaitingCancelOrderDto getSpCancellationOfOrderDto);

    Boolean waitingCancelOrderToCancelFail(TailReturnForm form);

    /**
     * 售后退货逐条扫描
     * @param afterSaleScanDto
     * @return
     * @throws Exception
     */
    ResponseResult afterSaleSingleScan(AfterSaleScanDto afterSaleScanDto) throws Exception;

    /**
     * 退货列表查询
     * @param afterSaleReturnDto
     * @return
     */
    ResponseResult getAfterSaleSingleScanList(AfterSaleReturnDto afterSaleReturnDto) throws JsonProcessingException;

    /**
     * cdcAfterSaleBatchOrderReturnDto
     * @param cdcAfterSaleBatchOrderReturnDto
     * @return
     * @throws Exception
     */
    ResponseResult cdcAfterSaleBatchOrderReturn(CdcAfterSaleBatchOrderReturnDto cdcAfterSaleBatchOrderReturnDto) throws Exception;

    /**
     * 删除售后退货扫码缓存
     * @param transId
     * @return
     */
    ResponseResult deleteCdcAfterSaleScanInfo(Integer transId);
}
