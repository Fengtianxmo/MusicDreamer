// token服务模块，用于处理token的存储和获取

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

/**
 * 检查是否有token
 * @returns {boolean} 是否有token
 */
export const hasToken = () => {
  return !!getToken()
}

/**
 * 清除token
 */
export const clearToken = () => {
  localStorage.removeItem(TOKEN_KEY)
}

/**
 * 获取带Bearer前缀的token
 * @returns {string|null} 带Bearer前缀的token或null
 */
export const getBearerToken = () => {
  const token = getToken()
  return token ? `Bearer ${token}` : null
}