package com.winchannel.traceability.business.exception;

import com.winchannel.traceability.commons.constant.BusinessCode;
import com.winchannel.traceability.commons.constant.Constant;
import com.winchannel.traceability.commons.response.ResponseResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;

/**
 * @author liuhaowen
 * @Title:
 * @Package
 * @Description: 统一异常处理（controller中不能try\catch出现则无法进行日志错误信息拦截）
 * @date 2021/4/2710:14
 */
@ControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    /**
     * @throws
     * @Description: 拦截注解校验异常
     * @author ljs
     * @date 2021/5/18
     */
    @ExceptionHandler(value = {Throwable.class, MethodArgumentNotValidException.class})
    @ResponseBody
    public ResponseResult methodArgumentNotValidException(MethodArgumentNotValidException exception) {
        BindingResult result = exception.getBindingResult();
        String message = "";
        if (result.hasErrors()) {
            List<ObjectError> errors = result.getAllErrors();
            if (errors != null) {
                errors.forEach(p -> {
                    FieldError fieldError = (FieldError) p;
                    log.error("Data check failure : object{" + fieldError.getObjectName() + "},field{" + fieldError.getField() +
                            "},errorMessage{" + fieldError.getDefaultMessage() + "}");

                });
                if (errors.size() > 0) {
                    FieldError fieldError = (FieldError) errors.get(0);
                    message = fieldError.getDefaultMessage();
                }
            }
        }
        return new ResponseResult(Constant.RESULT.FALSE, BusinessCode.CODE_NO, message);
    }


    @ExceptionHandler(Exception.class)
    @ResponseBody
    public ResponseResult error(Exception e){
        e.printStackTrace();
        log.error("exception:{}",e.getMessage(),e);
        return ResponseResult.error();
    }

    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseBody
    public ResponseResult error(IllegalArgumentException e){
        ResponseResult result = new ResponseResult();
        log.error(e.getMessage(),e);
        result.setCode(10000);
        result.setMsg(e.getMessage());
        return result;
    }

    @ExceptionHandler(BusinessException.class)
    @ResponseBody
    public ResponseResult error(BusinessException e){
        ResponseResult result = new ResponseResult();
        log.error(e.getMessage(),e);
        result.setCode(e.getErrorCode());
        result.setMsg(e.getMessage());
        return result;
    }
}
