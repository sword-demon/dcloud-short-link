# init

整体使用 docker-compose 进行编排

## RabbitMQ

配置要求

- RABBITMQ_DEFAULT_USER=admin
- RABBITMQ_DEFAULT_PASSWORD=${RABBITMQ_PASSWORD}

需要有管理界面

## MySQL 8.0

数据映射到 [./devops](./devops/)目录下

- `-v /etc/localtime:/etc/localtime:ro`

端口需要特别一点,和 3306 区分一下,以及和现有的 docker容器的端口区分一下,最好与众不同一下.

## Redis6

数据也映射在 [./devops](./devops) 目录下
需要密码

`requirepass ${REDIS_PASSWORD}`

端口也需要特别一点,不要使用 6379,使用一个别的,且要和现有的容器的端口区分开

## Nacos 2.x

需要和 MYSQL8.0 进行配置持久化

1. Nacos server 需要开启鉴权
2. mode=standalone
3. JVM_XMS=128m
4. JVM_XMX=128m
5. JVM_XMN=128m
6. MYSQL_SERVICE_DB_NAME=nacos_config