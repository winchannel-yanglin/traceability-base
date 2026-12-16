package com.winchannel.traceability.business.controller;

import com.winchannel.traceability.business.feign.EmailService;
import com.winchannel.traceability.business.service.MailService;
import com.winchannel.traceability.business.service.TraceLableQrcodeService;
import com.winchannel.traceability.commons.domain.messages.dto.SendEmailDto;
import com.winchannel.traceability.commons.response.ResponseResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.text.SimpleDateFormat;
import java.util.Date;

@RestController
@Slf4j
@RequestMapping(value = "/api/traceability/mail")
@Api(tags = "邮件触发")
public class MailController {
    @Autowired
    MailService mailService;
    @Autowired
    TraceLableQrcodeService traceLableQrcodeService;
    @Resource
    EmailService emailService;
    @Value("${emailToUserErrorData}")
    private String emailToUserErrorData;
    /**
     * @throws
     * @Description: 上传邮件
     * @author ljs
     * @date 2021/9/26
     */
    @ApiOperation(value = "上传邮件附件", notes = "上传邮件附件", produces = "application/json")
    @PostMapping(value = "/uploadMail")
    public void uploadMail() {
        try {
            mailService.receive();
        } catch (Exception e) {
            log.error("uploadMail error :{},{} ",e.getMessage(),e);
        }
    }


    /**
     * @throws
     * @Description: 下载邮件附件存入数据库
     * @author ljs
     * @date 2021/9/26
     */
    @ApiOperation(value = "下载邮件附件存入数据库", notes = "下载邮件附件存入数据库", produces = "application/json")
    @PostMapping(value = "/downloadMail")
    public void downloadMail() {
        try {
            traceLableQrcodeService.downloadMail();
        } catch (Exception e) {
            log.error("downloadMail error"+e);
            log.error("downloadMail error start Email:");
            Date date = new Date();
            String strDateFormat = "yyyy-MM-dd";
            SimpleDateFormat sdf = new SimpleDateFormat(strDateFormat);
            String format = sdf.format(date);
            SendEmailDto sendEmailDto = new SendEmailDto();
            sendEmailDto.setMessageToUser(emailToUserErrorData);
            sendEmailDto.setMessageTitle("The QR and Label data format is wrong, and the attachment fails to read.");
            sendEmailDto.setMessageContent(format+",The QR and Label data format is wrong, and the attachment fails to read.");
            ResponseResult responseResult = emailService.sendEmailMessages(sendEmailDto);
            log.error("downloadMail error end Email:"+responseResult);
            e.printStackTrace();
        }
    }

}
