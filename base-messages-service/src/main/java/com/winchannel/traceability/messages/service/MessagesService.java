package com.winchannel.traceability.messages.service;

import com.winchannel.traceability.commons.domain.messages.dto.SendEmailDto;
import com.winchannel.traceability.commons.response.ResponseResult;

import javax.mail.MessagingException;

/**
 * @author liuhaowen
 * @Title:
 * @Package
 * @Description:
 * @date 2021/7/2810:41
 */
public interface MessagesService {

    ResponseResult sendEmailMessages(SendEmailDto sendEmailDto);
    ResponseResult sendEmailMessagesFile(SendEmailDto sendEmailDto) throws MessagingException;
}
