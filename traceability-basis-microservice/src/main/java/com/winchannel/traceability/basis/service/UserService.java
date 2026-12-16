package com.winchannel.traceability.basis.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.winchannel.traceability.commons.domain.traceability.vo.TraceCustomerInfoVo;
import com.winchannel.traceability.commons.domain.user.dto.UserMasterDto;
import com.winchannel.traceability.commons.domain.user.dto.UserPasswordDto;
import com.winchannel.traceability.commons.domain.user.model.User;
import com.winchannel.traceability.commons.domain.user.vo.UserPageVo;
import com.winchannel.traceability.commons.response.ResponseResult;

import java.util.List;

/**
 * @author liuhaowen
 * @Title:
 * @Package
 * @Description:
 * @date 2021/4/2517:20
 */
public interface UserService extends IService<User> {

    ResponseResult synchronizationUser(List<UserMasterDto> userMasterDto);

    User getUserByMobile(String mobile);
    IPage<UserPageVo> getUserListPage(Page page, String query) throws JsonProcessingException;

    User getUserByCode(String code);
    User getUserByCustCode(String custCode);
    ResponseResult updateUserPassword(UserPasswordDto userPasswordDto) throws JsonProcessingException;

    ResponseResult getUserRoleByUserId(Integer userId);
    ResponseResult getUserRoleByUserCode(String userCode);

    void synchronizationUserTiming();
    ResponseResult saveOrUpdateUser(User user);

    List<User> getUserByCustId(Integer custId);

    ResponseResult saveOrUpdateUserNew(User user);

    /**
     * 接收RTM推送的新注册门店
     * @param syncPoiInfoList
     * @return
     */
    ResponseResult receiveRtmPoiInfo(List<TraceCustomerInfoVo> syncPoiInfoList);

    /**
     * 密码加密更新
     */
    void encryptPassword();

}
