import axios from 'axios'
import { ElMessage } from 'element-plus'

/**
 * Axios 实例：统一 baseURL、超时、JWT 注入、Result 解包与错误处理
 * 说明：这里直接读写 localStorage，避免与 Vuex / Router 形成循环依赖
 */
const service = axios.create({
  baseURL: '/api',
  timeout: 15000,
  headers: { 'Content-Type': 'application/json;charset=UTF-8' }
})

const TOKEN_KEY = 'agri_token'
const USER_KEY = 'agri_user'

function clearAuthAndRedirect() {
  localStorage.removeItem(TOKEN_KEY)
  localStorage.removeItem(USER_KEY)
  if (!window.location.pathname.startsWith('/login')) {
    const redirect = encodeURIComponent(window.location.pathname + window.location.search)
    window.location.href = `/login?redirect=${redirect}`
  }
}

// 请求拦截器：自动携带 Token
service.interceptors.request.use(
  config => {
    const token = localStorage.getItem(TOKEN_KEY)
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  error => Promise.reject(error)
)

// 响应拦截器：解包统一返回结构 { code, message, data }
service.interceptors.response.use(
  response => {
    // 文件下载（blob）直接返回原始数据
    if (response.config && response.config.responseType === 'blob') {
      return response.data
    }
    const res = response.data
    if (res && res.code === 200) {
      return res.data
    }
    const message = (res && res.message) || '请求失败'
    if (res && res.code === 401) {
      ElMessage.error(message)
      clearAuthAndRedirect()
      return Promise.reject(new Error(message))
    }
    ElMessage.error(message)
    return Promise.reject(new Error(message))
  },
  error => {
    const status = error.response && error.response.status
    const body = error.response && error.response.data
    let message = (body && body.message) || error.message || '网络异常'
    if (status === 401) {
      ElMessage.error('登录已过期，请重新登录')
      clearAuthAndRedirect()
      return Promise.reject(error)
    }
    if (status === 403) message = (body && body.message) || '无权限访问'
    if (status === 404) message = (body && body.message) || '接口不存在'
    if (error.code === 'ECONNABORTED') message = '请求超时，请稍后重试'
    ElMessage.error(message)
    return Promise.reject(error)
  }
)

export default service
