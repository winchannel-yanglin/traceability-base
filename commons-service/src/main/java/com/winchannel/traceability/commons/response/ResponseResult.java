package com.winchannel.traceability.commons.response;

import com.winchannel.traceability.commons.constant.BusinessCode;
import com.winchannel.traceability.commons.constant.Constant;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @ Author     ：lhw
 * @ Date       ：Created in 7:42 2021/3/30
 * @ Description：统一返回类
 * @ Modified By：
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ResponseResult<T> {
    private  boolean result = Constant.RESULT.TRUE;
    private Integer code= BusinessCode.CODE_OK;
    private String msg=Constant.MESSAGE.MES_SUCCESS;
    private T data;


    public ResponseResult(boolean result, Integer code, String msg) {
        this(result,code, msg, null);
    }
    public ResponseResult(T data) {
        this.data=data;
    }


    /**
     * @Description: 无信息返回成功
     * @throws
     * @author liuhaowen
     * @date 2021/4/27 10:17
     */
    public static ResponseResult seccess(){
        ResponseResult responseResult=new ResponseResult();
        responseResult.setResult(Constant.RESULT.TRUE);
        responseResult.setCode(BusinessCode.CODE_OK);
        responseResult.setData(null);
        responseResult.setMsg(Constant.MESSAGE.MES_SUCCESS);
        return responseResult;
    }
    /**
     * @Description: 无信息返回成功
     * @throws
     * @author liuhaowen
     * @date 2021/4/27 10:17
     */
    public static ResponseResult seccess(Object data){
        ResponseResult responseResult=new ResponseResult();
        responseResult.setResult(Constant.RESULT.TRUE);
        responseResult.setCode(BusinessCode.CODE_OK);
        responseResult.setData(data);
        responseResult.setMsg(Constant.MESSAGE.MES_SUCCESS);
        return responseResult;
    }

    /**
    * @Description: 错误返回
    * @throws
    * @author liuhaowen
    * @date 2021/4/27 10:17
    */
    public static ResponseResult error(){
        ResponseResult responseResult=new ResponseResult();
        responseResult.setResult(Constant.RESULT.FALSE);
        responseResult.setCode(BusinessCode.CODE_500);
        responseResult.setData(null);
        responseResult.setMsg(Constant.MESSAGE.ERROR);
        return responseResult;
    }

    /**
     * @Description: 错误返回
     * @throws
     * @author liuhaowen
     * @date 2021/4/27 10:17
     */
    public static ResponseResult error(String msg,Object Data){
        ResponseResult responseResult=new ResponseResult();
        responseResult.setResult(Constant.RESULT.FALSE);
        responseResult.setCode(BusinessCode.CODE_NO);
        responseResult.setData(Data);
        responseResult.setMsg(msg);
        return responseResult;
    }

    /**
     * 错误返回
     * @param msg
     * @param Data
     * @return
     */
    public static ResponseResult error(int code,String msg,Object Data){
        ResponseResult responseResult=new ResponseResult();
        responseResult.setResult(Constant.RESULT.FALSE);
        responseResult.setCode(code);
        responseResult.setData(Data);
        responseResult.setMsg(msg);
        return responseResult;
    }


    /**
     * @Description: 错误返回
     * @throws
     * @author liuhaowen
     * @date 2021/4/27 10:17
     */
    public static ResponseResult error(String msg){
        ResponseResult responseResult=new ResponseResult();
        responseResult.setResult(Constant.RESULT.FALSE);
        responseResult.setCode(BusinessCode.CODE_NO);
        responseResult.setData(null);
        responseResult.setMsg(msg);
        return responseResult;
    }


    /**
     * @Description: 认证失败
     * @throws
     * @author liuhaowen
     * @date 2021/4/27 10:17
     */
    public static ResponseResult errorUnAuth(){
        ResponseResult responseResult=new ResponseResult();
        responseResult.setResult(Constant.RESULT.FALSE);
        responseResult.setCode(BusinessCode.CODE_501);
        responseResult.setData(null);
        responseResult.setMsg(Constant.MESSAGE.ERRORUNAUTH);
        return responseResult;
    }

    /**
     * @Description: 无信息返回成功
     * @throws
     * @author liuhaowen
     * @date 2021/4/27 10:17
     */
    public static ResponseResult seccess(int code,Object data){
        ResponseResult responseResult=new ResponseResult();
        responseResult.setResult(Constant.RESULT.TRUE);
        responseResult.setCode(code);
        responseResult.setData(data);
        responseResult.setMsg(Constant.MESSAGE.MES_SUCCESS);
        return responseResult;
    }
    /**
      * 成功时调用
      * @param data
       * @param <T>
       * @return
    */
    public static <T> ResponseResult<T> success(T data){
        return  new ResponseResult<T>(data);
    }

    /**
     * 失败时调用
     * @param data
     * @param <T>
     * @return
     */
    public static <T> ResponseResult<T> dafaultError(T data){
        return new ResponseResult<T>(Constant.RESULT.FALSE,BusinessCode.CODE_500,Constant.MESSAGE.ERROR,data);
    }

}
