import request from '@/utils/request'

// api地址
const api = {
  activityList: 'clientApi/growth/activityList',
  activityDetail: 'clientApi/growth/activityDetail',
  track: 'clientApi/growth/track',
  attribution: 'clientApi/growth/attribution',
  rewardList: 'clientApi/growth/rewardList',
  shareInfo: 'clientApi/growth/shareInfo',
  shareReward: 'clientApi/growth/shareReward',
  receiveReward: 'clientApi/growth/receiveReward',
  registerReward: 'clientApi/growth/registerReward',
  stampCard: 'clientApi/growth/stampCard',
  redeemStamp: 'clientApi/growth/redeemStamp'
}

const buildOptions = (option) => ({
  isPrompt: true,
  load: true,
  ...option
})

// 活动聚合列表
export const activityList = (param = {}, option) => {
  return request.get(api.activityList, param, buildOptions(option))
}

// 活动详情
export const activityDetail = (param = {}, option) => {
  return request.get(api.activityDetail, param, buildOptions(option))
}

// 增长事件上报
export const track = (param = {}, option) => {
  return request.post(api.track, param, buildOptions({
    isPrompt: false,
    load: false,
    ...option
  }))
}

// 访问归因上报
export const attribution = (param = {}, option) => {
  return request.post(api.attribution, param, buildOptions({
    isPrompt: false,
    load: false,
    ...option
  }))
}

// 奖励列表
export const rewardList = (param = {}, option) => {
  return request.get(api.rewardList, param, buildOptions(option))
}

// 分享信息
export const shareInfo = (param = {}, option) => {
  return request.get(api.shareInfo, param, buildOptions(option))
}

// 分享领券
export const shareReward = (param = {}, option) => {
  return request.post(api.shareReward, param, buildOptions(option))
}

// 通用活动奖励领取
export const receiveReward = (param = {}, option) => {
  return request.post(api.receiveReward, param, buildOptions(option))
}

// 集章卡信息
export const stampCard = (param = {}, option) => {
  return request.get(api.stampCard, param, buildOptions(option))
}

// 集章卡兑换
export const redeemStamp = (param = {}, option) => {
  return request.post(api.redeemStamp, param, buildOptions(option))
}

// 注册奖励
export const registerReward = (param = {}, option) => {
  return request.post(api.registerReward, param, buildOptions(option))
}
