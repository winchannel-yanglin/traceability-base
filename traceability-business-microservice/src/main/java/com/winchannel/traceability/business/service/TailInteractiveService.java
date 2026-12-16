package com.winchannel.traceability.business.service;

import com.winchannel.traceability.commons.domain.traceability.dto.CdcAfterSaleReturnForm;
import com.winchannel.traceability.commons.domain.traceability.dto.OrderStatusForm;
import com.winchannel.traceability.commons.response.ResponseResult;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * @author renlf
 * @Description
 * @Date 2022/5/26
 **/

@Service
public interface TailInteractiveService {


    public String getTailToken();
    public Boolean updateZWYOrderNo(String orderNo,String status);




    ResponseResult updateOrderStatusToRtm(OrderStatusForm orderStatusForm);
    Boolean updateOrderStatusToZwy(OrderStatusForm orderStatusForm);

    Boolean toRtm(OrderStatusForm orderStatusForm);
    Boolean toRtmJD(OrderStatusForm orderStatusForm);
    //天猫错误取消订单同步到rtm中
    Boolean toRtmTmOrder(OrderStatusForm orderStatusForm);

    /**
     * 中外运售后退货同步
     * @param cdcAfterSaleReturnForm
     * @return
     */
    ResponseResult syncAfterSaleReturnToZwy(CdcAfterSaleReturnForm cdcAfterSaleReturnForm);

}
