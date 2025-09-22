<template>
  <div class="register-container">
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
    
    <!-- 注册表单卡片 -->
    <div class="register-form-wrapper">
      <!-- 品牌区域 -->
      <div class="register-header">
        <div class="logo-wrapper">
          <div class="music-logo">
            <svg width="48" height="48" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
              <path d="M12 3V19.5M12 19.5L5 13.5M12 19.5L19 13.5" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
              <circle cx="12" cy="12" r="3" stroke="currentColor" stroke-width="2"/>
            </svg>
          </div>
          <h1>Music Dreamer</h1>
        </div>
        <p class="slogan">开启您的音乐之旅</p>
        
        <!-- 特色标签 -->
        <div class="feature-tags">
          <span class="tag">免费注册</span>
          <span class="tag">立即体验</span>
          <span class="tag">专属音乐</span>
        </div>
      </div>
      
      <!-- 表单区域 -->
      <el-form
        ref="registerFormRef"
        :model="registerForm"
        :rules="registerRules"
        label-width="0"
        class="register-form"
      >
        <!-- 用户名输入 -->
        <el-form-item prop="username" class="form-item-custom">
          <el-input
            v-model="registerForm.username"
            placeholder="请输入用户名"
            :prefix-icon="UserFilled"
            clearable
            class="form-input"
          />
        </el-form-item>
        
        <!-- 密码输入 -->
        <el-form-item prop="password" class="form-item-custom">
          <el-input
            v-model="registerForm.password"
            placeholder="请输入密码（包含字母和数字）"
            :prefix-icon="Lock"
            show-password
            class="form-input"
          />
        </el-form-item>
        
        <!-- 确认密码输入 -->
        <el-form-item prop="confirmPassword" class="form-item-custom">
          <el-input
            v-model="registerForm.confirmPassword"
            placeholder="请再次输入密码"
            :prefix-icon="Lock"
            show-password
            class="form-input"
          />
        </el-form-item>
        
        <!-- 邮箱输入 -->
        <el-form-item prop="email" class="form-item-custom">
          <el-input
            v-model="registerForm.email"
            placeholder="请输入邮箱"
            :prefix-icon="Message"
            clearable
            class="form-input"
          />
        </el-form-item>
        
        <!-- 用户协议 -->
        <el-form-item class="agreement-item">
          <el-checkbox v-model="agreement" class="agreement-checkbox">
            <span class="agreement-text">
              我已阅读并同意 <a href="#" class="agreement-link">用户协议</a> 和 <a href="#" class="agreement-link">隐私政策</a>
            </span>
          </el-checkbox>
        </el-form-item>
        
        <!-- 注册按钮 -->
        <el-form-item>
          <el-button
            type="primary"
            :loading="isLoading"
            @click="handleRegister"
            class="register-button"
            :disabled="isLoading || !agreement"
          >
            注册
          </el-button>
        </el-form-item>
        
        <!-- 登录链接 -->
        <div class="register-footer">
          <span>已有账号？</span>
          <el-link type="primary" @click="goToLogin" class="login-link">立即登录</el-link>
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
import { UserFilled, Lock, Message } from '@element-plus/icons-vue'

const router = useRouter()
const userStore = useUserStore()
const registerFormRef = ref(null)
const isLoading = ref(false)
const agreement = ref(false)

const registerForm = reactive({
  username: '',
  password: '',
  confirmPassword: '',
  email: ''
})

const registerRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 2, max: 20, message: '用户名长度在 2 到 20 个字符', trigger: 'blur' },
    {
      validator: async (rule, value, callback) => {
        if (!value) {
          return callback(new Error('请输入用户名'))
        }
        // 这里可以添加用户名唯一性验证
        callback()
      },
      trigger: 'blur'
    }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度在 6 到 20 个字符', trigger: 'blur' },
    {
      pattern: /^(?=.*[A-Za-z])(?=.*\d)[A-Za-z\d]{6,20}$/,
      message: '密码必须包含字母和数字',
      trigger: 'blur'
    }
  ],
  confirmPassword: [
    { required: true, message: '请确认密码', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value !== registerForm.password) {
          callback(new Error('两次输入的密码不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    {
      type: 'email',
      message: '请输入有效的邮箱地址',
      trigger: 'blur'
    }
  ]
}

const handleRegister = async () => {
  // 表单验证
  const valid = await registerFormRef.value.validate().catch(error => {
    console.error('表单验证失败:', error)
    return false
  })
  
  if (!valid) {
    return
  }
  
  try {
    isLoading.value = true
    // 调用注册方法
    const result = await userStore.register({
      username: registerForm.username,
      password: registerForm.password,
      email: registerForm.email
    })
    
    if (result) {
      ElMessage.success('注册成功，请登录')
      // 跳转到登录页面
      router.push('/login')
    }
  } catch (error) {
    console.error('注册失败:', error)
    ElMessage.error(error.message || '注册失败，请稍后重试')
  } finally {
    isLoading.value = false
  }
}

const goToLogin = () => {
  router.push('/login')
}
</script>

<style scoped>
/* 主容器样式 */
.register-container {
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
  top: 30%;
  left: 15%;
  animation: float 8s ease-in-out infinite;
}

.music-note.note-2 {
  top: 50%;
  left: 80%;
  animation: float 10s ease-in-out infinite 2s;
}

.music-note.note-3 {
  top: 70%;
  left: 25%;
  animation: float 12s ease-in-out infinite 4s;
}

/* 注册表单卡片 */
.register-form-wrapper {
  width: 450px;
  background: rgba(255, 255, 255, 0.95);
  border-radius: 16px;
  padding: 48px;
  box-shadow: 0 20px 40px rgba(0, 0, 0, 0.15);
  backdrop-filter: blur(10px);
  z-index: 2;
  transition: transform 0.3s ease, box-shadow 0.3s ease;
}

.register-form-wrapper:hover {
  transform: translateY(-5px);
  box-shadow: 0 25px 50px rgba(0, 0, 0, 0.2);
}

/* 品牌区域 */
.register-header {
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

.register-header h1 {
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
.register-form {
  width: 100%;
  animation: fadeInUp 0.5s ease-out 0.4s both;
}

.form-item-custom {
  margin-bottom: 16px;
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
.el-input:nth-child(3) { animation-delay: 0.8s; }
.el-input:nth-child(4) { animation-delay: 0.9s; }
.el-form-item.agreement-item { animation-delay: 1s; }
.el-button.register-button { animation-delay: 1.1s; }
.register-footer { animation-delay: 1.2s; }

/* 用户协议 */
.agreement-item {
  margin-bottom: 24px;
}

.agreement-checkbox {
  --el-checkbox-font-size: 12px;
  display: flex;
  justify-content: center;
}

.agreement-text {
  color: #666;
}

.agreement-link {
  color: #1DB954;
  transition: color 0.3s ease;
}

.agreement-link:hover {
  color: #16a34a;
  text-decoration: underline;
}

/* 注册按钮 */
.register-button {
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

.register-button:hover:not(:disabled) {
  background: linear-gradient(135deg, #16a34a, #15803d);
  transform: translateY(-2px);
  box-shadow: 0 6px 16px rgba(29, 185, 84, 0.4);
}

.register-button:active:not(:disabled) {
  transform: translateY(0);
}

.register-button:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

/* 登录链接 */
.register-footer {
  text-align: center;
  margin-top: 24px;
  color: #666;
  font-size: 14px;
}

.login-link {
  color: #1DB954;
  transition: all 0.3s ease;
  margin-left: 4px;
}

.login-link:hover {
  color: #16a34a;
  transform: translateX(3px);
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
  .register-form-wrapper {
    width: 90%;
    max-width: 420px;
    padding: 32px 24px;
  }
  
  .register-header h1 {
    font-size: 28px;
  }
  
  .form-input {
    height: 44px;
  }
  
  .register-button {
    height: 46px;
  }
}

@media (max-width: 480px) {
  .register-form-wrapper {
    padding: 24px 20px;
  }
  
  .agreement-text {
    font-size: 11px;
  }
}
</style>