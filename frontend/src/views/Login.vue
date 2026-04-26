<template>
  <div class="login-container">
    <div class="login-background"></div>
    <div class="login-wrapper">
      <el-card shadow="hover" class="login-card">
        <template #header>
          <div class="login-header">
            <div class="logo-container">
              <el-icon class="system-logo"><Calendar /></el-icon>
            </div>
            <h1 class="system-title">历史文化学习系统</h1>
            <p class="login-subtitle">欢迎登录，开始您的历史文化之旅</p>
          </div>
        </template>
        <el-form :model="loginForm" :rules="loginRules" ref="loginFormRef" label-position="top">
          <el-form-item prop="username">
            <el-input 
              v-model="loginForm.username" 
              placeholder="请输入用户名" 
              prefix-icon="User" 
              class="login-input"
              :class="{ 'input-focus': focusedField === 'username' }"
              @focus="focusedField = 'username'"
              @blur="focusedField = ''"
            />
          </el-form-item>
          <el-form-item prop="password">
            <el-input 
              v-model="loginForm.password" 
              type="password" 
              placeholder="请输入密码" 
              prefix-icon="Lock" 
              show-password 
              class="login-input"
              :class="{ 'input-focus': focusedField === 'password' }"
              @focus="focusedField = 'password'"
              @blur="focusedField = ''"
            />
          </el-form-item>
          <el-form-item prop="captchaCode">
            <div class="captcha-row">
              <el-input 
                v-model="loginForm.captchaCode" 
                placeholder="请输入验证码" 
                prefix-icon="Key" 
                class="login-input captcha-input"
                :class="{ 'input-focus': focusedField === 'captcha' }"
                @focus="focusedField = 'captcha'"
                @blur="focusedField = ''"
              />
              <img 
                v-if="captchaImage" 
                :src="captchaImage" 
                alt="验证码" 
                class="captcha-img" 
                @click="getCaptcha" 
                title="点击刷新验证码"
              />
              <div v-else class="captcha-img captcha-placeholder" @click="getCaptcha">
                <span>加载中</span>
              </div>
            </div>
          </el-form-item>
          <el-form-item prop="userType">
            <div class="user-type-container">
              <span class="type-label">用户类型：</span>
              <el-radio-group v-model="loginForm.userType" class="type-options">
                <el-radio-button label="user" class="type-button">普通用户</el-radio-button>
                <el-radio-button label="admin" class="type-button">管理员</el-radio-button>
              </el-radio-group>
            </div>
          </el-form-item>

          <el-form-item>
            <el-button 
              type="primary" 
              @click="handleLogin" 
              class="login-btn"
              :loading="loading"
            >
              <el-icon v-if="!loading"><Check /></el-icon>
              <span>{{ loading ? '登录中...' : '登录' }}</span>
            </el-button>
          </el-form-item>
          <div class="register-prompt">
            <span>还没有账号？</span>
            <el-link type="primary" :underline="false" @click="$router.push('/register')" class="register-link">立即注册</el-link>
          </div>
        </el-form>
      </el-card>

    </div>
  </div>
</template>

<script>
import { Calendar, Check, User, Lock, Key } from '@element-plus/icons-vue'

