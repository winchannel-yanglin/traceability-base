package com.winchannel.traceability.business.config;

import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.DialectModel;
import com.baomidou.mybatisplus.extension.plugins.pagination.dialects.SQLServer2005Dialect;

/**
 * @author dingyanqing
 * @site 重写该方法以实现分页方法
 * @company
 * @create 2022-08-26 11:13
 * @deprecated 已切换 PostgreSQL，分页改用 {@link com.baomidou.mybatisplus.annotation.DbType#POSTGRE_SQL}，本类不再注入。
 */
@Deprecated
public class TraceMdmSQLServer2005Dialect extends SQLServer2005Dialect {
    public TraceMdmSQLServer2005Dialect() {
        super();
    }
    private static String getOrderByPart(String sql) {
        String loweredString = sql.toLowerCase();
        int orderByIndex = loweredString.indexOf("order by");
        return orderByIndex != -1 ? sql.substring(orderByIndex) : "";
    }
    @Override
    public DialectModel buildPaginationSql(String originalSql, long offset, long limit) {
        StringBuilder pagingBuilder = new StringBuilder();
        String orderby = getOrderByPart(originalSql);
        String distinctStr = "";
        String loweredString = originalSql.toLowerCase();
        String sqlPartString = originalSql;
        if (loweredString.trim().startsWith("select")) {
            int index = 6;
            if (loweredString.startsWith("select distinct")) {
                distinctStr = "DISTINCT ";
                index = 15;
            }
            sqlPartString = originalSql.substring(index);
        }
        pagingBuilder.append(sqlPartString);
        if (StringUtils.isBlank(orderby)) {
            orderby = " ORDER BY CURRENT_TIMESTAMP";
            pagingBuilder.append(orderby);
        }

        // String sql = "WITH selectTemp AS (SELECT " + distinctStr + "TOP 100 PERCENT  ROW_NUMBER() OVER (" + orderby + ") as __row_number__, " + pagingBuilder + ") SELECT * FROM selectTemp WHERE __row_number__ BETWEEN " + firstParam + " AND " + secondParam + " ORDER BY __row_number__";
        // 重写分页sql 语句
        String sql = "SELECT " + pagingBuilder +" offset "+offset+" ROWS FETCH NEXT "+limit+" ROWS ONLY;" ;
        return new DialectModel(sql);
    }
}
