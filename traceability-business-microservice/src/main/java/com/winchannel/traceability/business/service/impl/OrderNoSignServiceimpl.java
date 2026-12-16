package com.winchannel.traceability.business.service.impl;


import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.winchannel.traceability.business.mapper.OrderNoSignMapper;
import com.winchannel.traceability.business.service.OrderNoSignService;
import com.winchannel.traceability.business.util.UserUtil;
import com.winchannel.traceability.commons.domain.traceability.dto.OrderNoSignByOrderNoDto;
import com.winchannel.traceability.commons.domain.traceability.model.OrderNoSign;
import com.winchannel.traceability.commons.domain.user.model.User;
import com.winchannel.traceability.commons.response.ResponseResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * <p>
 * 服务实现类
 * </p>
 *
 * @author ljs
 * @since 2022-03-28
 */
@Service
@Slf4j
public class OrderNoSignServiceimpl extends ServiceImpl<OrderNoSignMapper, OrderNoSign> implements OrderNoSignService {

    @Override
    public ResponseResult orderNoSignByOrderNo(OrderNoSignByOrderNoDto orderNoSignByOrderNoDto)  {
        log.info("---------OrderNoSignServiceimpl------orderNoSignByOrderNo" + orderNoSignByOrderNoDto.getOrderNoList());
        List<String> orderNoListDto = orderNoSignByOrderNoDto.getOrderNoList();
        List<String> saveList = new ArrayList<>();
        User user = UserUtil.getCurrentUserData().getUser();
        if (!Objects.isNull(orderNoListDto) && !orderNoListDto.isEmpty()) {
            log.info("---------OrderNoSignServiceimpl------orderNoSignByOrderNo： orderNoListDto not null");
            QueryWrapper<OrderNoSign> orderNoSignQueryWrapper = new QueryWrapper();
            orderNoSignQueryWrapper.in("order_no", orderNoSignByOrderNoDto.getOrderNoList());
            List<OrderNoSign> orderNoSignList = this.list(orderNoSignQueryWrapper);
            if (!orderNoSignList.isEmpty()) {
                log.info("---------OrderNoSignServiceimpl------orderNoSignByOrderNo： orderNoSignList not null");
                List<String> orderNoList = orderNoSignList.stream().map(OrderNoSign::getOrderNo).collect(Collectors.toList());
                saveList = orderNoListDto.stream().filter(item -> !orderNoList.contains(item)).collect(Collectors.toList());
            } else {
                log.info("---------OrderNoSignServiceimpl------orderNoSignByOrderNo： orderNoSignList is null");
                saveList = orderNoListDto;
            }
            if (!saveList.isEmpty()) {
                saveList.forEach(x -> {
                    OrderNoSign orderNoSign = new OrderNoSign();
                    orderNoSign.setOrderNo(x);
                    orderNoSign.setCreatedBy(user.getCode());
                    this.save(orderNoSign);
                });
            }
        }
        return ResponseResult.seccess();
    }
}