export default {
  name: 'Login',
  components: {
    Calendar,
    Check,
    User,
    Lock,
    Key
  },
  data() {
    return {
      loading: false,
      focusedField: '',
      captchaKey: '',
      captchaImage: '',
      loginForm: {
        username: '',
        password: '',
        captchaCode: '',
        userType: 'user'
      },
      loginRules: {
        username: [
          { required: true, message: '请输入用户名', trigger: 'blur' }
        ],
        password: [
          { required: true, message: '请输入密码', trigger: 'blur' }
        ],
        captchaCode: [
          { required: true, message: '请输入验证码', trigger: 'blur' },
          { min: 4, max: 4, message: '验证码为4位', trigger: 'blur' }
        ]
      }
    }
  },
  mounted() {
    this.getCaptcha();
  },
  methods: {
    async getCaptcha() {
      try {
        const response = await this.$axios.get('/api/auth/captcha');
        if (response.data.success) {
          this.captchaKey = response.data.captchaKey;
          this.captchaImage = response.data.captchaImage;
        }
      } catch (error) {
        console.error('获取验证码失败:', error);
      }
    },
    async handleLogin() {
      this.$refs.loginFormRef.validate(async (valid) => {
        if (valid) {
          this.loading = true;
          try {
            const response = await this.$axios.post('/api/auth/login', {
              username: this.loginForm.username,
              password: this.loginForm.password,
              userType: this.loginForm.userType,
              captchaKey: this.captchaKey,
              captchaCode: this.loginForm.captchaCode
            });
            
            if (response.data.success) {
              const user = response.data.user;
              this.loginSuccess(user);
            } else {
              this.$message.error(response.data.message || '登录失败');
              this.getCaptcha();
            }
          } catch (error) {
            console.error('登录请求失败:', error);
            if (error.response) {
              this.$message.error(`登录失败: ${error.response.data?.message || '服务器错误'}`);
            } else if (error.request) {
              this.$message.error('登录请求失败，请检查网络连接');
            } else {
              this.$message.error('登录请求配置错误');
            }
            this.getCaptcha();
          } finally {
            this.loading = false;
          }
        }
      });
    },
    loginSuccess(user) {
      localStorage.setItem('isLoggedIn', 'true');
      localStorage.setItem('userType', this.loginForm.userType);
      localStorage.setItem('username', user.username);
      localStorage.setItem('userId', String(user.id));
      
      this.$message.success('登录成功');
      this.$router.push('/');
    }
  }
}
</script>

<style scoped>
.login-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  position: relative;
  background: linear-gradient(135deg, #2c3e50 0%, #4b6cb7 50%, #182848 100%);
  padding: 20px;
  animation: gradientShift 15s ease infinite;
}

@keyframes gradientShift {
  0% { background-position: 0% 50%; }
  50% { background-position: 100% 50%; }
  100% { background-position: 0% 50%; }
}

.login-background {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-image: url('data:image/svg+xml,<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 1000 1000"><defs><pattern id="grid" width="60" height="60" patternUnits="userSpaceOnUse"><path d="M 60 0 L 0 0 0 60" fill="none" stroke="rgba(255,255,255,0.1)" stroke-width="1"/></pattern></defs><rect width="100%" height="100%" fill="url(%23grid)"/></svg>');
  opacity: 0.3;
  animation: gridMove 20s linear infinite;
}

@keyframes gridMove {
  0% { transform: translate(0, 0); }
  100% { transform: translate(60px, 60px); }
}

.login-wrapper {
  display: flex;
  flex-direction: column;
  align-items: center;
  z-index: 1;
  width: 100%;
  max-width: 480px;
}

.login-card {
  width: 100%;
  border-radius: 20px;
  box-shadow: 0 25px 70px rgba(0, 0, 0, 0.35);
  background: rgba(255, 255, 255, 0.96);
  backdrop-filter: blur(15px);
  overflow: hidden;
  transition: all 0.3s ease;
  transform: translateY(0);
}

.login-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 30px 80px rgba(0, 0, 0, 0.4);
}

.login-header {
  text-align: center;
  padding: 40px 20px 30px;
  background: linear-gradient(135deg, #1e3c72 0%, #2a5298 100%);
  color: white;
  margin: -20px -20px 30px -20px;
  position: relative;
  overflow: hidden;
}

.login-header::before {
  content: '';
  position: absolute;
  top: -50%;
  left: -50%;
  width: 200%;
  height: 200%;
  background: radial-gradient(circle, rgba(255,255,255,0.1) 0%, transparent 70%);
  animation: pulse 6s ease-in-out infinite;
}

@keyframes pulse {
  0% { transform: scale(0.8); opacity: 0.5; }
  50% { transform: scale(1.2); opacity: 0; }
  100% { transform: scale(0.8); opacity: 0.5; }
}

.logo-container {
  display: flex;
  justify-content: center;
  margin-bottom: 20px;
  position: relative;
  z-index: 1;
}

.system-logo {
  font-size: 48px;
  color: white;
  background: rgba(255, 255, 255, 0.2);
  border-radius: 50%;
  padding: 15px;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.2);
  transition: all 0.3s ease;
}

