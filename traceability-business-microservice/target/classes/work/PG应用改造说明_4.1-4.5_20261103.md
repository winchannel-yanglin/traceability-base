# 溯源应用 PostgreSQL 改造说明（4.1–4.5）

日期：2026-11-03  
范围：UAT 切库后应用侧可用（表结构 3.x 已在 UAT PG 落地）。

## 1. 服务清单

| 分类 | 服务 | 改动 |
|---|---|---|
| 必须改 | `base-config-service` | 四个 yml：驱动 / URL / pagehelper |
| 必须改 | `traceability-business-microservice` | pom + MyBatis-Plus 方言 + Mapper SQL |
| 必须改 | `traceability-basis-microservice` | pom + 方言 + 少量 Mapper |
| 一并改 | `traceability-file-microservice`、`base-messages-service` | pom + 方言（同样连 Traceability） |
| 不改 | `base-gateway-service`、`base-registry-service` | 无业务库 |
| 共享库 | `commons-service` | 实体核对：`isDeleted` 已为 `Integer` |

## 2. 配置要点（base-config）

文件：

- `config/business/business-microservice.yml`
- `config/basis/basis-microservice.yml`
- `config/file/file-microservice.yml`
- `config/messages/messages-service.yml`

生效项：

- `driver-class-name: org.postgresql.Driver`
- `url: jdbc:postgresql://127.0.0.1:15432/traceability?sslmode=require`（本地/跳板隧道示例；环境发布改实际 RDS）
- `validationQuery: select 1`
- `pagehelper.helperDialect: postgresql`

原 SQL Server 段已注释保留，便于回滚。

## 3. 依赖与分页方言

- 四服务 pom 新增 `org.postgresql:postgresql`；`mssql-jdbc` 保留注释回滚。
- 四处 `MybatisPlusConfig`：`DbType.POSTGRE_SQL`。
- `TraceMdmSQLServer2005Dialect` 标注 `@Deprecated`，不再注入。

## 4. SQL 方言替换对照

| SQL Server | PostgreSQL |
|---|---|
| `GETDATE()` | `NOW()` |
| `dbo.` / `[dbo].` | 去掉 schema 前缀 |
| `WITH (NOLOCK)` / `WITH (UPDLOCK, READPAST)` | 删除 |
| `CONVERT(nvarchar(10), ts_col, 120)`（**varchar 日期列**如 `time_stamp`/`timestamp`） | `LEFT(col, 10)` |
| `CONVERT(nvarchar(8), ts_col, 120)`（varchar） | `REPLACE(LEFT(col, 10), '-', '')` |
| `CONVERT(... , created_time, 120)`（**timestamp 列**） | `TO_CHAR(col, 'YYYY-MM-DD')` 等 |
| `DateDiff(dd, a, NOW())` | `(CURRENT_DATE - a::date)` |
| `CHARINDEX(a, b)` | `strpos(b, a)` |
| `jdbcType=NVARCHAR` | `jdbcType=VARCHAR` |
| SQL Server CTE + `UPDATE…FROM` 去重 | PG `UPDATE … FROM (ROW_NUMBER…) AS dup`；hash 表用 `DELETE … USING` |

去重 Mapper：`UniqueDataCleanupMapper.xml`（方法名与 Java 接口一致）。  
PG 不允许窗口函数与 `FOR UPDATE` 同层，日常去重按单写调度省略行锁 hint。

## 5. 验证记录

编译（需 JDK 8，本机示例 `E:\install\java\jdk1.8.0_31`）：

```bat
set JAVA_HOME=E:\install\java\jdk1.8.0_31
mvn -pl traceability-business-microservice,traceability-basis-microservice,traceability-file-microservice,base-messages-service -am compile -DskipTests
```

结果：`BUILD SUCCESS`（2026-11-03）。

SQL 冒烟（隧道 `127.0.0.1:15432` / 库 `traceability`）：

- `LIMIT/OFFSET` 分页读：通过
- `is_deleted` smallint 条件：通过
- varchar 日期 `LEFT(time_stamp,10)`：通过
- timestamp `TO_CHAR(created_time,…)`：通过
- 去重 count / `EXPLAIN` soft-delete & hash hard-delete：通过

## 6. 回滚

1. 四个 yml 取消注释 SQL Server 段，去掉/注释 PG 段；`helperDialect` 改回 `sqlserver`。
2. 四处 `MybatisPlusConfig` 改回 `SQL_SERVER2005`（business 可恢复自定义 dialect 注入）。
3. 代码回滚到切 PG 前分支；Mapper 方言与配置一并回退。
4. 重启配置中心与业务服务。

## 7. 风险与注意

- `time_stamp` / `qr.timestamp` 在 PG 为 **varchar**，不可对它们直接 `TO_CHAR`；已用 `LEFT`/`REPLACE`。
- `trace_trans` 主键为 `trans_id`（非 `id`）；去重任务当前不覆盖该表。
- 2026-11-17 已对 UAT PG 执行 `pg_uat_lowercase_identifiers_20261117.sql`，将 DMS 迁入的大写双引号表/列折叠为小写，与 `@TableName` / 未加引号 Mapper SQL 对齐。勿再写 `"QR_CODE"` 这类大写双引号。
- 发布前确认配置中心实际 RDS 地址与账号，勿把本机隧道 URL 带到生产。

