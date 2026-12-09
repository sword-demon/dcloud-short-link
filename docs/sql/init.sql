CREATE
DATABASE `dcloud_account` CHARACTER SET utf8mb4 COLLATE utf8mb4_bin;

create table `account`
(
    `id`           bigint unsigned not null auto_increment,
    `account_no`   bigint                                                 default null,
    `head_img`     varchar(255) character set utf8mb4 collate utf8mb4_bin default null comment '头像',
    `phone`        varchar(128) character set utf8mb4 collate utf8mb4_bin default null comment '手机号',
    `pwd`          varchar(128) character set utf8mb4 collate utf8mb4_bin default null comment '密码',
    `secret`       varchar(64) character set utf8mb4 collate utf8mb4_bin  default null comment '盐,用于个人敏感信息处理',
    `mail`         varchar(128) character set utf8mb4 collate utf8mb4_bin default null comment '邮箱',
    `username`     varchar(255) character set utf8mb4 collate utf8mb4_bin default null comment '用户名',
    `auth`         varchar(32) character set utf8mb4 collate utf8mb4_bin  default null comment '认证级别, DEFAULT,REALNAME,ENTERPRISE,访问次数不一样',
    `gmt_create`   datetime                                               default CURRENT_TIMESTAMP,
    `gmt_modified` datetime                                               default CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_phone` (`phone`) USING BTREE,
    UNIQUE KEY `uk_account` (`account_no`) USING BTREE
)ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin;

create table `traffic`
(
    `id`           bigint unsigned not null auto_increment,
    `day_limit`    int                                                   default null comment '每天限制多少条短链',
    `day_used`     int                                                   default null comment '当天用了多少条短链',
    `total_limit`  int                                                   default null comment '总次数,活码才用',
    `account_no`   bigint                                                default null comment '账号',
    `out_trade_no` varchar(64) character set utf8mb4 collate utf8mb4_bin default null comment '订单号',
    `level`        varchar(64) character set utf8mb4 collate utf8mb4_bin default null comment '产品层级:FIRST 青铜,SECOND 黄金,THIRD 钻石',
    `expired_date` date                                                  default null comment '过期日期',
    `plugin_type`  varchar(64) character set utf8mb4 collate utf8mb4_bin default null comment '插件类型',
    `product_id`   bigint                                                default null comment '商品主键',
    `gmt_create`   datetime                                              default CURRENT_TIMESTAMP,
    `gmt_modified` datetime                                              default CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_trade_no` (`out_trade_no`, `account_no`) USING BTREE,
    KEY            `idx_account_no` (`account_no`) USING BTREE
)ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin;

create table `traffic_task`
(
    `id`           bigint unsigned not null auto_increment,
    `account_no`   bigint                                                default null comment '账号',
    `traffic_id`   bigint                                                default null comment '流量包 id',
    `use_times`    int                                                   default null comment '使用次数',
    `lock_state`   varchar(16) character set utf8mb4 collate utf8mb4_bin default null comment '锁定状态 LOCK,完成 FINISH,取消 CANCEL',
    `message_id`   varchar(64) character set utf8mb4 collate utf8mb4_bin default null comment '唯一标识',
    `gmt_create`   datetime                                              default CURRENT_TIMESTAMP,
    `gmt_modified` datetime                                              default CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_msg_id` (`message_id`) USING BTREE,
    KEY            `idx_release` (`account_no`, `id`) USING BTREE
)ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin comment '流量包任务表';