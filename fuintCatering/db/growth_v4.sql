-- ============================================================
-- Growth Module V4 Migration
-- 目标：奖励重试计数字段、事件表设备/IP、审核状态支持、Dashboard查询优化索引。
-- ============================================================

SET NAMES utf8mb4;

-- 如果存储过程已存在则先删除（幂等）
DROP PROCEDURE IF EXISTS growth_add_column_if_missing;
DELIMITER $$
CREATE PROCEDURE growth_add_column_if_missing(
  IN table_name_param VARCHAR(64),
  IN column_name_param VARCHAR(64),
  IN column_sql_param TEXT
)
BEGIN
  IF NOT EXISTS (
    SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = table_name_param
      AND COLUMN_NAME = column_name_param
  ) THEN
    SET @growth_sql = CONCAT('ALTER TABLE ', table_name_param, ' ADD COLUMN ', column_sql_param);
    PREPARE stmt FROM @growth_sql;
    EXECUTE stmt;
    DEALLOCATE PREPARE stmt;
  END IF;
END$$
DELIMITER ;

DROP PROCEDURE IF EXISTS growth_add_index_if_missing;
DELIMITER $$
CREATE PROCEDURE growth_add_index_if_missing(
  IN table_name_param VARCHAR(64),
  IN index_name_param VARCHAR(64),
  IN index_sql_param TEXT
)
BEGIN
  IF NOT EXISTS (
    SELECT 1 FROM INFORMATION_SCHEMA.STATISTICS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = table_name_param
      AND INDEX_NAME = index_name_param
  ) THEN
    SET @growth_sql = CONCAT('ALTER TABLE ', table_name_param, ' ADD ', index_sql_param);
    PREPARE stmt FROM @growth_sql;
    EXECUTE stmt;
    DEALLOCATE PREPARE stmt;
  END IF;
END$$
DELIMITER ;

DROP PROCEDURE IF EXISTS growth_modify_column_if_needed;
DELIMITER $$
CREATE PROCEDURE growth_modify_column_if_needed(
  IN table_name_param VARCHAR(64),
  IN column_name_param VARCHAR(64)
)
BEGIN
  -- 检查列的默认值是否已经是 PENDING，如果不是则修改
  IF EXISTS (
    SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = table_name_param
      AND COLUMN_NAME = column_name_param
      AND COLUMN_DEFAULT IS NULL
  ) THEN
    SET @growth_sql = CONCAT('ALTER TABLE ', table_name_param, ' MODIFY COLUMN ', column_name_param, ' VARCHAR(32) DEFAULT ''PENDING'' COMMENT ''奖励状态''');
    PREPARE stmt FROM @growth_sql;
    EXECUTE stmt;
    DEALLOCATE PREPARE stmt;
  END IF;
END$$
DELIMITER ;

-- 添加奖励重试计数字段（Agent A 需要）
CALL growth_add_column_if_missing('mt_growth_reward', 'RETRY_COUNT', 'RETRY_COUNT INT DEFAULT 0 COMMENT ''重试次数'' AFTER AUDIT_REASON');

-- 添加客户端IP到事件表
CALL growth_add_column_if_missing('mt_growth_event', 'CLIENT_IP', 'CLIENT_IP VARCHAR(64) DEFAULT NULL COMMENT ''客户端IP'' AFTER EVENT_TIME');

-- 添加设备ID到事件表
CALL growth_add_column_if_missing('mt_growth_event', 'DEVICE_ID', 'DEVICE_ID VARCHAR(128) DEFAULT NULL COMMENT ''设备ID'' AFTER CLIENT_IP');

-- 确保奖励状态的默认值为 PENDING
CALL growth_modify_column_if_needed('mt_growth_reward', 'REWARD_STATUS');

-- Dashboard 查询优化索引
CALL growth_add_index_if_missing('mt_growth_event', 'idx_growth_event_merchant_time', 'KEY idx_growth_event_merchant_time (MERCHANT_ID, EVENT_TIME)');
CALL growth_add_index_if_missing('mt_growth_reward', 'idx_growth_reward_merchant_time', 'KEY idx_growth_reward_merchant_time (MERCHANT_ID, CREATE_TIME)');

-- 清理存储过程
DROP PROCEDURE IF EXISTS growth_add_column_if_missing;
DROP PROCEDURE IF EXISTS growth_add_index_if_missing;
DROP PROCEDURE IF EXISTS growth_modify_column_if_needed;
