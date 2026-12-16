package com.winchannel.traceability.commons.constant;

import io.swagger.annotations.ApiModelProperty;

/**
 * @author liuhaowen
 * @Title:
 * @Package
 * @Description: 静态常量
 * @date 2021/4/2318:21
 */
public class Constant {

    // redis生成唯一code前缀路径
    public static String UNIQUE="unique:";
    // 用户登录生成jwt，保存到redis路径前缀
    public static String USER_TOKEN="user_token:";
    // 用户登录信息，保存到redis路径前缀
    public static String USER_CODE="user_code:";
    // 字典数据缓存到redis路径
    public static String DICT="dict:";
    // 定位时效性前缀
    public static String POSITIONING_TIMELINESS="positioning_timeliness:";
    // 固特异官网
    public static String GOODYEARURL="https://www.goodyear.com.cn";
    // 邮件title
    public static String EMAILTITLE="URL doesn’t exist for pattern or SKU";
    //同步mater数据title
    public static String MATERTITLE="The amount of data in the file does not match the file name";
    //同步数据条数推送
    public static String SYNCNUMTITLE="Daily data synchronization quantity Email push";
    // 邮件接收人
    public static String EMAILTOUSER="973462540@qq.com,liuhaowen@winchannel.net";

    //链接外运SFTP出错，请查看
    public static String SINATIONSSFTPERROR="Link sinatrons SFTP error or File format error, please check!";

    // 距离上限
    public static double DISTANCELIMIT=2500;//5000;
    /**
     * 返回值result：true or false
     */
    public static class RESULT{
        public static final  boolean TRUE=true;
        public static final  boolean FALSE=false;
    }

    /**
     * 用户状态值设置
     */
    public static class USER_STATUS{
        // 正常
        public static final  Integer EFFECT=1;
        // 不正常
        public static final  Integer NOT_EFFECT=0;
    }
    /**
     * 删除
     */
    public static class IS_DELETED{
        // 删除
        public static final  Integer DELETED=1;
        // 未删除
        public static final  Integer NOT_DELETED=0;
    }

