-- ============================================================
-- Growth Module Dev Seed
-- 用于本地开发环境快速看到 2026 奶茶裂变引流活动
-- ============================================================

SET NAMES utf8mb4;

INSERT INTO mt_merchant (
  ID, TYPE, LOGO, NO, NAME, CONTACT, PHONE, ADDRESS, DESCRIPTION, CREATE_TIME, UPDATE_TIME, STATUS, OPERATOR
) VALUES (
  1, 'FOOD', '', '10001', 'Kitty 食间奶茶', '店长', '13800000000', '本地开发门店',
  '本地开发默认商户，用于增长活动联调', NOW(), NOW(), 'A', 'seed'
) ON DUPLICATE KEY UPDATE
  NO = VALUES(NO),
  NAME = VALUES(NAME),
  STATUS = 'A',
  UPDATE_TIME = NOW();

INSERT INTO mt_store (
  ID, MERCHANT_ID, NAME, IS_DEFAULT, CONTACT, PHONE, ADDRESS, HOURS, DESCRIPTION, CREATE_TIME, UPDATE_TIME, STATUS, OPERATOR
) VALUES (
  1, 1, 'Kitty 食间 A08 店', 'Y', '店长', '13800000000', '本地开发门店', '10:00-22:00',
  '本地开发默认门店', NOW(), NOW(), 'A', 'seed'
) ON DUPLICATE KEY UPDATE
  MERCHANT_ID = VALUES(MERCHANT_ID),
  NAME = VALUES(NAME),
  IS_DEFAULT = 'Y',
  STATUS = 'A',
  UPDATE_TIME = NOW();

INSERT INTO mt_growth_activity (
  ID, MERCHANT_ID, STORE_ID, NAME, TYPE, STATUS, RULE_JSON, REWARD_JSON, START_TIME, END_TIME, DESCRIPTION, OPERATOR, CREATE_TIME, UPDATE_TIME
) VALUES
(
  1001, 1, 0, '老带新首单双方有礼', 'INVITE', 'A',
  '{"trigger":"FIRST_PAY","minOrderAmount":1,"maxRewardPerInvitor":20}',
  '{"invitorReward":{"type":"POINT","point":30,"description":"好友首单完成，邀请人得30积分"},"inviteeReward":{"type":"POINT","point":20,"description":"新人首单完成，得20积分"}}',
  '2026-01-01 00:00:00', '2026-12-31 23:59:59',
  '好友通过分享进入并完成首单后，双方自动获得奶茶积分奖励。', 'seed', NOW(), NOW()
),
(
  1002, 1, 0, '集 8 杯换 1 杯', 'STAMP', 'A',
  '{"trigger":"PAY","minOrderAmount":1,"stampsPerOrder":1,"totalStampsRequired":8}',
  '{"redeemReward":{"type":"COUPON","couponId":0,"description":"集满8杯可兑换门店奖励"}}',
  '2026-01-01 00:00:00', '2026-12-31 23:59:59',
  '每完成一笔有效奶茶订单自动集 1 个章，集满 8 个可兑换奖励。', 'seed', NOW(), NOW()
),
(
  1003, 1, 0, '社群分享领福利', 'SHARE', 'A',
  '{"trigger":"SHARE","dailyLimit":1}',
  '{"inviteeReward":{"type":"POINT","point":5,"description":"分享活动后可领取5积分"}}',
  '2026-01-01 00:00:00', '2026-12-31 23:59:59',
  '适合社群码、门店码、员工码等渠道引流，用户分享后可领取小额福利。', 'seed', NOW(), NOW()
)
ON DUPLICATE KEY UPDATE
  NAME = VALUES(NAME),
  TYPE = VALUES(TYPE),
  STATUS = 'A',
  RULE_JSON = VALUES(RULE_JSON),
  REWARD_JSON = VALUES(REWARD_JSON),
  START_TIME = VALUES(START_TIME),
  END_TIME = VALUES(END_TIME),
  DESCRIPTION = VALUES(DESCRIPTION),
  UPDATE_TIME = NOW();

INSERT INTO mt_growth_channel (
  ID, MERCHANT_ID, STORE_ID, ACTIVITY_ID, CODE, NAME, TYPE, STATUS, RULE_JSON, EXT_JSON, OPERATOR, CREATE_TIME, UPDATE_TIME
) VALUES
(
  1001, 1, 0, 1001, 'member_share', '会员分享', 'MEMBER', 'A', '{}',
  '{"scene":"client_share"}', 'seed', NOW(), NOW()
),
(
  1002, 1, 1, 1002, 'store_a08', 'A08 门店码', 'STORE', 'A', '{}',
  '{"scene":"store_qr","storeId":1}', 'seed', NOW(), NOW()
),
(
  1003, 1, 0, 1003, 'community_group', '社群码', 'COMMUNITY', 'A', '{}',
  '{"scene":"community"}', 'seed', NOW(), NOW()
)
ON DUPLICATE KEY UPDATE
  ACTIVITY_ID = VALUES(ACTIVITY_ID),
  NAME = VALUES(NAME),
  TYPE = VALUES(TYPE),
  STATUS = 'A',
  EXT_JSON = VALUES(EXT_JSON),
  UPDATE_TIME = NOW();
