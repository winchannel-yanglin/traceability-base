package com.winchannel.traceability.commons.domain.traceability.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @Auther: 你的名字
 * @Date: 2021/06/01/17:27
 * @Description:
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@TableName("spe_gy_trace_sync_trace_master_log")
public class SpeGyTraceSyncTraceMasterLog implements java.io.Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
    private Long logId;
    private Long id;
    private String rowid;
    private String barcode;
    private String qrcode;
    private String replqrcode;
    private String gydonumber;
    private String shipnumber3pl;
    private String sapmatcode;
    private String timestamp;
    private String timezone;
    private String cpltdflag;
    private Date created;
    private Date updated;
    private String soldto;
    private String rtmorder;
    private String status;
    private Long isupdate;
    private String orderType;
    private Date logCreated;
    private Date logUpdated;
    private Integer existBarcode;
    private Integer existSapCode;
    private Integer existQrCode;
    private Integer sameLable;
    private Integer traceMdmQrCodeExist;
    private Integer traceTransExist;

}
