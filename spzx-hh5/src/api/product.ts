import request from './index'

export const getIndexData = () => request.get('/product/index')

export const getProductList = (page: number, limit: number, params?: Record<string, any>) =>
  request.get(`/product/${page}/${limit}`, { params })

export const getProductDetail = (skuId: number | string) =>
  request.get(`/product/sku/${skuId}`)

export const getCategoryTree = () =>
  request.get('/product/category/findCategoryTree')

export const getBrandList = () =>
  request.get('/product/brand/findAll')
