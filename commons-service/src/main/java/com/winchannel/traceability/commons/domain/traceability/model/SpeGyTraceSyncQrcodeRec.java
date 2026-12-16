package com.winchannel.traceability.commons.domain.traceability.model;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @Auther: 你的名字
 * @Date: 2021/06/01/18:24
 * @Description:
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@TableName("spe_gy_trace_sync_qrcode_rec")
public class SpeGyTraceSyncQrcodeRec implements java.io.Serializable  {
    private static final long serialVersionUID = 1L;
    private Long id;
    private String rowid;
    private String date;
    private String version;
    private String sale_country;
    private String qrcode;
    private String hash;
    private String create_date;
    private Date created;
    private Date updated;
}
