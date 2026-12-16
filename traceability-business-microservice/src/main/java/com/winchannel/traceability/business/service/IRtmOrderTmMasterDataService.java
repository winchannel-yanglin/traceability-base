package com.winchannel.traceability.business.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.winchannel.traceability.commons.domain.traceability.dto.PcWaitingCancelOrderDto;
import com.winchannel.traceability.commons.domain.traceability.dto.SaveRtmOrderMasterDataDto;
import com.winchannel.traceability.commons.domain.traceability.dto.SelectScanNoOutAndCanceledRtmOrderDTO;
import com.winchannel.traceability.commons.domain.traceability.dto.SelectCustomerGpsInfoDto;
import com.winchannel.traceability.commons.domain.traceability.dto.SelectWaitingCancelRtmOrderTmRequestDTO;
import com.winchannel.traceability.commons.domain.traceability.model.RtmOrderTmMasterData;
import com.winchannel.traceability.commons.response.ResponseResult;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author dyq
 * @since 2022-10-24
 */
public interface IRtmOrderTmMasterDataService extends IService<RtmOrderTmMasterData> {

    /**
     * 天猫订单待取消列表
     * @param selectWaitingCancelRtmOrderTmRequestDTO
     * @return
     */
    ResponseResult selectWaitingCancelRtmOrderTmMasterDataList(SelectWaitingCancelRtmOrderTmRequestDTO selectWaitingCancelRtmOrderTmRequestDTO);
    ResponseResult selectScanNoOutAndCanceledRtmOrderList(SelectScanNoOutAndCanceledRtmOrderDTO dto);

    /**
     * 同步rtm天猫订单整单待取消订单数据
     * @param saveRtmOrderMasterDataDto
     * @return
     */
    ResponseResult saveRtmOrderTmData(SaveRtmOrderMasterDataDto saveRtmOrderMasterDataDto);

    /**
     * 天猫订单待取消订单pc端点击取消
     * @param pcWaitingCancelOrderDto
     * @return
     */
    ResponseResult waitingCancelTmOrderToCancel(PcWaitingCancelOrderDto pcWaitingCancelOrderDto);

    /**
     * 21天自动收货成功
     * @param pcWaitingCancelOrderDto
     * @return
     */
    ResponseResult delay24CancelTmOrderToCancel(PcWaitingCancelOrderDto pcWaitingCancelOrderDto);

    /**
     * 获取服务商仓库信息
     * @param selectCustomerGpsInfoDto
     * @return
     */
    ResponseResult selectCustomerGpsInfo(SelectCustomerGpsInfoDto selectCustomerGpsInfoDto);


}
