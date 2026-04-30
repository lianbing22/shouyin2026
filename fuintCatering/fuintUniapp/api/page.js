import request from '@/utils/request'

// api地址
const apiUri = {
  home: 'clientApi/page/home',
  detail: 'clientApi/page/home'
}

// 页面数据
export function home() {
  return request.get(apiUri.home)
}

// 页面详情，当前后端复用首页页面接口
export function detail(pageId) {
  return request.get(apiUri.detail, { pageId })
}
