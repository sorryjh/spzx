import axios from 'axios'
import type { InternalAxiosRequestConfig, AxiosResponse, AxiosRequestConfig } from 'axios'

interface Result<T = any> {
  code: number
  message: string
  data: T
}

interface TypedRequest {
  get<T = any>(url: string, config?: AxiosRequestConfig): Promise<T>
  post<T = any>(url: string, data?: any, config?: AxiosRequestConfig): Promise<T>
  put<T = any>(url: string, data?: any, config?: AxiosRequestConfig): Promise<T>
  delete<T = any>(url: string, config?: AxiosRequestConfig): Promise<T>
}

const instance = axios.create({
  baseURL: 'http://192.168.252.132:8500/api',
  timeout: 10000,
})

instance.interceptors.request.use(
  (config: InternalAxiosRequestConfig) => {
    const token = localStorage.getItem('token')
    if (token) {
      config.headers.token = token
    }
    return config
  },
  (error) => Promise.reject(error),
)

instance.interceptors.response.use(
  (response: AxiosResponse<Result>) => {
    const res = response.data
    if (res.code === 208) {
      localStorage.removeItem('token')
      window.location.href = '/login'
      return Promise.reject(new Error(res.message || '未授权，请重新登录'))
    }
    if (res.code === 200) {
      return res.data as any
    }
    return Promise.reject(new Error(res.message || '请求失败'))
  },
  (error) => Promise.reject(error),
)

const request: TypedRequest = {
  get: (url, config?) => instance.get(url, config) as Promise<any>,
  post: (url, data?, config?) => instance.post(url, data, config) as Promise<any>,
  put: (url, data?, config?) => instance.put(url, data, config) as Promise<any>,
  delete: (url, config?) => instance.delete(url, config) as Promise<any>,
}

export default request
