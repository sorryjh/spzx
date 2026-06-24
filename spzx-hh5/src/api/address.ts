import request from './index'

export const getAddressList = () =>
  request.get('/user/userAddress/auth/findUserAddressList')

export const addAddress = (data: Record<string, any>) =>
  request.post('/user/userAddress/auth/save', data)

export const updateAddress = (data: Record<string, any>) =>
  request.put('/user/userAddress/auth/updateById', data)

export const deleteAddress = (id: number | string) =>
  request.delete(`/user/userAddress/auth/removeById/${id}`)
