package com.winchannel.traceability.business.handler;

import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import com.winchannel.traceability.commons.domain.user.model.User;
import com.winchannel.traceability.business.util.UserUtil;
import lombok.SneakyThrows;
import org.apache.ibatis.reflection.MetaObject;
import org.springframework.stereotype.Component;

import java.util.Date;

/**
 * @author liuhaowen
 * @Title:
 * @Package
 * @Description: 自动填充
 * @date 2021/4/269:04
 */
@Component
public class MyMetaObjectHandler implements MetaObjectHandler {
    @SneakyThrows
    @Override
    public void insertFill(MetaObject metaObject) {
        this.setFieldValByName("createdTime", new Date(), metaObject);
        // 如果预先自己设置了值，则设置不使用MP的自动填充
        Object obj = getFieldValByName("createdBy", metaObject);
        if (obj == null) {
            if(UserUtil.getUserData()!=null){
                User user = UserUtil.getUserData().getUser();
                if (user != null) {
                    this.setFieldValByName("createdBy", user.getCode(), metaObject);
                }
            }
        }
        this.setFieldValByName("version", 0, metaObject);
        this.setFieldValByName("isDeleted", 0, metaObject);

    }

    @SneakyThrows
    @Override
    public void updateFill(MetaObject metaObject) {
        // 如果预先自己设置了值，则设置不使用MP的自动填充
        Object obj = getFieldValByName("updatedBy", metaObject);
        if (obj == null) {
            if(UserUtil.getUserData()!=null){
                User user = UserUtil.getUserData().getUser();
                if (user != null) {
                    this.setFieldValByName("updatedBy", user.getCode(), metaObject);
                }
            }
        }
        this.setFieldValByName("updatedTime", new Date(), metaObject);
    }
}