    /**
     * 消息返回
     */
    public static class MESSAGE{
        public static final  String MES_SUCCESS="操作成功！";
        public static final  String  MES_FAIL="操作失败！";
        public static final  String  ERROR="数据存在问题，请联系技术团队帮您解决。";
        public static final  String  ERRORUNAUTH="认证失败！";
        public static final String CODE_500 = "系统开小差，请稍后重试！";
        public static final String CODE_1003 = "原密码输入错误,请重新输入！";
        public static final String CODE_1004 = "账号不能为空！";
        public static final String CODE_1005 = "密码不能为空！";
        public static final String CODE_1006 = "手机号已存在！";
        public static final String CODE_10051 = "密码错误！";
        public static final String CODE_2005 = "参数错误！";
        public static final String CODE_2006 = "用户不存在！";
        public static final String CODE_2007 = "角色不存在！";
        public static final String CODE_2008 = "二维码不存在且无法处理!";
        public static final String CODE_2009 = "该商品已被记录为售出状态,不可进行二次扫描!";
        public static final String CODE_2010 = "二维码hash值不正确!";
        public static final String CODE_2011 = "您扫的条形码不存在,请核对!";
        public static final String CODE_2012 = "您扫描的二维码格式不正确,请核对!";
        public static final String CODE_2013 = "您扫描的发货单号不存在,请核对!";
        public static final String CODE_2014 = "服务商不存在!";
        public static final String CODE_2015 = "您扫描的二维码已出库,请核对!";
        public static final String CODE_2016 = "您扫描的条形码已出库,请核对!";
        public static final String CODE_2017 = "登录人身份与操作不符!";
        public static final String CODE_2019 = "仓库不存在! 请联系管理员.";
        public static final String CODE_2020 = "仓库与登录人不匹配!";
        public static final String CODE_2021 = "发货单号不能为空!";
        public static final String CODE_2022 = "服务商名称不存在!";
        public static final String CODE_2024 = "服务商不能为空";
        public static final String CODE_2025 = "服务商名称不能为空";
        public static final String CODE_2026 = "条形码与登录人不匹配! 不可替换二维码.";
        public static final String CODE_2027 = "重复数据,请检查!\";（请截屏上报！）";
        public static final String CODE_2028 = "二维码不存在!";
        public static final String CODE_2029 = "条形码不可为空!";
        public static final String CODE_2030 = "该运单已扫描";
        public static final String CODE_2031 = "sap调用返回错误! 请截屏上报.";
        public static final String CODE_2032 = "二维码已使用！";
        public static final String CODE_2033 = "您扫描的轮胎没有收货,请您先收货再进行售出";
        public static final String CODE_2036 = "你扫描的二维码未入库,请先操作入库!";
        public static final String CODE_2037 = "你扫描的二维码与轮胎未关联!";
        public static final String CODE_2038 = "Feign call basis-microservice fail. Please try again or contact the administrator.";
        public static final String CODE_2039 = "服务商与发货单号不符!";
        public static final String CODE_2040 = "您未扫描任何记录!";
        public static final String CODE_2041 = "您扫描的二维码已出库,不可进行二次出库!";
        public static final String CODE_2042 = "发货单与登录人不匹配!";
        public static final String CODE_2043 = "hash值对应关系不存在!";
        public static final String CODE_2044 = "二维码不可为空!";
        public static final String CODE_2045 = "仓库id不可为空!";
        public static final String CODE_2046 = "发货单号不可为空!";
        public static final String CODE_2047 = "Feign call file-microservice fail. Please try again or contact the administrator.";
        public static final String CODE_2048 = "您扫描的发货单已入库,不能进行删单 ";
        public static final String CODE_2049 = "已出库条码货单号与当前货单号不符!";
        public static final String CODE_2050 = "仓库未出库无法入库!";
        public static final String CODE_2057 = "服务商未出库无法入库!";
        public static final String CODE_2051 = "您扫描的二维码已出库,不可进行二次出库!";
        public static final String CODE_2052 = "您扫描的发货单无权限删单";
        public static final String CODE_2053 = "存在仓库未出库的条形码!";
        public static final String CODE_2054 = "数据来源为cdc/rdc,无法删除!";
        public static final String CODE_2055 = "您扫描的发货单已删单,无法重复删单";
        public static final String CODE_2056 = "数据来源为cdc/rdc,不支持该类型!";
        public static final String CODE_2060 = "表格上传信息已存在!";
        public static final String CODE_2061 = "门店编码不存在!";
        public static final String CODE_2062 = "上传文件内容不可为空!";
        public static final String CODE_2063 = "门店信息不存在!";
        public static final String CODE_2064 = "仓库不属于当前登录人!无法修改.";
        public static final String CODE_2065 = "id不可为空!";
        public static final String CODE_2066 = "经纬度不可为空!";
        public static final String CODE_2067 = "用户编码不可为空!";
        public static final String CODE_2068 = "订单编号不可为空!";
        public static final String CODE_2069 = "订单Id不可为空!";
        public static final String CODE_2070 = "您扫的二维码与条形码的SKU不匹配!";
        public static final String CODE_2071 = "标签编码不可为空!";
        public static final String CODE_2072 = "货单对应服务商不存在!";
        public static final String CODE_2073 = "您描的发货单号未出库!";
        public static final String CODE_2074 = "您扫描的条形码已出库,不可进行二次出库!";
        public static final String CODE_2075 = "你扫描的条形码未入库,请先操作入库!";
        public static final String CODE_2076 = "你扫描的条形码与二维码未关联!";
        public static final String CODE_2077 = "推送失败,请联系管理员！";
        public static final String CODE_2078 = "您的二维码已入库,请您重新扫描!";
        public static final String CODE_2079 = "该零售商没有可出库的订单!";
        public static final String CODE_2080 = "二维码未维护标签!";
        public static final String CODE_2081 = "二维码所属标签未维护";
        public static final String CODE_2082 = "产品编码已存在!";
        public static final String CODE_2083 = "花纹编码已存在!";
        public static final String CODE_2084 = "SKU编码已存在!";
        public static final String CODE_2085 = "SAP查询失败!";
        public static final String CODE_2086 = "您的发货单没有可以推送轮胎数据";
        public static final String CODE_2087 = "轮胎SAP编码不可为空!";
        public static final String CODE_2088 = "订单异常.请联系管理员!";
        public static final String CODE_2089 = "订单号不存在!";
        public static final String CODE_2090 = "门店已入库,此订单不可取消!";
        public static final String CODE_2091 = "您选择的订单号无权限取消!";
        public static final String CODE_2092 = "您扫描的条形码无出库记录,不用退单操作!";
        public static final String CODE_2093 = "您扫描的二维码无出库记录,不用退单操作!";
        public static final String CODE_2094 = "门店已入库,不可退单!";
        public static final String CODE_2095 = "退单完成,请勿重复操作!";
        public static final String CODE_2096 = "该零售商没有可取消的订单!";
        public static final String CODE_2097 = "数据来源不是sp_ship,无法删除!";
        public static final String CODE_2098 = "数据已保存,请勿重复提交";
        public static final String CODE_2099 = "二维码数据重复!";
        public static final String CODE_2100 = "不支持退回\n" + "非本仓库出库的轮胎";
        public static final String CODE_2101 = "获取订单状态失败,请稍候重试";
        public static final String CODE_2102 = "此轮胎所属订单未在RTM取消,请先取消订单或核对此退回轮胎";
        public static final String CODE_2103 = "您扫的发货单号不存在!\n"+"请核对发货单是否为长尾发货单?";
        public static final String CODE_2104 = "此订单不是已揽收状态无法出库,请确认";
        public static final String CODE_2105 = "已扫描";
        public static final String CODE_2106 = "退货数量超出订单数量！";
        public static final String CODE_2107 = "没有可退货订单！";
        public static final String CODE_2108 = "此轮胎属于非待取消订单，请核实！";
        public static final String CODE_2109 = "此订单为已出库订单,请确认";
        public static final String CODE_2110 = "此订单为待取消订单,请确认";
        public static final String CODE_2111 = "此订单为待取消订单(待取消-仓库取货成功),不可点击'取消成功'";
        public static final String CODE_2112 = "此订单不是待取消订单，请核查！";
        public static final String CODE_2113 = "没有查到对应的发货单，请确认！";
        public static final String CODE_2114 = "此订单为已出库订单，请确认！";
        public static final String CODE_2115 = "您扫码的单子非仓库的发货单！";
        public static final String CODE_2116 = "缓存中二维码、条形码在主数据中不存在，请联系管理员处理！";
        public static final String CODE_2117 = "获取订单信息失败，订单不存在！";
        public static final String CODE_2118 = "T-MALL订单，不支持整单取消！";
        public static final String CODE_2119 = "您的二维码已入库,请您重新扫描!";
        public static final String CODE_2120 = "此轮胎属于非待取消订单,请核实";
        public static final String CODE_2121 = "条码、二维码已扫，无需在扫";
        public static final String CODE_2122 = "请人工复核剩下的轮胎!";
        public static final String CODE_2123 = "请在主仓进行入库！";
        public static final String CODE_2125 = "仓库无权限操作！";
        public static final String CODE_2124 = "您所在的仓库位置无此权限！";
        public static final String CODE_2126 = "您扫的发货单号不存在!\n"+"请核对发货单是否为长尾或者静定发货单?";
        public static final String CODE_2127 = "当前京东订单已取消，无法进行出库!";
        public static final String CODE_2128 = "此轮胎不属于售后退货订单，请核实！";
        public static final String CODE_2129 = "该轮胎已扫描，请勿重复扫描！";
        public static final String CODE_2130 = "此轮胎对应订单已取消，请核实！";
        public static final String CODE_2131 = "此轮胎对应订单并非当前仓库出库，请核实！";
        public static final String CODE_2132 = "订单号不能为空！";
        public static final String CODE_2133 = "您输入的发货单号格式不正确，请重新输入！";
        public static final String CODE_2134 = "{0}被{1}已扫码!";

