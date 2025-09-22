<template>
  <div class="login-container">
    <!-- 动态背景效果 -->
    <div class="bg-decoration"></div>
    
    <!-- 动态音乐波形效果 -->
    <div class="music-wave-container">
      <div class="wave-bar" style="animation-delay: 0s"></div>
      <div class="wave-bar" style="animation-delay: 0.1s"></div>
      <div class="wave-bar" style="animation-delay: 0.2s"></div>
      <div class="wave-bar" style="animation-delay: 0.3s"></div>
      <div class="wave-bar" style="animation-delay: 0.4s"></div>
      <div class="wave-bar" style="animation-delay: 0.5s"></div>
      <div class="wave-bar" style="animation-delay: 0.6s"></div>
      <div class="wave-bar" style="animation-delay: 0.7s"></div>
      <div class="wave-bar" style="animation-delay: 0.8s"></div>
      <div class="wave-bar" style="animation-delay: 0.9s"></div>
    </div>
    
    <!-- 音乐符号动画 -->
    <div class="music-note note-1">♪</div>
    <div class="music-note note-2">♫</div>
    <div class="music-note note-3">♬</div>
    <div class="music-note note-4">♩</div>
    
    <!-- 登录表单卡片 -->
    <div class="login-form-wrapper">
      <!-- 品牌区域 -->
      <div class="login-header">
        <div class="logo-wrapper">
          <div class="music-logo">
            <svg width="48" height="48" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
              <path d="M12 3V19.5M12 19.5L5 13.5M12 19.5L19 13.5" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
              <circle cx="12" cy="12" r="3" stroke="currentColor" stroke-width="2"/>
            </svg>
          </div>
          <h1>Music Dreamer</h1>
        </div>
        <p class="slogan">释放你的音乐灵魂</p>
        
        <!-- 特色标签 -->
        <div class="feature-tags">
          <span class="tag">无限音乐</span>
          <span class="tag">智能推荐</span>
          <span class="tag">高品质</span>
        </div>
      </div>
      
      <!-- 表单区域 -->
      <el-form
        ref="loginFormRef"
        :model="loginForm"
        :rules="loginRules"
        label-width="0"
        class="login-form"
      >
        <!-- 用户名输入 -->
        <el-form-item prop="username" class="form-item-custom">
          <el-input
            v-model="loginForm.username"
            placeholder="请输入用户名"
            :prefix-icon="UserFilled"
            clearable
            class="form-input"
          />
        </el-form-item>
        
        <!-- 密码输入 -->
        <el-form-item prop="password" class="form-item-custom">
          <el-input
            v-model="loginForm.password"
            placeholder="请输入密码"
            :prefix-icon="Lock"
            show-password
            class="form-input"
          />
        </el-form-item>
        
        <!-- 操作区域 -->
        <el-form-item class="login-actions">
          <el-checkbox v-model="rememberMe" class="remember-me">
            <span class="checkbox-text">记住我</span>
          </el-checkbox>
          <el-link type="primary" @click="goToRegister" class="register-link">
            注册账号
          </el-link>
        </el-form-item>
        
        <!-- 登录按钮 -->
        <el-form-item>
          <el-button
            type="primary"
            :loading="isLoading"
            @click="handleLogin"
            class="login-button"
            :disabled="isLoading"
          >
            登录
          </el-button>
        </el-form-item>
        
        <!-- 分隔线 -->
        <div class="divider">
          <span class="divider-text">或</span>
        </div>
        
        <!-- 第三方登录 -->
        <div class="third-party-login">
          <el-button type="default" size="large" class="third-party-btn">
            <svg class="github-icon" viewBox="0 0 24 24" width="20" height="20">
              <path fill="currentColor" d="M12 0c-6.626 0-12 5.373-12 12 0 5.302 3.438 9.8 8.207 11.387.599.111.793-.261.793-.577v-2.234c-3.338.726-4.033-1.416-4.033-1.416-.546-1.387-1.333-1.756-1.333-1.756-1.089-.745.083-.729.083-.729 1.205.084 1.839 1.237 1.839 1.237 1.07 1.834 2.807 1.304 3.492.997.107-.775.418-1.305.762-1.604-2.665-.305-5.467-1.334-5.467-5.931 0-1.311.469-2.381 1.236-3.221-.124-.303-.535-1.524.117-3.176 0 0 1.008-.322 3.301 1.23.957-.266 1.983-.399 3.003-.404 1.02.005 2.047.138 3.006.404 2.291-1.552 3.297-1.23 3.297-1.23.653 1.653.242 2.874.118 3.176.77.84 1.235 1.911 1.235 3.221 0 4.609-2.807 5.624-5.479 5.921.43.372.823 1.102.823 2.222v3.293c0 .319.192.694.801.576 4.765-1.589 8.199-6.086 8.199-11.386 0-6.627-5.373-12-12-12z"/>
            </svg>
            GitHub
          </el-button>
          <el-button type="default" size="large" class="third-party-btn">
            <svg class="wechat-icon" viewBox="0 0 24 24" width="20" height="20">
              <path fill="currentColor" d="M20.447 20.452h-3.554v-5.569c0-1.328-.027-3.037-1.852-3.037-1.853 0-2.136 1.445-2.136 2.939v5.667H9.351V9h3.414v1.561h.046c.477-.9 1.637-1.85 3.37-1.85 3.601 0 4.267 2.37 4.267 5.455v6.286zM5.337 7.433c-1.144 0-2.063-.926-2.063-2.065 0-1.138.92-2.063 2.063-2.063 1.14 0 2.064.925 2.064 2.063 0 1.139-.925 2.065-2.064 2.065zm1.782 13.019H3.555V9h3.564v11.452zM22.225 0H1.771C.792 0 0 .774 0 1.729v20.542C0 23.227.792 24 1.771 24h20.451C23.2 24 24 23.227 24 22.271V1.729C24 .774 23.2 0 22.222 0h.003z"/>
            </svg>
            微信
          </el-button>
        </div>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../store/modules/user'
