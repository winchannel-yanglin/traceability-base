package com.winchannel.traceability.basis.service;

import com.winchannel.traceability.commons.domain.login.dto.CaculateDistanceDto;
import com.winchannel.traceability.commons.domain.login.dto.LoginDto;
import com.winchannel.traceability.commons.domain.login.dto.PositioningTimelinessDto;
import com.winchannel.traceability.commons.domain.user.model.CustomerGps;
import com.winchannel.traceability.commons.response.ResponseResult;

/**
 * @author liuhaowen
 * @Title:
 * @Package
 * @Description: 用户登录退出接口
 * @date 2021/4/2615:45
 */
public interface LoginService {

    ResponseResult userLogin(LoginDto loginDto);
    ResponseResult userLoginOut(String userCode);;
    ResponseResult loginForB2B(String code);
    ResponseResult caculateDistance(CaculateDistanceDto caculateDistanceDto);

    ResponseResult positioningTimeliness(PositioningTimelinessDto positioningTimelinessDto);

    ResponseResult caculateDistancenew(CaculateDistanceDto caculateDistanceDto);

    ResponseResult positioningTimelinessNew(PositioningTimelinessDto positioningTimelinessDto);

    ResponseResult<CustomerGps> getCustomerGpsByCustCode(CaculateDistanceDto caculateDistanceDto);
}