        public static final String CODE_6001= "请求渠道错误";
        public static final String CODE_6002= "订单号不能为空";
        public static final String CODE_6003= "条形码不能为空";
        public static final String CODE_6004= "token校验失败";
        public static final String CODE_6005 = "发货单号不匹配，采集后请勿修改发货单号！";

    }


    /**
     * 性别
     */
    public static class SEX{
        // 男
        public static final  Integer SEX_MAN=1;
        // 女
        public static final  Integer SEX_WOMAN=2;
    }
    /**
     * 用户类型
     */
    public static class USER_TYPE{
        // 经销商
        public static final  String SUER_SP="SP";
        // 零售商
        public static final  String SUER_RETAILER="REL";
        // 客户
        public static final  String USER_CONS="CONS";
        //仓库
        public static final  String USER_CDC="CDC";
        // 管理员
        public static final  String USER_ADMIN="ADMIN";
        // 财务
        public static final  String USER_FINANCE="FINANCE";
        // 价格组
        public static final  String USER_PRICING="PRICING";
    }
    /**
     *  数据来源类型
     */
    public static class SOUTCE_TYPE{
        // 广州
        public static final  String GUANG_ZHOU="guang_zhou";
    }

    /**
     *  出入库校验类型
     */
    public static class BARCODETYPE{
        // 需要检验
        public static final  Integer YES=0;
        // 不需要检验
        public static final  Integer NO=1;
    }
    /**
     *  COMPLETEFLAG类型
     */
    public static class COMPLETEFLAG{
        // 需要检验
        public static final  String  COMPLETEFLAGYES="0";
        // 不需要检验
        public static final  String  COMPLETEFLAGNO="1";
        // 售出标识
        public static final  String  COMPLETEFLAGX="X";

    }


