package com.winchannel.traceability.commons.constant;

import io.swagger.annotations.ApiModelProperty;


public final class BusinessCode {
 
    @ApiModelProperty("成功")
    public static final int CODE_OK = 0;
    @ApiModelProperty("失败")
    public static final int CODE_NO= -1;
    @ApiModelProperty("登录凭证无效")
    public static final int CODE_401= 401;
    @ApiModelProperty("服务器内部错误")
    public static final int CODE_500 = 500;
    @ApiModelProperty("登录凭证无效")
    public static final int CODE_501 = 501;
    @ApiModelProperty("服务器内部错误")
    public static final int CODE_1001 = 1001;
    @ApiModelProperty("登录凭证无效")
    public static final int CODE_1002 = 1002;


    @ApiModelProperty("没有权限")
    public static final int CODE_1003 = 1003;
    @ApiModelProperty("账号无效")
    public static final int CODE_1004 = 1004;
    @ApiModelProperty("密码错误")
    public static final int CODE_1005 = 1005;
    @ApiModelProperty("账号未启用")
    public static final int CODE_1006 = 1006;
    @ApiModelProperty("参数无效")
    public static final int CODE_1007 = 1007;
    @ApiModelProperty("未定义的API")
    public static final int CODE_1009 = 1009;
    @ApiModelProperty("该账号已存在")
    public static final int CODE_1013 = 1013;
    @ApiModelProperty("token参数为空")
    public static final int CODE_1014 = 1014;
    @ApiModelProperty("操作被禁止")
    public static final int CODE_1015 = 1015;
    @ApiModelProperty("重置密码发送验证码，用户名为空")
    public static final int CODE_1016 = 1016;
    @ApiModelProperty("密码和确认密码不相同")
    public static final int CODE_1017 = 1017;
    @ApiModelProperty("密码须为6~20位字母加数字")
    public static final int CODE_1018 = 1018;
    @ApiModelProperty("请输入手机号")
    public static final int CODE_1019 = 1019;


    @ApiModelProperty("上传图片格式不正确*")
    public static final int CODE_100016 = 100016;
    @ApiModelProperty("上传图片是失败*")
    public static final int CODE_100017 = 100017;
    @ApiModelProperty("图片大小超过限制*")
    public static final int CODE_100018= 100018;
    @ApiModelProperty("图片名称不能为空*")
    public static final int CODE_100019= 100019;
    @ApiModelProperty("图片不能为空*")
    public static final int CODE_100020= 100020;

    @ApiModelProperty("邀请码不存在")
    public static final int CODE_2001= 2001;
    @ApiModelProperty("未查询到相应的批发商信息")
    public static final int CODE_2002= 2002;
    @ApiModelProperty("统一社会信用代码已经注册")
    public static final int CODE_2003= 2003;
    @ApiModelProperty("已进行过二次上传，请耐心等待审核结果")
    public static final int CODE_2004= 2004;
    @ApiModelProperty("参数错误！")
    public static final int CODE_2005= 2005;
    @ApiModelProperty("用户不存在！")
    public static final int CODE_2006= 2006;
    @ApiModelProperty("角色不存在！")
    public static final int CODE_2007= 2007;


    @ApiModelProperty("三方接口返回状态码")
    public static final int CODE_200= 200;

    @ApiModelProperty("请求渠道错误")
    public static final int CODE_6001= 6001;

    @ApiModelProperty("订单号不能为空")
    public static final int CODE_6002= 6002;

    @ApiModelProperty("条形码不能为空")
    public static final int CODE_6003= 6003;

    @ApiModelProperty("token校验失败")
    public static final int CODE_6004= 6004;

}
