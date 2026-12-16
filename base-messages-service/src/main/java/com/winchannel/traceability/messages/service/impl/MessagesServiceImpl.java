package com.winchannel.traceability.messages.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.winchannel.traceability.commons.domain.messages.dto.SendEmailDto;
import com.winchannel.traceability.commons.domain.messages.model.BaseMessages;
import com.winchannel.traceability.commons.response.ResponseResult;
import com.winchannel.traceability.messages.mapper.MessagesMapper;
import com.winchannel.traceability.messages.service.MessagesService;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.xssf.usermodel.XSSFCell;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import javax.mail.MessagingException;
import javax.mail.internet.MimeMessage;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * @author liuhaowen
 * @Title:
 * @Package
 * @Description:
 * @date 2021/7/2810:44
 */
@Service
@Slf4j
public class MessagesServiceImpl extends ServiceImpl<MessagesMapper, BaseMessages> implements MessagesService {

    @Resource
    JavaMailSender javaMailSender;



    @Value("${spring.mail.username}")
    private String username;

    @Resource
    private JavaMailSenderImpl mailSender;

    @Override
    public ResponseResult sendEmailMessages(SendEmailDto sendEmailDto) {
        try {

            // 构建一个邮件对象
            SimpleMailMessage message = new SimpleMailMessage();
            // 设置邮件主题
            message.setSubject(sendEmailDto.getMessageTitle());
            // 设置邮件发送者，这个跟application.yml中设置的要一致
            message.setFrom(username);
            // 设置邮件接收者，可以有多个接收者，中间用逗号隔开，以下类似
            // message.setTo("10*****16@qq.com","12****32*qq.com");
            message.setTo(sendEmailDto.getMessageToUser().split(","));
            // 设置邮件抄送人，可以有多个抄送人
            if(!"".equals(sendEmailDto.getCc())&&sendEmailDto.getCc()!=null){
                message.setCc(sendEmailDto.getCc());
            }
            // 设置邮件发送日期
            message.setSentDate(new Date());
            // 设置邮件的正文
            message.setText(sendEmailDto.getMessageContent());
            // 发送邮件
            javaMailSender.send(message);
            BaseMessages baseMessages= new BaseMessages();
            baseMessages.setMessageCc(sendEmailDto.getCc());
            baseMessages.setMessageContent(sendEmailDto.getMessageContent());
            baseMessages.setMessageTitle(sendEmailDto.getMessageTitle());
            baseMessages.setMessageToUser(sendEmailDto.getMessageToUser());
            baseMapper.insert(baseMessages);

            return ResponseResult.seccess();

        } catch (MailException e) {
            log.info("邮件发送失败");
            e.printStackTrace();
            return ResponseResult.error();
        }
    }

    @Override
    public ResponseResult sendEmailMessagesFile(SendEmailDto sendEmailDto) throws MessagingException {


        try {
            String excel = getExcel(sendEmailDto);
            File file = new File(excel);

            //复杂邮件
            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper messageHelper = new MimeMessageHelper(mimeMessage,true);
            messageHelper.setFrom(username);
            messageHelper.setTo(sendEmailDto.getMessageToUser().split(","));
            messageHelper.setSubject(sendEmailDto.getMessageTitle());
            messageHelper.setText(sendEmailDto.getMessageContent());
            messageHelper.addAttachment(excel, file);
            mailSender.send(mimeMessage);
            file.delete();
            return ResponseResult.seccess();
        } catch (MessagingException e) {
            log.info("邮件发送失败");
            e.printStackTrace();
            return ResponseResult.error();
        }
    }