    /**
     *  INTEGTALFLAG  积分标识
     */
    public static class INTEGTALFLAG{
        // 否
        public static final  String  INTEGTALFLAG_NO="1";
        // 是
        public static final  String  INTEGTALFLAG_YES="2";

    }

    /**
     * 出入库类型
     */
    public static class TRANSTYPE{
        // 已扫描
        public static final  String DRAFT="draft";
        // 入库
        public static final  String IN="in";
        // 出库
        public static final  String OUT="out";
        //绑定
        public static final  String BINDING="binding";
        //替换
        public static final  String REPLACE="replace";
        // 服务商出库
        public static final  String SPOUT="spout";
        //退货记录
        public static final  String RETURN="return";
        //仓库删单
        public static final  String CDCDELETEORDER="cdcDeleteOrder";
        //服务商删单
        public static final  String SPDELETEORDER="spDeleteOrder";
        // 扫码退货缓存
        public static final  String RETURN_DRAFT="returnDraft";
    }

    /**
     * 时区
     */
    public static class TIMEZONE{
        // 中国
        public static final  String CHINA="China";
    }

    /**
     * 绑定类型
     */
    public static class LINKTYPE{
        //默认
        public static final  Integer DEFAULT= 0;
        //CDC
        public static final  Integer CDCBINDINGLINK= 1;
        //SP
        public static final  Integer SPBINDINGLINK= 2;
        //SP发给SP
        public static final  Integer SPTOSP= 3;
    }

    /**
     * 数据来源
     */
    public static class SOURCE{

        // cdc/rdc
        public static final  String CDC_RDC_LINK= "cdc_rdc_link";
        // 仓库绑定
        public static final  String WAREHOUSE_LINK= "warehouse_link";
        // SP绑定
        public static final  String SP_LINK= "sp_link";
        // SP发货
        public static final  String SP_SHIP= "sp_ship";
    }
    /**
     * 定位校验开关
     */
    public static class LOCATION{
        // app
        public static final  String LOCATION_YES= "1";
        // 扫码枪
        public static final  String LOCATION_NO= "2";
    }

    /**
     * 是否推送sap
     */
    public static class SAPFLAG{
        // 推送
        public static final  String SAPFLAG_YES= "1";
        // 不推送
        public static final  String SAPFLAG_NO= "2";
    }



    /**
     * 订单状态
     */
    public static class ORDERNORECORDFLAG{
        // 推送
        public static final  String SAPFLAG_YES= "2";
        // 不推送
        public static final  String SAPFLAG_NO= "1";
    }

    /**
     * 是否分页
     */
    public static class PAGETYPE{
        // 推送
            public static final  String PAGETYPE_YES= "1";
        // 不推送
        public static final  String PAGETYPE_NO= "2";
    }


    /**
     *  货单类型
     */
    public static class DNCODETYPE{
        // 中外运货单
        public static final  String DNCODETYPE_WY= "1";
        // SAP货单
        public static final  String DNCODETYPE_SAP= "2";
    }
    public static class MDMMANIFESTFLAG{
        // 中外运货单
        public static final  String MDMMANIFEST_YES= "2";
        // SAP货单
        public static final  String MDMMANIFEST_NO= "1";
    }

    public static class ORDERStATUS{
        // 待确认订单
        public static final  String ORDERStATUS_SIX= "6";
        // 取消订单
        public static final  String ORDERStATUS_TWO= "2";
        // 溯源主数据表取消的订单状态
        public static final  String ORDERStATUS_SY_FALSE= "1";
        // 溯源主数据表未取消的订单状态
        public static final  String TRUE= "0";

    }

