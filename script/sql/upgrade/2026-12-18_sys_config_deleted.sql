SET NAMES utf8mb4;
ALTER TABLE sys_config ADD COLUMN is_deleted tinyint DEFAULT 0 COMMENT '是否删除：0否 1是';
UPDATE sys_config SET is_deleted=1 WHERE config_id IN (4,5) OR config_key IN ('sys.account.captchaEnabled','sys.account.registerUser');