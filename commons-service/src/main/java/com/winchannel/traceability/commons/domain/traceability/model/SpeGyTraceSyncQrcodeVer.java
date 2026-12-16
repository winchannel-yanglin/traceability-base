package com.winchannel.traceability.commons.domain.traceability.model;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @Auther: 你的名字
 * @Date: 2021/06/01/18:26
 * @Description:
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@TableName("spe_gy_trace_sync_qrcode_ver")
public class SpeGyTraceSyncQrcodeVer implements java.io.Serializable {
    private static final long serialVersionUID = 1L;
    private Long id;
    private String rowid;
    private String version;
    private String gycode;
    private String sale_country;
    private String valid_from;
    private String valid_to;
    private Date created;
    private Date updated;
}
