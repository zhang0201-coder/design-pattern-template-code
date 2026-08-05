-- MySQL 8 init script for design-pattern-template-code
CREATE DATABASE IF NOT EXISTS design_pattern DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE design_pattern;

DROP TABLE IF EXISTS t_user;

CREATE TABLE t_user (
    id           BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    user_id      VARCHAR(64)  NOT NULL COMMENT '登录账号',
    password     VARCHAR(128) NOT NULL COMMENT '密码',
    nickname     VARCHAR(64)  DEFAULT NULL COMMENT '昵称',
    sex          VARCHAR(8)   DEFAULT NULL COMMENT '性别',
    phone        VARCHAR(20)  DEFAULT NULL COMMENT '手机号',
    count        INT          DEFAULT 0 COMMENT '计数',
    create_user VARCHAR(64)  DEFAULT NULL COMMENT '创建人',
    create_time  DATETIME     DEFAULT NULL COMMENT '创建时间',
    update_user VARCHAR(64)  DEFAULT NULL COMMENT '更新人',
    update_time  DATETIME     DEFAULT NULL COMMENT '更新时间',
    del_flag     TINYINT      NOT NULL DEFAULT 0 COMMENT '0正常 1删除',
    PRIMARY KEY (id),
    UNIQUE KEY uk_user_id (user_id),
    KEY idx_phone (phone)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

INSERT INTO t_user (user_id, password, nickname, sex, phone, count, create_user, create_time, update_user, update_time, del_flag)
VALUES
('123456', '123456', '张三', '男', '13800138000', 0, 'system', NOW(), 'system', NOW(), 0),
('234567', '123456', '张思', '男', '13800138001', 0, 'system', NOW(), 'system', NOW(), 0),
('345678', '123456', '张五', '女', '13800138002', 0, 'system', NOW(), 'system', NOW(), 0),
('456789', '123456', '张六', '女', '13800138003', 0, 'system', NOW(), 'system', NOW(), 0),
('56789',  '123456', '张七', '男', '13800138004', 0, 'system', NOW(), 'system', NOW(), 0);
