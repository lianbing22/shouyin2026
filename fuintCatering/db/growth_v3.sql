-- ============================================================
-- Growth Module V3 Migration
-- 目标：双奖励幂等、完整归因、渠道 ROI、风控审核基础字段。
-- ============================================================

SET NAMES utf8mb4;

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

DROP PROCEDURE IF EXISTS growth_drop_index_if_exists;
DELIMITER $$
CREATE PROCEDURE growth_drop_index_if_exists(
  IN table_name_param VARCHAR(64),
  IN index_name_param VARCHAR(64)
)
BEGIN
  IF EXISTS (
    SELECT 1 FROM INFORMATION_SCHEMA.STATISTICS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = table_name_param
      AND INDEX_NAME = index_name_param
  ) THEN
    SET @growth_sql = CONCAT('ALTER TABLE ', table_name_param, ' DROP INDEX ', index_name_param);
    PREPARE stmt FROM @growth_sql;
    EXECUTE stmt;
    DEALLOCATE PREPARE stmt;
  END IF;
END$$
DELIMITER ;

CALL growth_add_column_if_missing('mt_growth_reward', 'CHANNEL_CODE', 'CHANNEL_CODE VARCHAR(64) DEFAULT NULL COMMENT ''渠道编码'' AFTER CHANNEL_ID');
CALL growth_add_column_if_missing('mt_growth_reward', 'ORDER_SN', 'ORDER_SN VARCHAR(64) DEFAULT NULL COMMENT ''订单号'' AFTER ORDER_ID');
CALL growth_add_column_if_missing('mt_growth_reward', 'ORDER_AMOUNT', 'ORDER_AMOUNT DECIMAL(10,2) DEFAULT NULL COMMENT ''归因订单金额'' AFTER ORDER_SN');
CALL growth_add_column_if_missing('mt_growth_reward', 'AUDIT_REASON', 'AUDIT_REASON VARCHAR(512) DEFAULT NULL COMMENT ''审核原因'' AFTER FAIL_REASON');

CALL growth_drop_index_if_exists('mt_growth_reward', 'uk_growth_reward_order_event');
CALL growth_add_index_if_missing('mt_growth_reward', 'uk_growth_reward_order_activity_user_target', 'UNIQUE KEY uk_growth_reward_order_activity_user_target (ORDER_ID, ACTIVITY_ID, USER_ID, TARGET_TYPE)');
CALL growth_add_index_if_missing('mt_growth_reward', 'idx_growth_reward_channel_code', 'KEY idx_growth_reward_channel_code (CHANNEL_CODE)');
CALL growth_add_index_if_missing('mt_growth_event', 'idx_growth_event_channel_code', 'KEY idx_growth_event_channel_code (CHANNEL_CODE)');
CALL growth_add_index_if_missing('mt_growth_risk_log', 'idx_growth_risk_status', 'KEY idx_growth_risk_status (STATUS)');

DROP PROCEDURE IF EXISTS growth_add_column_if_missing;
DROP PROCEDURE IF EXISTS growth_add_index_if_missing;
DROP PROCEDURE IF EXISTS growth_drop_index_if_exists;
