import request from './index'

export const addToCart = (skuId: number | string, skuNum: number) =>
  request.get(`/order/cart/auth/addToCart/${skuId}/${skuNum}`)

export const getCartList = () =>
  request.get('/order/cart/auth/cartList')

export const deleteCartItem = (skuId: number | string) =>
  request.delete(`/order/cart/auth/deleteCart/${skuId}`)

export const checkCart = (skuId: number | string, isChecked: number) =>
  request.get(`/order/cart/auth/checkCart/${skuId}/${isChecked}`)

export const allCheckCart = (isChecked: number) =>
  request.get(`/order/cart/auth/allCheckCart/${isChecked}`)

export const clearCart = () =>
  request.get('/order/cart/auth/clearCart')
