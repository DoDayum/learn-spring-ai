create schema `my-agent`;

use `my-agent`;

CREATE TABLE `agent_message_local`
(
    `id`              int NOT NULL AUTO_INCREMENT,
    `conversation_id` varchar(255) DEFAULT NULL COMMENT '会话id',
    `message_type`    varchar(20)  DEFAULT NULL COMMENT '会话类型',
    `content`         text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci COMMENT '消息体',
    `created_time`    datetime     DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '对话创建时间',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB
  AUTO_INCREMENT = 1
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;



CREATE TABLE `tool_message_log`
(
    `id`            int        NOT NULL AUTO_INCREMENT,
    `method_name`   varchar(255)        DEFAULT NULL COMMENT '方法名',
    `input`         text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci COMMENT '入参',
    `output`        text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci COMMENT '出参',
    `is_error`      tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否报错：0-否，1-是',
    `error_message` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci COMMENT '错误信息',
    `use_time`      bigint              DEFAULT 0 COMMENT '执行耗时(毫秒)',
    `created_time`  datetime            DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;