import { ElMessage } from 'element-plus'
import { UserFilled, Lock } from '@element-plus/icons-vue'

const router = useRouter()
const userStore = useUserStore()
const loginFormRef = ref(null)
const isLoading = ref(false)
const rememberMe = ref(false)

const loginForm = reactive({
  username: '',
  password: ''
})

const loginRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 2, max: 20, message: '用户名长度在 2 到 20 个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度在 6 到 20 个字符', trigger: 'blur' }
  ]
}

const handleLogin = async () => {
  // 表单验证
  const valid = await loginFormRef.value.validate().catch(error => {
    console.error('表单验证失败:', error)
    return false
  })
  
  if (!valid) {
    return
  }
  
  try {
    isLoading.value = true
    // 调用登录方法
    const result = await userStore.login(loginForm.username, loginForm.password)
    
    if (result) {
      // 记住我功能
      if (rememberMe.value) {
        localStorage.setItem('token', userStore.token)
      } else {
        sessionStorage.setItem('token', userStore.token)
      }
      
      ElMessage.success('登录成功')
      // 跳转到首页
      router.push('/')
    }
  } catch (error) {
    console.error('登录失败:', error)
    ElMessage.error(error.message || '登录失败，请稍后重试')
  } finally {
    isLoading.value = false
  }
}

const goToRegister = () => {
  router.push('/register')
}
</script>

<style scoped>
/* 主容器样式 */
.login-container {
  height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #1DB954 0%, #191414 100%);
  background-size: 200% 200%;
  animation: gradientBG 15s ease infinite;
  position: relative;
  overflow: hidden;
  font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
  min-height: 100vh;
  width: 100%;
}

/* 背景装饰增强 */
.bg-decoration {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-image: 
    radial-gradient(circle at 20% 30%, rgba(255, 255, 255, 0.1) 0%, transparent 20%),
    radial-gradient(circle at 80% 70%, rgba(255, 255, 255, 0.1) 0%, transparent 30%),
    radial-gradient(circle at 40% 80%, rgba(29, 185, 84, 0.2) 0%, transparent 25%),
    radial-gradient(circle at 70% 20%, rgba(29, 185, 84, 0.2) 0%, transparent 25%);
  z-index: 1;
  animation: backgroundShimmer 20s ease-in-out infinite;
}

