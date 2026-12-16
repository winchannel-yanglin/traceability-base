package com.winchannel.traceability.business.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.winchannel.traceability.commons.domain.traceability.dto.OrderNoSignByOrderNoDto;
import com.winchannel.traceability.commons.domain.traceability.model.OrderNoSign;
import com.winchannel.traceability.commons.response.ResponseResult;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author ljs
 * @since 2022-03-28
 */
public interface OrderNoSignService extends IService<OrderNoSign> {

    ResponseResult orderNoSignByOrderNo(OrderNoSignByOrderNoDto orderNoSignByOrderNoDto) ;
}
