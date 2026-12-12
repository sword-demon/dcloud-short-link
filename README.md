# dcloud-short-link

基于 Spring Cloud Alibaba 的分布式短链接系统。

## 模块

| 模块 | 职责 |
| --- | --- |
| `dcloud-common` | 公共依赖包 |
| `dcloud-gateway` | 业务网关 |
| `dcloud-account` | 账号 + 流量包微服务 |
| `dcloud-link` | 短链微服务 |
| `dcloud-data` | 数据可视化服务 |
| `dcloud-shop` | 流量包商品 + 支付微服务 |
| `dcloud-app` | Flink + Kafka 实时计算 |
| `dcloud-generator` | 开发期 MyBatis-Plus 代码生成工具（不参与部署） |

## 技术栈

- Java 11、Spring Boot 2.5.5、Spring Cloud 2020.0.4、Spring Cloud Alibaba 2021.1
- Nacos（注册 / 配置中心）、OpenFeign、Sentinel
- MySQL 8、MyBatis-Plus、Sharding-JDBC
- Redis、Redisson
- RabbitMQ、Kafka
- JWT、XXL-JOB、阿里云 OSS

## 本地基础设施

开发依赖通过 Docker Compose 编排，数据持久化在 `devops/` 下：

```bash
docker compose up -d
```

所需环境变量见 `docker-compose.yml`，写入根目录 `.env`（已被 `.gitignore` 忽略）。默认端口：

| 服务 | 端口 |
| --- | --- |
| MySQL | 33306 |
| Redis | 36379 |
| RabbitMQ | 5672 / 15672 |
| Nacos | 8848 / 9848 |

## 构建

```bash
mvn clean package
```
