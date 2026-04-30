import request from '@/utils/request'

// api地址
const api = {
  activityList: 'merchantApi/growth/activityList',
  saveActivity: 'merchantApi/growth/saveActivity',
  updateActivityStatus: 'merchantApi/growth/updateActivityStatus',
  activityInfo: 'merchantApi/growth/activityInfo',
  channelList: 'merchantApi/growth/channelList',
  saveChannel: 'merchantApi/growth/saveChannel',
  channelQrCode: 'merchantApi/growth/channelQrCode',
  dashboard: 'merchantApi/growth/dashboard',
  rewardList: 'merchantApi/growth/rewardList',
  activityTypes: 'merchantApi/growth/activityTypes',
  stampList: 'merchantApi/growth/stampList',
  riskList: 'merchantApi/growth/riskList',
  riskAudit: 'merchantApi/growth/riskAudit'
}

// 活动列表
export const activityList = (param, option) => {
  return request.post(api.activityList, param, option)
}

// 保存活动
export const saveActivity = (param, option) => {
  return request.post(api.saveActivity, param, option)
}

// 更新活动状态
export const updateActivityStatus = (param, option) => {
  return request.post(api.updateActivityStatus, param, option)
}

// 活动详情
export const activityInfo = (param, option) => {
  return request.post(api.activityInfo, param, option)
}

// 渠道列表
export const channelList = (param, option) => {
  return request.post(api.channelList, param, option)
}

// 保存渠道
export const saveChannel = (param, option) => {
  return request.post(api.saveChannel, param, option)
}

// 渠道码
export const channelQrCode = (param, option) => {
  return request.post(api.channelQrCode, param, option)
}

// 增长看板
export const dashboard = (param, option) => {
  return request.post(api.dashboard, param, option)
}

// 奖励记录
export const rewardList = (param, option) => {
  return request.post(api.rewardList, param, option)
}

// 活动类型
export const activityTypes = (param, option) => {
  return request.post(api.activityTypes, param, option)
}

// 集章卡列表
export const stampList = (param, option) => {
  return request.post(api.stampList, param, option)
}

// 风控日志
export const riskList = (param, option) => {
  return request.post(api.riskList, param, option)
}

// 风控审核
export const riskAudit = (param, option) => {
  return request.post(api.riskAudit, param, option)
}
