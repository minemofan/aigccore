SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for t_user_info
-- ----------------------------
DROP TABLE IF EXISTS `t_user_info`;
CREATE TABLE `t_user_info`
(
    `id`                   bigint unsigned NOT NULL AUTO_INCREMENT COMMENT '主键',
    `user_id`              varchar(64)     NOT NULL COMMENT '用户ID',
    `username`             varchar(50)     NOT NULL COMMENT '用户名',
    `password`             varchar(255)    NOT NULL COMMENT '密码',
    `email`                varchar(100)    NOT NULL COMMENT '邮箱',
    `phone`                varchar(20)     DEFAULT NULL COMMENT '手机号',
    `name`                 varchar(32)     DEFAULT NULL COMMENT '姓名',
    `id_card`              varchar(32)     DEFAULT NULL COMMENT '身份证',
    `status`               varchar(32)     NOT NULL COMMENT 'CommonStatusEnum',
    `role`                 varchar(20)     NOT NULL DEFAULT 'USER' COMMENT '用户角色：USER-普通用户，ADMIN-管理员',
    `last_login_time`      datetime        DEFAULT NULL COMMENT '最后登录时间',
    `gmt_create`           datetime        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `gmt_modified`         datetime        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_id` (`user_id`),
    UNIQUE KEY `uk_username` (`username`),
    UNIQUE KEY `uk_email` (`email`),
    KEY `idx_phone` (`phone`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

SET FOREIGN_KEY_CHECKS = 1;
