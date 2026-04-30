import request from '@/utils/request'

const api = {
  tableResolve: 'api/table/resolve',
  orderCreate: 'api/order/create',
  payCreate: 'api/pay/create',
  payStatus: 'api/order/pay-status',
}

export const resolveTable = (qrToken) => {
  return request.get(api.tableResolve, { qrToken })
}

export const createOrder = (param) => {
  return request.post(api.orderCreate, param)
}

export const createWechatPay = (param) => {
  return request.post(api.payCreate, param)
}

export const queryPayStatus = (orderId) => {
  return request.get(api.payStatus, { orderId })
}
