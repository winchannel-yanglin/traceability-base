package com.winchannel.traceability.messages.controller;

import com.winchannel.traceability.commons.domain.messages.dto.SendEmailDto;
import com.winchannel.traceability.commons.response.ResponseResult;
import com.winchannel.traceability.messages.service.MessagesService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.mail.MessagingException;
import java.util.Date;

/**
 * @author liuhaowen
 * @Title:
 * @Package
 * @Description:
 * @date 2021/7/2810:47
 */
@RestController
@Slf4j
@RequestMapping(value = "/api/traceability/emailMessages")
@Api(tags = "邮件发送消息接口")
public class EmailMessagesController {

    @Resource
    MessagesService messagesService;

    @ApiOperation(value="发送邮件接口", notes="发送邮件接口",produces = "application/json")
    @PostMapping(value = "/sendEmailMessages")
    public ResponseResult sendEmailMessages(@RequestBody SendEmailDto sendEmailDto) throws MessagingException {

        try {
            ResponseResult responseResult = messagesService.sendEmailMessages(sendEmailDto);
            return responseResult;
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseResult.error();
        }
    }
    @ApiOperation(value="发送邮件接口", notes="发送邮件接口",produces = "application/json")
    @PostMapping(value = "/sendEmailMessagesFile")
    public ResponseResult sendEmailMessagesFile(@RequestBody SendEmailDto sendEmailDto) throws MessagingException {

        try {
            ResponseResult responseResult = messagesService.sendEmailMessagesFile(sendEmailDto);
            return responseResult;
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseResult.error();
        }
    }
}
