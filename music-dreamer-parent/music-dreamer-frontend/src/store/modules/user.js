import { defineStore } from 'pinia'
import { getToken, setToken } from '@/utils/tokenService.js'
import * as userService from '@/services/userService.js'

// 完整的用户store实现，使用外部服务模块
export const useUserStore = defineStore('user', {
  state: () => ({
    userInfo: null,
    isLoggedIn: false,
    token: getToken()
  }),
  
  getters: {
    isAuthenticated: (state) => state.isLoggedIn && !!state.token,
    userId: (state) => state.userInfo?.id,
    username: (state) => state.userInfo?.username
  },
  
  actions: {
    // 从userService导入的功能
    async login(username, password) {
      try {
        const response = await userService.login(username, password)
        const { token, userInfo } = response.data
        this.setToken(token)
        this.setUserInfo(userInfo)
        return response
      } catch (error) {
        console.error('登录失败:', error)
        throw error
      }
    },
    
    async register(userData) {
      try {
        const response = await userService.register(userData)
        return response
      } catch (error) {
        console.error('注册失败:', error)
        throw error
      }
    },
    
    async fetchUserInfo() {
      if (!this.token) return
      
      try {
        const response = await userService.getUserInfo()
        this.setUserInfo(response.data)
      } catch (error) {
        console.error('获取用户信息失败:', error)
        this.logout()
      }
    },
    
    setToken(token) {
      this.token = token
      setToken(token)
    },
    
    setUserInfo(userInfo) {
      this.userInfo = userInfo
      this.isLoggedIn = true
    },
    
    async login(username, password) {
      try {
        // 模拟登录成功
        const mockResponse = {
          data: {
            token: 'mock-token-123',
            userInfo: {
              id: 1,
              username: username
            }
          }
        }
        
        this.setToken(mockResponse.data.token)
        this.setUserInfo(mockResponse.data.userInfo)
        return mockResponse
      } catch (error) {
        console.error('登录失败:', error)
        throw error
      }
    },
    
    logout() {
      this.setToken(null)
      this.userInfo = null
      this.isLoggedIn = false
    }
  }
})