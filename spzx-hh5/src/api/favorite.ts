import request from './index'

export const addCollect = (skuId: number) =>
  request.get(`/user/collect/auth/add/${skuId}`)

export const cancelCollect = (skuId: number) =>
  request.get(`/user/collect/auth/cancel/${skuId}`)

export const isCollected = (skuId: number): Promise<boolean> =>
  request.get(`/user/collect/auth/isCollected/${skuId}`)

export const getCollectList = (): Promise<any[]> =>
  request.get('/user/collect/auth/list')
