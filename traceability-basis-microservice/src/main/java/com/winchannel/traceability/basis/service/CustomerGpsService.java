package com.winchannel.traceability.basis.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.winchannel.traceability.commons.domain.traceability.dto.CustomerGpsDto;
import com.winchannel.traceability.commons.domain.traceability.dto.SelectCustomerGpsListDto;
import com.winchannel.traceability.commons.domain.traceability.dto.UpdateCustomerGpsByIdDto;
import com.winchannel.traceability.commons.domain.traceability.vo.CustomerGpsCommonVo;
import com.winchannel.traceability.commons.domain.user.dto.UserBaseDto;
import com.winchannel.traceability.commons.domain.user.model.CustomerGps;
import com.winchannel.traceability.commons.response.ResponseResult;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

/**
 * @author liuhaowen
 * @Title:
 * @Package
 * @Description:
 * @date 2021/5/1217:04
 */
public interface CustomerGpsService extends IService<CustomerGps> {
    CustomerGps getBaseCustomerGpsById(Integer customerGpsId);

    ResponseResult uploadQGps(MultipartFile multipartFile) throws IOException;

    ResponseResult selectCustomerGpsList(SelectCustomerGpsListDto selectCustomerGpsListDto) throws JsonProcessingException;

    ResponseResult updateCustomerGpsById(UpdateCustomerGpsByIdDto UpdateCustomerGpsByIdDto) throws JsonProcessingException;

    void downloadGps() throws IOException;

    ResponseResult addCustomerinfoAndGps(CustomerGpsDto customerGpsDto);

    /**
     * 服务商仓库根据ID进行删除
     * @param id
     * @return
     */
    ResponseResult deleteCustomerGpsById(Integer id);

    public void downloadCustomerGpsFileTemplateFile(String userType);

    ResponseResult selectRelOrSpCustomerGpsList(SelectCustomerGpsListDto selectCustomerGpsListDto);

    ResponseResult uploadRelCustomerinfoAndGps(MultipartFile multipartFile, String Type) throws IOException ;
    ResponseResult uploadSpCustomerinfoAndGps(MultipartFile multipartFile, String Type) throws IOException ;

    ResponseResult<CustomerGpsCommonVo> selectCustomerinfoAndGpsDetail(Integer id);

    ResponseResult updateCustomerinfoAndGps(UpdateCustomerGpsByIdDto updateCustomerGpsByIdDto);

    ResponseResult findGpsLonLanByaddress(String address);

    ResponseResult addUser(List<UserBaseDto> userList);
}