    public String getExcel(SendEmailDto sendEmailDto){
        //创建工作簿
        XSSFWorkbook xssfWorkbook = new XSSFWorkbook();
        createMissingQrCodeSheet(xssfWorkbook,sendEmailDto);
        createMissingBarCodeSheet(xssfWorkbook,sendEmailDto);
        createMissingQrCodeLabelSheet(xssfWorkbook,sendEmailDto);
        //临时文件路径/文件名
        DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        Date date = new Date();
        String downloadPath = "Missing_Master_Data_"+dateFormat.format(date)+".xlsx";
        OutputStream outputStream = null;
        try {
            outputStream = new FileOutputStream(downloadPath);
            xssfWorkbook.write(outputStream);
            outputStream.flush();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try {
                if(outputStream != null) {
                    outputStream.close();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        return downloadPath;
    }

    /**
     * 创建QRCode缺失sheet
     * @param xssfWorkbook
     * @param sendEmailDto
     */
    public void createMissingQrCodeSheet(XSSFWorkbook xssfWorkbook,SendEmailDto sendEmailDto){
        //创建工作表
        XSSFSheet sheet = xssfWorkbook.createSheet();
        xssfWorkbook.setSheetName(0,"Missing QrCode");
        //创建表头
        XSSFRow head = sheet.createRow(0);
        String[] heads = {"qrCode"};
        XSSFCell cell = head.createCell(0);
        cell.setCellValue(heads[0]);
        if(sendEmailDto.getMissQrList().size()>0){
            for (int i = 0;i <= sendEmailDto.getMissQrList().size()-1;i++) {
                //创建行,从第二行开始，所以for循环的i从1开始取
                XSSFRow row = sheet.createRow(i+1);
                //创建单元格，并填充数据
                XSSFCell cellRow = row.createCell(0);
                cellRow.setCellValue(sendEmailDto.getMissQrList().get(i).getQrCode());
            }
        }

    }


    /**
     * 创建BarCode缺失sheet
     * @param xssfWorkbook
     * @param sendEmailDto
     */
    public void createMissingBarCodeSheet(XSSFWorkbook xssfWorkbook,SendEmailDto sendEmailDto){
        //创建工作表
        XSSFSheet sheet = xssfWorkbook.createSheet();
        xssfWorkbook.setSheetName(1,"Missing BarCode");
        //创建表头
        XSSFRow head = sheet.createRow(0);
        String[] heads = {"barCode"};
        XSSFCell cell = head.createCell(0);
        cell.setCellValue(heads[0]);
        if(sendEmailDto.getMissBarList().size()>0){
            for (int i = 0;i <= sendEmailDto.getMissBarList().size()-1;i++) {
                //创建行,从第二行开始，所以for循环的i从1开始取
                XSSFRow row = sheet.createRow(i+1);
                //创建单元格，并填充数据
                XSSFCell cellRow = row.createCell(0);
                cellRow.setCellValue(sendEmailDto.getMissBarList().get(i).getBeadBarcode());
            }
        }

    }

    /**
     * 创建BarCode缺失sheet
     * @param xssfWorkbook
     * @param sendEmailDto
     */
    public void createMissingQrCodeLabelSheet(XSSFWorkbook xssfWorkbook,SendEmailDto sendEmailDto){
        //创建工作表
        XSSFSheet sheet = xssfWorkbook.createSheet();
        xssfWorkbook.setSheetName(2,"Missing QrCode Mapping Label");
        //创建表头
        XSSFRow head = sheet.createRow(0);
        String[] heads = {"QrCode"};
        XSSFCell cell = head.createCell(0);
        cell.setCellValue(heads[0]);
        if(sendEmailDto.getMissQrAndLabelList().size()>0){
            for (int i = 0;i <= sendEmailDto.getMissQrAndLabelList().size()-1;i++) {
                //创建行,从第二行开始，所以for循环的i从1开始取
                XSSFRow row = sheet.createRow(i+1);
                //创建单元格，并填充数据
                XSSFCell cellRow = row.createCell(0);
                cellRow.setCellValue(sendEmailDto.getMissQrAndLabelList().get(i).getQrCode());
            }
        }
    }
}
