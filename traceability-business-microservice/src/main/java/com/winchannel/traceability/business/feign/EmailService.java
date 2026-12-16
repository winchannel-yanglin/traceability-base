package com.winchannel.traceability.business.feign;

import com.winchannel.traceability.business.config.FeignSupportConfig;
import com.winchannel.traceability.commons.constant.BusinessCode;
import com.winchannel.traceability.commons.constant.Constant;
import com.winchannel.traceability.commons.domain.messages.dto.SendEmailDto;
import com.winchannel.traceability.commons.response.ResponseResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.PostMapping;

/**
 * @author liuhaowen
 * @Title:
 * @Package
 * @Description:
 * @date 2021/7/2811:25
 */
@FeignClient(value = "messages-service",configuration = FeignSupportConfig.class,fallback = EmailService.EmailServiceFeignFallBack.class)
public interface EmailService {

    @PostMapping(value = "/api/traceability/emailMessages/sendEmailMessages")
    ResponseResult sendEmailMessages(SendEmailDto sendEmailDto);


    @PostMapping(value = "/api/traceability/emailMessages/sendEmailMessagesFile")
    ResponseResult sendEmailMessagesFile(SendEmailDto sendEmailDto);

    @Component
    class  EmailServiceFeignFallBack implements EmailService {

        @Override
        public ResponseResult sendEmailMessages(SendEmailDto sendEmailDto) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_500, Constant.MESSAGE.CODE_2047);
        }

        @Override
        public ResponseResult sendEmailMessagesFile(SendEmailDto sendEmailDto) {
            return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_500, Constant.MESSAGE.CODE_2047);
        }
    }
}