/* 音乐波形效果 */
.music-wave-container {
  position: absolute;
  bottom: 0;
  left: 0;
  width: 100%;
  height: 120px;
  display: flex;
  align-items: flex-end;
  justify-content: center;
  gap: 8px;
  z-index: 1;
  opacity: 0.4;
}

.wave-bar {
  width: 8px;
  background: linear-gradient(to top, #1DB954, #4ade80);
  border-radius: 4px 4px 0 0;
  animation: waveAnimation 1.5s ease-in-out infinite;
}

/* 音乐符号动画增强 */
.music-note {
  position: absolute;
  font-size: 32px;
  color: rgba(255, 255, 255, 0.1);
  z-index: 1;
  font-family: serif;
}

.music-note.note-4 {
  top: 40%;
  right: 15%;
  animation: float 14s ease-in-out infinite 6s;
}

.music-note.note-1 {
  top: 20%;
  left: 10%;
  animation: float 8s ease-in-out infinite;
}

.music-note.note-2 {
  top: 60%;
  left: 85%;
  animation: float 10s ease-in-out infinite 2s;
}

.music-note.note-3 {
  top: 80%;
  left: 30%;
  animation: float 12s ease-in-out infinite 4s;
}

/* 登录表单卡片 */
.login-form-wrapper {
  width: 420px;
  background: rgba(255, 255, 255, 0.95);
  border-radius: 16px;
  padding: 48px;
  box-shadow: 0 20px 40px rgba(0, 0, 0, 0.15);
  backdrop-filter: blur(10px);
  z-index: 2;
  transition: transform 0.3s ease, box-shadow 0.3s ease;
}

.login-form-wrapper:hover {
  transform: translateY(-5px);
  box-shadow: 0 25px 50px rgba(0, 0, 0, 0.2);
}

/* 品牌区域 */
.login-header {
  text-align: center;
  margin-bottom: 40px;
}

.logo-wrapper {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12px;
  margin-bottom: 8px;
}

.music-logo {
  color: #1DB954;
  animation: pulse 2s ease-in-out infinite;
  filter: drop-shadow(0 0 10px rgba(29, 185, 84, 0.3));
}

.login-header h1 {
  font-size: 36px;
  color: #191414;
  margin: 0;
  font-weight: 800;
  background: linear-gradient(135deg, #1DB954, #333);
  -webkit-background-clip: text;
  background-clip: text;
  color: transparent;
  letter-spacing: -0.5px;
}

.slogan {
  color: #666;
  font-size: 14px;
  margin: 0;
  font-style: italic;
  animation: fadeInUp 0.5s ease-out 0.2s both;
}

/* 特色标签 */
.feature-tags {
  display: flex;
  justify-content: center;
  gap: 8px;
  margin-top: 16px;
  flex-wrap: wrap;
}

.tag {
  font-size: 12px;
  color: #1DB954;
  background-color: rgba(29, 185, 84, 0.1);
  padding: 4px 12px;
  border-radius: 20px;
  font-weight: 500;
  transition: all 0.3s ease;
}

.tag:hover {
  background-color: rgba(29, 185, 84, 0.2);
  transform: translateY(-2px);
}

/* 表单样式增强 */
.login-form {
  width: 100%;
  animation: fadeInUp 0.5s ease-out 0.4s both;
}

.form-item-custom {
  margin-bottom: 20px;
  position: relative;
}

.form-input {
  height: 48px;
  border-radius: 12px;
  border: 2px solid #e0e0e0;
  transition: all 0.3s ease;
  font-size: 15px;
}

.form-input:hover {
  border-color: #1DB954;
  background-color: rgba(29, 185, 84, 0.02);
}

.form-input:focus {
  border-color: #1DB954;
  box-shadow: 0 0 0 3px rgba(29, 185, 84, 0.1);
  background-color: white;
}

/* 表单输入动画效果 */
.el-input {
  animation: formInputSlideIn 0.4s ease-out both;
}

.el-input:nth-child(1) { animation-delay: 0.6s; }
.el-input:nth-child(2) { animation-delay: 0.7s; }
.el-form-item.login-actions { animation-delay: 0.8s; }
.el-button.login-button { animation-delay: 0.9s; }
.divider { animation-delay: 1s; }
.third-party-login { animation-delay: 1.1s; }

/* 操作区域 */
.login-actions {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.remember-me {
  --el-checkbox-font-size: 14px;
}

.checkbox-text {
  color: #666;
  transition: color 0.3s ease;
}

.remember-me:hover .checkbox-text {
  color: #1DB954;
}

.register-link {
  color: #1DB954;
  font-size: 14px;
  transition: all 0.3s ease;
}

.register-link:hover {
  color: #16a34a;
  transform: translateX(3px);
}

/* 登录按钮 */
.login-button {
  width: 100%;
  height: 50px;
  font-size: 16px;
  font-weight: 600;
  border-radius: 12px;
  background: linear-gradient(135deg, #1DB954, #16a34a);
  border: none;
  transition: all 0.3s ease;
  box-shadow: 0 4px 12px rgba(29, 185, 84, 0.3);
}

.login-button:hover:not(:disabled) {
  background: linear-gradient(135deg, #16a34a, #15803d);
  transform: translateY(-2px);
  box-shadow: 0 6px 16px rgba(29, 185, 84, 0.4);
}

.login-button:active:not(:disabled) {
  transform: translateY(0);
}

/* 分隔线 */
.divider {
  position: relative;
  height: 1px;
  background-color: #e0e0e0;
  margin: 30px 0;
  text-align: center;
}

.divider-text {
  position: relative;
  top: -10px;
  padding: 0 16px;
  background-color: rgba(255, 255, 255, 0.95);
  color: #999;
  font-size: 14px;
}

/* 第三方登录 */
.third-party-login {
  display: flex;
  gap: 12px;
}

.third-party-btn {
  flex: 1;
  height: 44px;
  border-radius: 12px;
  border: 2px solid #e0e0e0;
  background-color: white;
  transition: all 0.3s ease;
  font-size: 14px;
}

.third-party-btn:hover {
  border-color: #1DB954;
  color: #1DB954;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(29, 185, 84, 0.2);
}

.github-icon, .wechat-icon {
  margin-right: 6px;
}

/* 增强的动画效果 */
@keyframes gradientBG {
  0% {
    background-position: 0% 50%;
  }
  50% {
    background-position: 100% 50%;
  }
  100% {
    background-position: 0% 50%;
  }
}

@keyframes backgroundShimmer {
  0% {
    opacity: 0.7;
    transform: scale(1);
  }
  50% {
    opacity: 1;
    transform: scale(1.05);
  }
  100% {
    opacity: 0.7;
    transform: scale(1);
  }
}

@keyframes waveAnimation {
  0%, 100% {
    height: 20px;
  }
  50% {
    height: 100px;
  }
}

@keyframes float {
  0% {
    transform: translateY(0) rotate(0deg);
    opacity: 0.1;
  }
  50% {
    transform: translateY(-30px) rotate(15deg);
    opacity: 0.2;
  }
  100% {
    transform: translateY(0) rotate(0deg);
    opacity: 0.1;
  }
}

@keyframes pulse {
  0% {
    transform: scale(1);
    filter: drop-shadow(0 0 10px rgba(29, 185, 84, 0.3));
  }
  50% {
    transform: scale(1.1);
    filter: drop-shadow(0 0 20px rgba(29, 185, 84, 0.5));
  }
  100% {
    transform: scale(1);
    filter: drop-shadow(0 0 10px rgba(29, 185, 84, 0.3));
  }
}

@keyframes fadeInUp {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

@keyframes formInputSlideIn {
  from {
    opacity: 0;
    transform: translateX(-20px);
  }
  to {
    opacity: 1;
    transform: translateX(0);
  }
}

/* 响应式设计 */
@media (max-width: 768px) {
  .login-form-wrapper {
    width: 90%;
    max-width: 400px;
    padding: 32px 24px;
  }
  
  .login-header h1 {
    font-size: 28px;
  }
  
  .third-party-login {
    flex-direction: column;
  }
}

@media (max-width: 480px) {
  .login-form-wrapper {
    padding: 24px 20px;
  }
  
  .form-input {
    height: 44px;
  }
  
  .login-button {
    height: 46px;
  }
}
</style>