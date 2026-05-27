-- ============================================================
-- 健身房管理系统 - 数据库初始化脚本
-- MySQL 8.x, charset utf8mb4
-- ============================================================

CREATE DATABASE IF NOT EXISTS gym_management
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_unicode_ci;

USE gym_management;

-- ----------------------------
-- 1. 管理员表 (admin)
-- ----------------------------
DROP TABLE IF EXISTS `admin`;
CREATE TABLE `admin` (
  `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '管理员ID',
  `username`    VARCHAR(64)  NOT NULL COMMENT '登录账号',
  `password`    VARCHAR(256) NOT NULL COMMENT '加密密码(BCrypt)',
  `name`        VARCHAR(64)  NOT NULL COMMENT '真实姓名',
  `phone`       VARCHAR(20)  DEFAULT NULL COMMENT '联系电话',
  `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_admin_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='管理员表';

-- ----------------------------
-- 2. 会员表 (member)
-- ----------------------------
DROP TABLE IF EXISTS `member`;
CREATE TABLE `member` (
  `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '会员ID',
  `username`    VARCHAR(64)  NOT NULL COMMENT '登录账号',
  `password`    VARCHAR(256) NOT NULL COMMENT '加密密码(BCrypt)',
  `name`        VARCHAR(64)  NOT NULL COMMENT '真实姓名',
  `phone`       VARCHAR(20)  DEFAULT NULL COMMENT '联系电话',
  `age`         INT          DEFAULT NULL COMMENT '年龄',
  `gender`      VARCHAR(10)  DEFAULT NULL COMMENT '性别(MALE/FEMALE)',
  `card_type`   VARCHAR(20)  NOT NULL DEFAULT 'TIME' COMMENT '卡类型: MONTH-月卡, QUARTER-季卡, YEAR-年卡, TIME-次卡',
  `card_expire` DATE         DEFAULT NULL COMMENT '会员卡有效期截止日期',
  `avatar`      TEXT         DEFAULT NULL COMMENT '头像(Base64编码)',
  `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_member_username` (`username`),
  KEY `idx_member_name` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='会员表';

-- ----------------------------
-- 3. 员工表 (employee)
-- ----------------------------
DROP TABLE IF EXISTS `employee`;
CREATE TABLE `employee` (
  `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '员工ID',
  `name`        VARCHAR(64)  NOT NULL COMMENT '员工姓名',
  `phone`       VARCHAR(20)  DEFAULT NULL COMMENT '联系电话',
  `position`    VARCHAR(64)  DEFAULT NULL COMMENT '职位(如教练/前台/保洁)',
  `salary`      DECIMAL(10,2) DEFAULT NULL COMMENT '薪资',
  `hire_date`   DATE         DEFAULT NULL COMMENT '入职日期',
  `avatar`      TEXT         DEFAULT NULL COMMENT '头像(Base64编码)',
  `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_employee_name` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='员工表';

-- ----------------------------
-- 4. 器材表 (equipment)
-- ----------------------------
DROP TABLE IF EXISTS `equipment`;
CREATE TABLE `equipment` (
  `id`            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '器材ID',
  `name`          VARCHAR(128) NOT NULL COMMENT '器材名称',
  `quantity`      INT          NOT NULL DEFAULT 1 COMMENT '数量',
  `status`        VARCHAR(20)  NOT NULL DEFAULT 'NORMAL' COMMENT '状态: NORMAL-正常, REPAIR-维修, SCRAP-报废',
  `location`      VARCHAR(128) DEFAULT NULL COMMENT '存放位置',
  `purchase_date` DATE         DEFAULT NULL COMMENT '购买日期',
  `create_time`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_equipment_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='器材表';

-- ----------------------------
-- 5. 课程表 (course)
-- ----------------------------
DROP TABLE IF EXISTS `course`;
CREATE TABLE `course` (
  `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '课程ID',
  `name`        VARCHAR(128) NOT NULL COMMENT '课程名称',
  `coach_id`    BIGINT       DEFAULT NULL COMMENT '教练ID(关联employee表)',
  `time`        VARCHAR(128) NOT NULL COMMENT '上课时间描述(如"每周一三五 18:00-19:00")',
  `capacity`    INT          NOT NULL DEFAULT 20 COMMENT '课程容量上限',
  `price`       DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '课程价格',
  `description` TEXT         DEFAULT NULL COMMENT '课程描述',
  `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_course_coach` (`coach_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='课程表';

-- ----------------------------
-- 6. 报名表 (enrollment)
-- ----------------------------
DROP TABLE IF EXISTS `enrollment`;
CREATE TABLE `enrollment` (
  `id`          BIGINT      NOT NULL AUTO_INCREMENT COMMENT '报名ID',
  `member_id`   BIGINT      NOT NULL COMMENT '会员ID',
  `course_id`   BIGINT      NOT NULL COMMENT '课程ID',
  `enroll_time` DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '报名时间',
  `status`      VARCHAR(20) NOT NULL DEFAULT 'ENROLLED' COMMENT '状态: ENROLLED-已报名, CANCELLED-已取消, COMPLETED-已完成',
  `create_time` DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_member_course` (`member_id`, `course_id`),
  KEY `idx_enroll_member` (`member_id`),
  KEY `idx_enroll_course` (`course_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='报名表';

-- ----------------------------
-- 7. 会话表 (chat_session)
-- ----------------------------
DROP TABLE IF EXISTS `chat_session`;
CREATE TABLE `chat_session` (
  `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '会话ID',
  `member_id`   BIGINT       NOT NULL COMMENT '会员ID',
  `title`       VARCHAR(256) NOT NULL DEFAULT '新对话' COMMENT '会话标题',
  `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_chat_session_member` (`member_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='AI聊天会话表';

-- ----------------------------
-- 8. 消息表 (chat_message)
-- ----------------------------
DROP TABLE IF EXISTS `chat_message`;
CREATE TABLE `chat_message` (
  `id`          BIGINT        NOT NULL AUTO_INCREMENT COMMENT '消息ID',
  `session_id`  BIGINT        NOT NULL COMMENT '会话ID',
  `role`        VARCHAR(20)   NOT NULL COMMENT '角色: user-用户, assistant-AI助手',
  `content`     TEXT          NOT NULL COMMENT '消息内容',
  `create_time` DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_chat_msg_session` (`session_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='AI聊天消息表';

-- ----------------------------
-- 9. 签到表 (check_in)
-- ----------------------------
DROP TABLE IF EXISTS `check_in`;
CREATE TABLE `check_in` (
  `id`             BIGINT   NOT NULL AUTO_INCREMENT COMMENT '签到ID',
  `member_id`      BIGINT   NOT NULL COMMENT '会员ID',
  `check_in_date`  DATE     NOT NULL COMMENT '签到日期',
  `check_in_time`  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '签到时间',
  `create_time`    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_checkin_member_date` (`member_id`, `check_in_date`),
  KEY `idx_checkin_member` (`member_id`),
  KEY `idx_checkin_date` (`check_in_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='签到表';

-- ----------------------------
-- 10. 训练记录表 (training_record)
-- ----------------------------
DROP TABLE IF EXISTS `training_record`;
CREATE TABLE `training_record` (
  `id`               BIGINT       NOT NULL AUTO_INCREMENT COMMENT '记录ID',
  `member_id`        BIGINT       NOT NULL COMMENT '会员ID',
  `exercise`         VARCHAR(128) NOT NULL COMMENT '训练动作',
  `sets`             INT          DEFAULT NULL COMMENT '组数',
  `reps`             INT          DEFAULT NULL COMMENT '次数',
  `weight`           DOUBLE       DEFAULT NULL COMMENT '重量(kg)',
  `duration_minutes` INT          DEFAULT NULL COMMENT '训练时长(分钟)',
  `notes`            TEXT         DEFAULT NULL COMMENT '备注',
  `record_date`      DATE         NOT NULL COMMENT '训练日期',
  `create_time`      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_training_member` (`member_id`),
  KEY `idx_training_date` (`record_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='训练记录表';

-- ----------------------------
-- 11. 续费申请表 (membership_renewal)
-- ----------------------------
DROP TABLE IF EXISTS `membership_renewal`;
CREATE TABLE `membership_renewal` (
  `id`              BIGINT       NOT NULL AUTO_INCREMENT COMMENT '申请ID',
  `member_id`       BIGINT       NOT NULL COMMENT '会员ID',
  `old_card_type`   VARCHAR(20)  DEFAULT NULL COMMENT '旧卡类型',
  `new_card_type`   VARCHAR(20)  NOT NULL COMMENT '新卡类型: MONTH/QUARTER/YEAR',
  `renew_duration`  INT          NOT NULL COMMENT '续费时长(月)',
  `amount`          DECIMAL(10,2) NOT NULL COMMENT '续费金额',
  `status`          VARCHAR(20)  NOT NULL DEFAULT 'PENDING' COMMENT '状态: PENDING-待审批, APPROVED-已批准, REJECTED-已拒绝',
  `remark`          TEXT         DEFAULT NULL COMMENT '审核备注',
  `create_time`     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '申请时间',
  `update_time`     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '处理时间',
  PRIMARY KEY (`id`),
  KEY `idx_renewal_member` (`member_id`),
  KEY `idx_renewal_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='会员续费申请表';

-- ----------------------------
-- 12. 私教预约表 (pt_booking)
-- ----------------------------
DROP TABLE IF EXISTS `pt_booking`;
CREATE TABLE `pt_booking` (
  `id`           BIGINT      NOT NULL AUTO_INCREMENT COMMENT '预约ID',
  `member_id`    BIGINT      NOT NULL COMMENT '会员ID',
  `coach_id`     BIGINT      NOT NULL COMMENT '教练ID(关联employee表)',
  `booking_date` DATE        NOT NULL COMMENT '预约日期',
  `time_slot`    VARCHAR(50) NOT NULL COMMENT '预约时段(如 09:00-10:00)',
  `status`       VARCHAR(20) NOT NULL DEFAULT 'BOOKED' COMMENT '状态: BOOKED-已预约, CANCELLED-已取消',
  `notes`        TEXT        DEFAULT NULL COMMENT '备注',
  `create_time`  DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time`  DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_pt_booking_member` (`member_id`),
  KEY `idx_pt_booking_coach` (`coach_id`),
  KEY `idx_pt_booking_date` (`booking_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='私教预约表';

-- ----------------------------
-- 13. 通知表 (notification)
-- ----------------------------
DROP TABLE IF EXISTS `notification`;
CREATE TABLE `notification` (
  `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '通知ID',
  `member_id`   BIGINT       DEFAULT NULL COMMENT '目标会员ID(NULL=全员通知)',
  `title`       VARCHAR(256) NOT NULL COMMENT '通知标题',
  `content`     TEXT         NOT NULL COMMENT '通知内容',
  `type`        VARCHAR(50)  NOT NULL COMMENT '通知类型: SYSTEM/COURSE/RENEWAL/PT',
  `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '发送时间',
  PRIMARY KEY (`id`),
  KEY `idx_notification_member` (`member_id`),
  KEY `idx_notification_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统通知表';

-- ----------------------------
-- 14. 通知已读标记表 (notification_read)
-- ----------------------------
DROP TABLE IF EXISTS `notification_read`;
CREATE TABLE `notification_read` (
  `id`              BIGINT   NOT NULL AUTO_INCREMENT COMMENT '标记ID',
  `notification_id` BIGINT   NOT NULL COMMENT '通知ID',
  `member_id`       BIGINT   NOT NULL COMMENT '会员ID',
  `is_read`         TINYINT  NOT NULL DEFAULT 0 COMMENT '是否已读: 0-未读, 1-已读',
  `read_time`       DATETIME DEFAULT NULL COMMENT '阅读时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_notification_member` (`notification_id`, `member_id`),
  KEY `idx_nr_member` (`member_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='通知已读标记表';

-- ----------------------------
-- 15. 操作日志表 (operation_log)
-- ----------------------------
DROP TABLE IF EXISTS `operation_log`;
CREATE TABLE `operation_log` (
  `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '日志ID',
  `admin_id`    BIGINT       DEFAULT NULL COMMENT '操作管理员ID',
  `admin_name`  VARCHAR(64)  DEFAULT NULL COMMENT '操作管理员名称',
  `action`      VARCHAR(50)  NOT NULL COMMENT '操作类型: CREATE/UPDATE/DELETE',
  `target_type` VARCHAR(50)  NOT NULL COMMENT '操作目标: Member/Employee/Course/Equipment等',
  `target_id`   BIGINT       DEFAULT NULL COMMENT '目标数据ID',
  `detail`      TEXT         DEFAULT NULL COMMENT '操作详情(JSON格式)',
  `ip`          VARCHAR(50)  DEFAULT NULL COMMENT '操作IP地址',
  `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
  PRIMARY KEY (`id`),
  KEY `idx_oplog_action` (`action`),
  KEY `idx_oplog_time` (`create_time`),
  KEY `idx_oplog_admin` (`admin_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='管理员操作日志表';

-- ============================================================
-- 初始化数据由 Spring Boot DataInitializer 在首次启动时自动生成
-- 管理员账号: admin / 123456
-- 测试会员:   member1 / 123456, member2 / 123456
-- 密码通过 BCryptPasswordEncoder 加密，无需手动插入
-- ============================================================
