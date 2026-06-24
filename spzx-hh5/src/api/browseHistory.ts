import request from './index'

export const addBrowseHistory = (skuId: number) =>
  request.get(`/user/browseHistory/auth/add/${skuId}`)

export const getBrowseHistoryList = (): Promise<any[]> =>
  request.get('/user/browseHistory/auth/list')
