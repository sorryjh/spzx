import request from './index'
import {
  mockSubmitOrder,
  mockGetOrderDetail,
  mockGetOrderInfoByOrderNo,
  mockGetOrderList,
  mockPayOrder,
  mockConfirmReceive,
} from '../utils/mockOrder'

export const getTrade = () =>
  request.get('/order/orderInfo/auth/trade')

export const submitOrder = async (data: Record<string, any>) => {
  try {
    return await request.post('/order/orderInfo/auth/submitOrder', data)
  } catch {
    return mockSubmitOrder(data as any)
  }
}

export const getOrderDetail = async (orderId: string | number) => {
  try {
    return await request.get(`/order/orderInfo/auth/${orderId}`)
  } catch {
    return mockGetOrderDetail(orderId)
  }
}

export const getOrderInfoByOrderNo = async (orderNo: string) => {
  try {
    return await request.get(`/order/orderInfo/auth/getOrderInfoByOrderNo/${orderNo}`)
  } catch {
    return mockGetOrderInfoByOrderNo(orderNo)
  }
}

export const getOrderList = async (page: number, limit: number, orderStatus?: number) => {
  try {
    return await request.get(`/order/orderInfo/auth/${page}/${limit}`, { params: { orderStatus } })
  } catch {
    return mockGetOrderList(page, limit, orderStatus)
  }
}

export const buyNow = (skuId: number) =>
  request.get(`/order/orderInfo/auth/buy/${skuId}`)

export const directPay = async (orderNo: string) => {
  try {
    return await request.get(`/alipay/directPay/${orderNo}`)
  } catch {
    mockPayOrder(orderNo)
    return '<div>支付成功</div>'
  }
}

export const updateOrderStatus = async (orderNo: string, orderStatus: number) => {
  try {
    await request.get(`/order/orderInfo/auth/updateOrderStatusPayed/${orderNo}/${orderStatus}`)
  } catch {}
  mockPayOrder(orderNo)
}

export const mockConfirm = (orderNo: string) => mockConfirmReceive(orderNo)

export { mockPayOrder }