    /**
     *  串货标识
     */
    public static class COLLUSIONFLAG{
        // 是
        public static final  String  COLLUSIONFLAGYES="2";
        // 否(默认)
        public static final  String  COLLUSIONFLAGNO="1";

    }


    /**
     *  aop切入标识
     */
    public static class CALLINTETFACETYPE{
        // 经销商出库二维码校验接口
        public static final  String  QRCODE="qrCode";
        // 经销商出库条形码校验接口
        public static final  String  BRCODE="brCode";
        //调用渠道标识
        public static final  String  OUTBOUND="outbound";



    }
    /**
     *  扫描是否成功
     */
    public static class SUCCESSFLAG{
        // 成功
        public static final  String  SUCCESSFLAGONE="1";
        // 失败
        public static final  String  SUCCESSFLAGTWO="2";

    }

    /**
     *  扫描是否成功
     */
    public static class CALLTYPE{

        public static final  String  CALLTYPEONE="1";

        public static final  String  CALLTYPETWE="2";

    }


    /**
     *  打印标识
     */
    public static class PRINTTYPE{
        public static final  String  PRINTTYPEYES="2";
    }

    /**
     *  打印标识
     */
    public static class  DATEDIFFTYPE{
        public static final  Integer  DATEDIFFTYPEONE= 1;
        public static final  Integer  DATEDIFFTYPETWE= 2;
    }


    /**
     *   扫码完成标识
     */
    public static class  SCANCODEFLAG{
        public static final  String  SCANCODEFLAGYES= "是";
        public static final  String  SCANCODEFLAGNO= "否";
    }

    /**
     *   服务商转库报表刷新标识
     */
    public static class  REFRESHFLAG{
        public static final  String  REFRESHFLAGSAMEDAY= "1";
        public static final  String  REFRESHFLAGwhole= "2";
    }

    /**
     *   服务商转库报表刷新标识
     */
    public static class  UPDATETYPE{
        public static final  String  UPDATETYPEONE= "系统自查";
        public static final  String  UPDATETYPETWO= "文件导入";
    }

    /**
     *   rtm订单类型
     */
    public static class  RTMORDERTYPE{
        //长尾
        public static final  String  RTMORDERTYPELONGTAIL= "1";
        // 非长尾
        public static final  String  RTMORDERTYPE= "0";
        // 京东订单
        public static final  String  RTMORDERTYPEJD= "2";
        // 京东POP订单
        public static final  String  RTMORDERTYPEJD_POP= "5";
        // 天猫订单
        // TODO 目前跟京东订单逻辑保持一致 ，其他地方涉及到京东订单的类型判断 暂时保持统一
        public static final  String  RTMORDERTYPETM= "3";

        //天猫养车订单
        public static final String RTM_TM_CAR = "4";
    }
    /**
     *   rtm订单状态
     *
     *             "1 - 未确认\n" +
     *             "2 - 已取消\n" +
     *             "3 - 支付成功\n" +
     *             "4 - 支付失败\n" +
     *             "5 - 待支付\n" +
     *             "6 - 已确认发货(待送货完成)\n" +
     *             "7 - 已收货\n" +
     *             "9 - 已送货\n" +
     *             "11 - 已关闭")
     */
    public static class  RTMORDERSTATUS{
        //未确认\
        public static final  String  RTMORDERTYPEONE= "1";
        //"2 - 已取消\n" +
        public static final  String  RTMORDERTYPETWO = "2";
        // "3 - 支付成功\n" +
        public static final  String  RTMORDERTYPETHREE = "3";
        //  "4 - 支付失败\n" +
        public static final  String  RTMORDERTYPEFOUR = "4";
        // "5 - 待支付\n" +
        public static final  String  RTMORDERTYPEFIVE = "5";
        //"6 - 待收货\n" +
        public static final  String  RTMORDERTYPESIX = "6";
        //"7 - 已收货/已完成（确认收货）" +
        public static final  String  RTMORDERTYPESEVEN = "7";
        //"9 - 已送货\n" +
        public static final  String  RTMORDERTYPENINE = "9";
        //"11 - 已关闭")
        public static final  String  RTMORDERTYPEELEVEN= "11";
    }

