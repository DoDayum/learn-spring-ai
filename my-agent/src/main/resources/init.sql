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
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;