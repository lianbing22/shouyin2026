/**
 * 增长模块公共工具函数和常量
 */

// 活动类型映射
export const ACTIVITY_TYPE_MAP = {
  'INVITE': '邀请有礼',
  'SHARE': '分享领券',
  'STAMP': '集章卡',
  'MEMBER_DAY': '会员日',
  'BIRTHDAY': '生日福利',
  'NEW_PRODUCT': '新品推荐',
  'REGISTER': '新人注册',
  'coupon': '领券活动',
  'invite': '邀请活动',
  'stamp': '集章活动',
  'member_day': '会员日'
}

// 奖励状态映射
export const REWARD_STATUS_MAP = {
  'PENDING': '待发放',
  'AUDITING': '审核中',
  'GRANTED': '已发放',
  'FAILED': '发放失败',
  'CANCELED': '已取消',
  'REVOKED': '已撤销'
}

// 奖励状态颜色映射
export const REWARD_STATUS_COLOR_MAP = {
  'PENDING': '#999999',
  'AUDITING': '#F4A261',
  'GRANTED': '#2A9D8F',
  'FAILED': '#E76F51',
  'CANCELED': '#CCCCCC',
  'REVOKED': '#CCCCCC'
}

// 奖励类型映射
export const REWARD_TYPE_MAP = {
  'POINT': '积分',
  'COUPON': '优惠券',
  'BALANCE': '余额'
}

/**
 * 获取活动类型文本
 */
export function getActivityTypeText(item) {
  const type = item.type || item.activityType || ''
  if (ACTIVITY_TYPE_MAP[type]) return ACTIVITY_TYPE_MAP[type]
  return item.typeName || '福利'
}

/**
 * 获取活动类型名称（详情页用）
 */
export function getTypeName(item) {
  const type = item.type || item.activityType
  const map = {
    coupon: '领券活动',
    invite: '邀请活动',
    stamp: '集章活动',
    member_day: '会员日',
    SHARE: '领券活动',
    INVITE: '邀请活动',
    STAMP: '集章活动',
    MEMBER_DAY: '会员日',
    BIRTHDAY: '生日福利',
    NEW_PRODUCT: '新品推荐',
    REGISTER: '新人注册'
  }
  return map[type] || '福利活动'
}

/**
 * 格式化日期
 * @param {string|number} value - 日期字符串或时间戳
 * @param {boolean} withTime - 是否包含时间
 * @returns {string}
 */
export function formatDate(value, withTime) {
  if (!value) {
    return ''
  }
  if (typeof value === 'string' && /^\d{4}-\d{2}-\d{2}/.test(value)) {
    return withTime ? value.slice(0, 16) : value.slice(0, 10)
  }
  const timestamp = Number(value)
  const date = Number.isNaN(timestamp)
    ? new Date(String(value).replace(/-/g, '/'))
    : new Date(timestamp.toString().length === 10 ? timestamp * 1000 : timestamp)
  if (Number.isNaN(date.getTime())) {
    return String(value)
  }
  const pad = num => num < 10 ? `0${num}` : `${num}`
  if (withTime) {
    return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())} ${pad(date.getHours())}:${pad(date.getMinutes())}`
  }
  return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())}`
}

/**
 * 格式化活动时间文本
 */
export function activityTimeText(item) {
  const start = formatDate(item.startTime || item.beginTime)
  const end = formatDate(item.endTime)
  if (start && end) {
    return `${start} 至 ${end}`
  }
  return start || end || '长期有效'
}

/**
 * 格式化奖励金额文本
 */
export function formatRewardText(reward) {
  if (!reward) return ''
  if (reward.point && reward.point > 0) return `${reward.point}积分`
  if (reward.couponId) return '优惠券'
  if (reward.couponName) return reward.couponName
  if (reward.amount && reward.amount > 0) return `¥${reward.amount}`
  return reward.rewardName || reward.name || ''
}

/**
 * 获取奖励状态文本
 */
export function getRewardStatusText(status) {
  return REWARD_STATUS_MAP[status] || status || '未知'
}

/**
 * 获取奖励状态颜色
 */
export function getRewardStatusColor(status) {
  return REWARD_STATUS_COLOR_MAP[status] || '#999999'
}
