const STORAGE_KEY = 'spzx_mock_orders'

export interface MockOrder {
  orderId: number
  orderNo: string
  totalAmount: number
  orderStatus: number
  createTime: string
  payTime?: string
  userAddressId: number
  consignee: string
  consigneeTel: string
  deliveryAddress: string
  orderItemList: Array<{
    skuId: number
    skuName: string
    thumbImg: string
    skuPrice: number
    skuNum: number
  }>
  remark?: string
}

function getAll(): MockOrder[] {
  try {
    return JSON.parse(localStorage.getItem(STORAGE_KEY) || '[]')
  } catch {
    return []
  }
}

function saveAll(orders: MockOrder[]) {
  localStorage.setItem(STORAGE_KEY, JSON.stringify(orders))
}

function genOrderNo(): string {
  const now = new Date()
  const y = now.getFullYear()
  const m = String(now.getMonth() + 1).padStart(2, '0')
  const d = String(now.getDate()).padStart(2, '0')
  const h = String(now.getHours()).padStart(2, '0')
  const mi = String(now.getMinutes()).padStart(2, '0')
  const s = String(now.getSeconds()).padStart(2, '0')
  const rand = String(Math.floor(Math.random() * 10000)).padStart(4, '0')
  return `${y}${m}${d}${h}${mi}${s}${rand}`
}

export function mockSubmitOrder(data: {
  userAddressId: number
  consignee?: string
  consigneeTel?: string
  deliveryAddress?: string
  orderItemList: Array<{ skuId: number; skuName: string; thumbImg: string; skuPrice: number; skuNum: number }>
  remark?: string
}): MockOrder {
  const orders = getAll()
  const orderId = Date.now()
  const totalAmount = data.orderItemList.reduce((sum, item) => sum + Number(item.skuPrice) * item.skuNum, 0)

  const order: MockOrder = {
    orderId,
    orderNo: genOrderNo(),
    totalAmount,
    orderStatus: 0,
    createTime: new Date().toISOString(),
    userAddressId: data.userAddressId,
    consignee: data.consignee || '',
    consigneeTel: data.consigneeTel || '',
    deliveryAddress: data.deliveryAddress || '',
    orderItemList: data.orderItemList,
    remark: data.remark,
  }

  orders.unshift(order)
  saveAll(orders)
  return order
}

export function mockGetOrderDetail(orderId: number | string): MockOrder | undefined {
  const orders = getAll()
  return orders.find(o => String(o.orderId) === String(orderId))
}

export function mockGetOrderInfoByOrderNo(orderNo: string): MockOrder | undefined {
  const orders = getAll()
  return orders.find(o => o.orderNo === orderNo)
}

export function mockGetOrderList(page: number, limit: number, orderStatus?: number): { records: MockOrder[]; total: number } {
  let orders = getAll()
  if (orderStatus !== undefined && orderStatus !== -1) {
    orders = orders.filter(o => o.orderStatus === orderStatus)
  }
  const total = orders.length
  const start = (page - 1) * limit
  const records = orders.slice(start, start + limit)
  return { records, total }
}

export function mockPayOrder(orderNo: string): boolean {
  const orders = getAll()
  const idx = orders.findIndex(o => o.orderNo === orderNo)
  if (idx === -1) return false
  orders[idx].orderStatus = 1
  orders[idx].payTime = new Date().toISOString()
  saveAll(orders)
  return true
}

export function mockConfirmReceive(orderNo: string): boolean {
  const orders = getAll()
  const idx = orders.findIndex(o => o.orderNo === orderNo)
  if (idx === -1) return false
  orders[idx].orderStatus = 3
  saveAll(orders)
  return true
}
