import axios from 'axios'
import { getToken, clearToken } from './tokenService'

// 创建axios实例
const service = axios.create({
  // 基础URL，用于拼接接口地址
  baseURL: '/api',
  // 请求超时时间
  timeout: 10000,
  // 请求头配置
  headers: {
    'Content-Type': 'application/json'
  }
})

// 请求拦截器
service.interceptors.request.use(
  config => {
    // 使用token服务获取token
    const token = getToken()
    
    // 如果存在token，添加到请求头
    if (token) {
      config.headers['Authorization'] = `Bearer ${token}`
    }
    
    return config
  },
  error => {
    // 处理请求错误
    console.error('请求错误:', error)
    return Promise.reject(error)
  }
)

// 响应拦截器
service.interceptors.response.use(
  response => {
    // 获取响应数据
    const res = response.data
    
    // 根据后端接口返回的状态码处理
    // 这里假设后端返回的数据格式为 { code: 状态码, message: 消息, data: 数据 }
    if (res.code !== 200) {
      // 处理错误情况
      console.error('请求失败:', res.message || '未知错误')
      
      // 特殊错误码处理
      if (res.code === 401) {
        // 未授权，清除token并跳转到登录页
        clearToken()
        window.location.href = '/login'
      }
      
      return Promise.reject(new Error(res.message || '请求失败'))
    }
    
    return res
  },
  error => {
    // 处理响应错误
    console.error('响应错误:', error)
    
    // 网络错误提示
    if (!error.response) {
      console.error('网络错误，请检查网络连接')
      return Promise.reject(error)
    }
    
    // 根据HTTP状态码处理
    const status = error.response.status
    switch (status) {
      case 401:
        // 未授权，清除token并跳转到登录页
        clearToken()
        window.location.href = '/login'
        break
      case 403:
        console.error('权限不足，请联系管理员')
        break
      case 404:
        console.error('请求的资源不存在')
        break
      case 500:
        console.error('服务器错误，请稍后重试')
        break
      default:
        console.error('请求失败，请稍后重试')
    }
    
    return Promise.reject(error)
  }
)

export default service