package com.winchannel.traceability.commons.domain.traceability.model;


import com.winchannel.traceability.commons.domain.base.model.Base;
import lombok.Data;

import java.io.Serializable;


/**
 * <p>
 *
 * </p>
 *
 * @author ljs
 * @since 2022-03-28
 */
@Data
public class OrderNoSign extends Base implements Serializable {
    private static final long serialVersionUID = 1L;
    private String orderNo;

}