.system-logo:hover {
  transform: rotate(15deg) scale(1.1);
  box-shadow: 0 6px 20px rgba(0, 0, 0, 0.3);
}

.system-title {
  margin: 0 0 10px 0;
  font-size: 32px;
  font-weight: bold;
  text-shadow: 2px 2px 4px rgba(0, 0, 0, 0.3);
  position: relative;
  z-index: 1;
  letter-spacing: 1px;
}

.login-subtitle {
  margin: 0;
  font-size: 16px;
  opacity: 0.9;
  font-weight: 300;
  position: relative;
  z-index: 1;
}

.login-input {
  border-radius: 10px;
  height: 55px;
  font-size: 16px;
  border: 2px solid #e0e0e0;
  transition: all 0.3s ease;
  background: rgba(255, 255, 255, 0.9);
}

.login-input:focus {
  border-color: #4b6cb7;
  box-shadow: 0 0 0 3px rgba(75, 108, 183, 0.15);
  transform: translateY(-1px);
}

.input-focus {
  border-color: #4b6cb7 !important;
  box-shadow: 0 0 0 3px rgba(75, 108, 183, 0.15) !important;
}

.captcha-row {
  display: flex;
  align-items: center;
  gap: 12px;
  width: 100%;
}

.captcha-input {
  flex: 1;
}

.captcha-img {
  height: 55px;
  width: 130px;
  border-radius: 10px;
  border: 2px solid #e0e0e0;
  cursor: pointer;
  transition: all 0.3s ease;
  object-fit: cover;
  flex-shrink: 0;
  background: #f5f7fa;
}

.captcha-img:hover {
  border-color: #4b6cb7;
  box-shadow: 0 0 0 3px rgba(75, 108, 183, 0.15);
  transform: translateY(-1px);
}

.captcha-placeholder {
  display: flex;
  align-items: center;
  justify-content: center;
  color: #909399;
  font-size: 13px;
}

.user-type-container {
  display: flex;
  align-items: center;
  gap: 15px;
  margin-bottom: 15px;
  padding: 0 5px;
}

.type-label {
  font-size: 14px;
  color: #606266;
  font-weight: 500;
  min-width: 80px;
}

.type-options {
  flex: 1;
}

.type-button {
  border-radius: 8px !important;
  transition: all 0.3s ease !important;
}

.type-button:hover {
  transform: translateY(-1px);
}

.login-btn {
  width: 100%;
  height: 55px;
  font-size: 18px;
  font-weight: bold;
  border-radius: 10px;
  background: linear-gradient(135deg, #1e3c72 0%, #2a5298 100%);
  border: none;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  padding: 0 20px;
}

.login-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 10px 25px rgba(30, 60, 114, 0.4);
  background: linear-gradient(135deg, #2a5298 0%, #1e3c72 100%);
}

.login-btn:active {
  transform: translateY(0);
}

.register-prompt {
  display: flex;
  justify-content: center;
  align-items: center;
  margin-top: 25px;
  font-size: 14px;
  color: #606266;
  gap: 10px;
}

.register-link {
  transition: all 0.3s ease;
  font-weight: 500;
}

.register-link:hover {
  color: #1e3c72 !important;
  text-decoration: underline !important;
  transform: translateY(-1px);
}

/* 响应式设计 */
@media (max-width: 480px) {
  .login-card {
    margin: 0 15px;
  }
  
  .system-title {
    font-size: 28px;
  }
  
  .login-subtitle {
    font-size: 14px;
  }
  
  .login-header {
    padding: 30px 20px 25px;
  }
  
  .system-logo {
    font-size: 40px;
    padding: 12px;
  }
  
  .login-input {
    height: 50px;
  }

  .captcha-img {
    height: 50px;
    width: 110px;
  }
  
  .login-btn {
    height: 50px;
    font-size: 16px;
  }
}

/* 表单动画 */
.el-form-item {
  transition: all 0.3s ease;
}

.el-form-item:focus-within {
  transform: translateX(5px);
}

/* 加载动画 */
.el-button--loading .el-icon-loading {
  animation: spin 1s linear infinite;
}

@keyframes spin {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}
</style>
