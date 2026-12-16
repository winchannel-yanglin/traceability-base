package com.winchannel.traceability.business.feign;

import com.winchannel.traceability.commons.constant.BusinessCode;
import com.winchannel.traceability.commons.constant.Constant;
import com.winchannel.traceability.commons.domain.login.dto.CaculateDistanceDto;
import com.winchannel.traceability.commons.domain.user.dto.CustomerInfoDto;
import com.winchannel.traceability.commons.domain.user.model.CustomerGps;
import com.winchannel.traceability.commons.response.ResponseResult;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * @author liuhaowen
 * @Title:
 * @Package
 * @Description: 通过openFeign调用用户服务获取用户信息
 * @date 2021/6/716:09
 */
@FeignClient(value = "basis-microservice",fallback = UserInfoService.UserInfoServiceFeignFallback.class)
public interface UserInfoService {

    @PostMapping("/api/traceability/user/getUserByCustCode/{custCode}")
    ResponseResult getUserByCustCode(@PathVariable("custCode") String custCode);

    @PostMapping("/api/traceability/user/getBaseCustomerGpsById/{customerGpsId}")
    ResponseResult getBaseCustomerGpsById(@PathVariable("customerGpsId") Integer customerGpsId);

    @PostMapping("/api/traceability/user/getCustomerInfoByCustCode/{custCode}")
    ResponseResult getCustomerInfoByCustCode(@PathVariable("custCode") String custCode);

    @PostMapping("/api/traceability/user/getCustomerInfoListPage")
    ResponseResult getCustomerInfoListPage(@RequestBody CustomerInfoDto customerInfoDto);

    @PostMapping("/api/traceability/user/getCustomerInfoByParentCode/{custCode}")
    ResponseResult getCustomerInfoByParentCode(@PathVariable("custCode") String custCode);

    @PostMapping("/api/traceability/user/getCustomerInfoByRtmPlant/{rtmPlant}")
    ResponseResult getCustomerInfoByRtmPlant(@PathVariable("rtmPlant") String rtmPlant);

    @PostMapping("/api/traceability/user/getUserByCustId/{id}")
    ResponseResult getUserByCustId(@PathVariable("id") Integer id);

    /**
     * 根据sap用户编码获取GPS相关信息
     * @param caculateDistanceDto
     * @return
     */
    @PostMapping(value = "/api/traceability/user/getCustomerGpsByCustCode")
    ResponseResult<CustomerGps> getCustomerGpsByCustCode(@RequestBody CaculateDistanceDto caculateDistanceDto);


    @Component
    class UserInfoServiceFeignFallback implements UserInfoService {

        @Override
        public ResponseResult getUserByCustCode(String custCode) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2038);
        }

        @Override
        public ResponseResult getBaseCustomerGpsById(Integer customerGpsId) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2038);
        }

        @Override
        public ResponseResult getCustomerInfoByCustCode(String custCode) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2038);
        }

        @Override
        public ResponseResult getCustomerInfoListPage(CustomerInfoDto customerInfoDto) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2038);
        }

        @Override
        public ResponseResult getCustomerInfoByParentCode(@PathVariable("custCode") String custCode) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2038);
        }

        @Override
        public ResponseResult getCustomerInfoByRtmPlant(@PathVariable("rtmPlant") String rtmPlant) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2038);
        }

        @Override
        public ResponseResult getUserByCustId(@PathVariable("id") Integer id) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2038);
        }

        @Override
        public ResponseResult<CustomerGps> getCustomerGpsByCustCode(@RequestBody CaculateDistanceDto caculateDistanceDto) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, Constant.MESSAGE.CODE_2038);
        }
    }
}
