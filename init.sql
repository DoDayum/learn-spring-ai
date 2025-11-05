-- 课程表 (Course) 建表SQL
CREATE TABLE IF NOT EXISTS `course` (
  `id` INT AUTO_INCREMENT COMMENT '主键',
  `name` VARCHAR(255) NOT NULL COMMENT '学科名称',
  `edu` TINYINT DEFAULT 0 COMMENT '学历背景要求：0-无，1-初中，2-高中、3-大专、4-本科以上',
  `type` VARCHAR(50) DEFAULT NULL COMMENT '课程类型：编程、设计、自媒体、其它',
  `price` BIGINT DEFAULT 0 COMMENT '课程价格',
  `duration` INT DEFAULT 0 COMMENT '学习时长，单位: 天',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学科表';

-- 校区表 (School) 建表SQL
CREATE TABLE IF NOT EXISTS `school` (
  `id` INT AUTO_INCREMENT COMMENT '主键',
  `name` VARCHAR(255) NOT NULL COMMENT '校区名称',
  `city` VARCHAR(100) DEFAULT NULL COMMENT '校区所在城市',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='校区表';

-- 课程预约表 (CourseReservation) 建表SQL
CREATE TABLE IF NOT EXISTS `course_reservation` (
  `id` INT AUTO_INCREMENT COMMENT '主键',
  `course` VARCHAR(255) NOT NULL COMMENT '预约课程',
  `student_name` VARCHAR(100) NOT NULL COMMENT '学生姓名',
  `contact_info` VARCHAR(255) NOT NULL COMMENT '联系方式',
  `school` VARCHAR(255) DEFAULT NULL COMMENT '预约校区',
  `remark` TEXT DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='课程预约表';

-- 消息表 (Msg) 建表SQL - 用于存储系统消息
CREATE TABLE IF NOT EXISTS `msg` (
  `id` INT AUTO_INCREMENT COMMENT '主键',
  `message_type` VARCHAR(50) NOT NULL COMMENT '消息类型：SYSTEM, USER, ASSISTANT',
  `text` TEXT COMMENT '消息内容',
  `metadata` JSON DEFAULT NULL COMMENT '消息元数据',
  `tool_calls` JSON DEFAULT NULL COMMENT '工具调用信息',
  `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='消息表';
