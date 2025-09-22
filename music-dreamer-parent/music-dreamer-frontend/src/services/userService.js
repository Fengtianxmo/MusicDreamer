import axios from '../utils/axios'

/**
 * 用户服务模块，处理所有与用户相关的API请求
 */

/**
 * 用户登录
 * @param {string} username - 用户名
 * @param {string} password - 密码
 * @returns {Promise} 登录结果
 */
export const login = async (username, password) => {
  try {
    const response = await axios.post('/api/user/login', {
      username,
      password
    })
    return response.data
  } catch (error) {
    console.error('登录失败:', error)
    throw error
  }
}

/**
 * 用户注册
 * @param {Object} userData - 用户注册信息
 * @returns {Promise} 注册结果
 */
export const register = async (userData) => {
  try {
    const response = await axios.post('/api/user/register', userData)
    return response.data
  } catch (error) {
    console.error('注册失败:', error)
    throw error
  }
}

/**
 * 获取用户信息
 * @returns {Promise} 用户信息
 */
export const getUserInfo = async () => {
  try {
    const response = await axios.get('/api/user/info')
    return response.data
  } catch (error) {
    console.error('获取用户信息失败:', error)
    throw error
  }
}

/**
 * 激活用户账户
 * @param {string} activationCode - 激活码
 * @returns {Promise} 激活结果
 */
export const activateAccount = async (activationCode) => {
  try {
    const response = await axios.get(`/api/user/activate/${activationCode}`)
    return response.data
  } catch (error) {
    console.error('账户激活失败:', error)
    throw error
  }
}

/**
 * 重置密码请求
 * @param {string} email - 用户邮箱
 * @returns {Promise} 请求结果
 */
export const requestPasswordReset = async (email) => {
  try {
    const response = await axios.post('/api/user/reset-password/request', {
      email
    })
    return response.data
  } catch (error) {
    console.error('重置密码请求失败:', error)
    throw error
  }
}

/**
 * 重置密码
 * @param {string} token - 重置密码令牌
 * @param {string} newPassword - 新密码
 * @returns {Promise} 重置结果
 */
export const resetPassword = async (token, newPassword) => {
  try {
    const response = await axios.post('/api/user/reset-password', {
      token,
      newPassword
    })
    return response.data
  } catch (error) {
    console.error('重置密码失败:', error)
    throw error
  }
}