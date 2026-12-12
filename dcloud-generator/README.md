# dcloud-generator

MyBatis-Plus 代码生成器（开发期工具模块），全仓库只保留这一份生成代码。
每个业务模块对应 `src/main/resources/generator/<name>.properties` 一份配置，生成时只改配置。

- 生成器类：`top.wjstar.db.MyBatisPlusGenerator`
- 现有配置：`account`、`link`、`shop`
- 依赖只在本模块内（`mybatis-plus-generator`、`velocity-engine-core`、`mysql-connector-java`），不会泄漏给业务服务

> 构建环境：本仓库需 **JDK 11** 构建业务模块（JDK 17/21 下 lombok 1.18.16 会编译失败，属既有问题，与生成器无关）。

## 先生成到临时目录

所有配置的 `outputDir` 都指向 `/Volumes/MOVESPEED/link-generate/<module>/src/main/java`，
生成结果先落在临时目录，按需拷贝回模块。这样不会直接覆盖已经手工改过的
`ServiceImpl` / `Controller` 等文件。

生成器对 `outputDir` 有硬校验：必须是绝对路径，且自身及向上 6 级祖先中不能存在 `pom.xml`，
否则直接报错退出——避免 `setFileOverride(true)` 静默覆盖模块内手写代码。

## 方式一：IDEA 运行（推荐）

0. 先在 Maven 面板点 **Reload Maven Project**（或用 Maven 工具窗口的刷新按钮），让 `dcloud-generator` 模块出现在项目中；
   如果 IDEA 里还留着旧的 `Application.MyBatisPlusGenerator` 运行配置（仍绑定 `dcloud-account` 模块、指向已删除的类），
   请删掉重新建一个；
1. Run Configuration 选择 `MyBatisPlusGenerator` 的 `main` 方法，模块选 `dcloud-generator`；
2. Program arguments 填模块名，例如 `account`（不是全类名）；
3. Environment variables 填 `MYSQL_ROOT_PASSWORD=<本机 MySQL root 密码>`（与项目根 `.env` 一致）；
4. 运行后到 `outputDir` 下取生成结果。

也可以不填 Program arguments，改为 VM options 里加 `-Dgenerator.config=account`。

## 方式二：命令行

以下命令都在仓库根目录执行。

```bash
# 1. 编译本模块
mvn -q -pl dcloud-generator compile

# 2. 导出运行时 classpath（产物落在 dcloud-generator/target/gen-cp.txt）
mvn -q -pl dcloud-generator dependency:build-classpath -Dmdep.outputFile=target/gen-cp.txt

# 3. 运行生成器，参数是配置名
MYSQL_ROOT_PASSWORD='<root 密码>' \
  java -cp "dcloud-generator/target/classes:$(cat dcloud-generator/target/gen-cp.txt)" \
  top.wjstar.db.MyBatisPlusGenerator account
```

如果不想在命令行暴露密码，先 `export MYSQL_ROOT_PASSWORD=...` 再执行第 3 步。

## 新增一个业务模块

1. 复制一份配置，例如 `cp src/main/resources/generator/account.properties src/main/resources/generator/order.properties`；
2. 改三处：`jdbc.url`（库名）、`outputDir`（生成到哪个模块的临时目录）、`tables`（表名，英文逗号分隔）；
3. 按上面的方式运行，配置名传 `order`。

## 配置项

| 字段 | 必填 | 说明 |
| --- | --- | --- |
| `jdbc.url` | 是 | JDBC 连接串，库名与目标模块的库保持一致 |
| `jdbc.username` | 是 | 数据库用户名，通常是 `root` |
| `author` | 否 | 生成的类注释作者，默认 `wxvirus` |
| `outputDir` | 是 | 生成目录，必须是绝对路径，且不能在 Maven 模块目录内（建议固定为仓库外的临时目录）。路径分隔符用正斜杠 `/`；Windows 上反斜杠要写成 `\\`（`Properties` 会转义，`D:\gen` 会变成 `D:gen`）。绝对路径与机器相关，换机器需改 |
| `parentPackage` | 是 | 基础包名，通常是 `top.wjstar` |
| `tables` | 是 | 要生成的表名，英文逗号分隔；留空直接报错，不会退化成生成整库表 |

`jdbc.password` 不允许写在配置文件里，只从环境变量 `MYSQL_ROOT_PASSWORD` 读取，缺失时生成器会明确报错退出。

## 行为约定

- 未指定配置名或配置名非法：打印可用配置清单，非零状态退出；
- 配置名只允许字母、数字、下划线、中划线；
- `tables` 为空：报错提示先填表名；
- `outputDir` 位于 Maven 模块目录内：直接拒绝，不写任何文件；
- 生成规则与原三份脚本一致：关闭 ActiveRecord、`IdType.AUTO`、`DateType.ONLY_DATE`、
  Service 名 `%sService`、Entity 名 `%sDO`、`baseResultMap` / `baseColumnList`、Lombok、
  `underline_to_camel`、RestControllerStyle，包结构 `mapper/service/controller/model/mapper`。
