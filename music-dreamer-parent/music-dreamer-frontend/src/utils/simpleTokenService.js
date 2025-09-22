// 简化版token服务，不依赖任何外部模块

const TOKEN_KEY = 'token'

/**
 * 获取token
 * @returns {string|null} token值或null
 */
export const getToken = () => {
  return localStorage.getItem(TOKEN_KEY) || null
}

/**
 * 设置token
 * @param {string|null} token - 要设置的token，如果为null则删除token
 */
export const setToken = (token) => {
  if (token) {
    localStorage.setItem(TOKEN_KEY, token)
  } else {
    localStorage.removeItem(TOKEN_KEY)
  }
}