    public static class RTM_ORDER_TWO_LEVEL_STATUS{
        //已确认
        public static final String confirmed = "10";
        //已揽收
        public static final String collected = "11";
        //已发货
        public static final String shipped = "12";
        //已送达
        public static final String delivered = "13";
        //已揽收-待取消
        public static final String collected_cancelled = "21";
        //已发货-待取消
        public static final String shipped_cancelled = "22";
        //已送达-待取消
        public static final String delivered_cancelled = "23";
        //待取消-已送达
        public static final String cancelled_delivered = "24";
        //门店取货成功
        public static final String store_pickup_succeeded = "14";
        //仓库退货失败
        public static final String warehouse_return_failed = "15";
        //仓库退货成功
        public static final String warehouse_return_succeeded = "16";
        //服务商发货后取消成功
        public static final String shipped_cancelled_succeeded = "27";
        //揽收后取消成功
        public static final String shipped_receiving_succeeded = "28";
        //已送达-门店取货失败
        public static final String store_pickup_failed = "17";
        //确认收货
        public static final String true_received = "19";
        //天猫订单已取消 - 取消成功
        public static final String tm_cancel_succeeded = "29";
        //天猫sp出库
        public static final String tm_shipped = "31";

    }



    /**
     *   出库方式 1 app端(默认) 2 pc端
     */
    public static class  ORDERINSSUETYPE{
        //1 app端(默认)
        public static final  String  ORDERINSSUETYPEONE= "1";
        //2 pc端
        public static final  String  ORDERINSSUETYPETWO= "2";

    }

    /**
     *   订单出库标识
     */
    public static class  ORDEROUTFLAG{
        //1 未出库(默认)
        public static final  String  ORDEROUTFLAGONE= "1";
        //2 已出库
        public static final  String  ORDEROUTFLAGTWO= "2";

    }

    /**
     *   订单类型
     */
    public static class  ORDERCATEGORY{
        //固特异
        public static final  String  GY= "gy";
        //固铂
        public static final  String  COOPER= "cooper";
        //长尾
        public static final  String  LONGTAIL= "longtail";
        // 天猫
        public static final  String  TM= "TM";
        // 周期
        public static final String AGED = "aged";

    }

    /**
     *   长尾订单状态
     */
    public static class  RTMSTATUS{
        //出库
        public static final  String  Outbound= "Outbound";
        //退回
        public static final  String  Return= "Return";

    }

    /**
     *   文件类型：1二维码；2条形码；3oe与rp关系
     *   导入数据的状态1：成功；2：失败
     */
    public static class  IMPORTFILE{
        public static final  String  FILE_TYPE_QRCODE= "1";
        public static final  String  FILE_TYPE_BRCODE= "2";
        public static final  String  FILE_TYPE_OERP= "3";
        public static final  String  FILE_STATUS_SUCCESS= "1";
        public static final  String  FILE_STATUS_FAIL= "2";



    }

    /**
     * 默认版本号和国家
     */
    public static class  QRCODE_HASH{
        public static final  String  VERSION= "01";
        public static final  String  SALECOUNTRY= "CHN";
    }
    //rtm订单来源
    public static class  RTMORDER_SOURCE{
        //固特异
        public static final  String  GY= "GY";
        //天猫
        public static final  String  TM= "TM";
        // 京东
        public static final  String  JD= "JD";
        // 京东POP
        public static final  String  JDPOP= "JDPOP";

        //天猫养车
        public static final String TMCAR = "TMCAR";

    }

    //天猫订单前缀
    public static  final  String TM_ORDER_NO_PREFIX = "T";

    /**
     * 天猫订单逐条退货扫码类型
     */
    public static class  RTM_CANCEL_ORDER_SINGLE_SCAN_TYPE{
        // 1-整单退货
        public static  final  String TYPE_ONE = "1";
        // 2-逐条退货
        public static  final  String TYPE_TWO = "2";
    }

    /**
     * 服务商仓库类型
     */
    public static class  FACTORY_TYPE{
        // 主仓
        public static  final  String TYPE_ONE = "1";
        // 分仓
        public static  final  String TYPE_TWO = "2";
    }

    public static class REFUNDTRACE_OPTYPE{
        // 整单退货
        public static final  String REFUND_All="1";
        // 逐条退货
        public static final  String REFUND_SINGLE="2";
        // 21天自动退货
        public static final  String REFUND_21="3";

        //售后退货
        public static final String REFUND_4 = "4";

    }

    public static class PERMISSION_TYPE{
        // 出库
        public static final  String OUT_PERMISSION="2";
        // 入库
        public static final  String IN_PERMISSION="3";
        // 出入库
        public static final  String OUT_IN_PERMISSION="1";

    }



}
