package com.winchannel.traceability.messages.exception;

import com.winchannel.traceability.commons.response.ResponseResult;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;

/**
 * @author liuhaowen
 * @Title:
 * @Package
 * @Description: 统一异常处理
 * @date 2021/4/2710:14
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(Exception.class)
    @ResponseBody
    public ResponseResult error(Exception e){
        e.printStackTrace();
        return ResponseResult.error();
    }
}
