import request from './index'

export const getMyCoupons = (): Promise<any[]> =>
  request.get('/user/coupon/auth/list')

export const getCouponById = (id: number): Promise<any> =>
  request.get(`/user/coupon/auth/${id}`)

export const getNewUserCouponTemplates = (): Promise<any[]> =>
  request.get('/user/coupon/newUserCoupons')

export const claimNewUserCoupons = (): Promise<any[]> =>
  request.post('/user/coupon/auth/claimNewUserCoupons')

export const checkCouponClaimed = (): Promise<boolean> =>
  request.get('/user/coupon/auth/checkClaimed')
