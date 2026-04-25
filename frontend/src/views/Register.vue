<template>
  <div class="register-container">
    <div class="register-background"></div>
    <div class="register-wrapper">
      <el-card shadow="hover" class="register-card">
        <template #header>
          <div class="register-header">
            <div class="logo-container">
              <el-icon class="system-logo"><Calendar /></el-icon>
            </div>
            <h1>历史文化学习系统</h1>
            <p>创建账号，开始您的历史文化之旅</p>
          </div>
        </template>
        <el-form :model="registerForm" :rules="registerRules" ref="registerFormRef" label-position="top">
          <el-form-item prop="username">
            <el-input v-model="registerForm.username" placeholder="请输入用户名" prefix-icon="User" class="register-input" />
          </el-form-item>
          <el-form-item prop="password">
            <el-input v-model="registerForm.password" type="password" placeholder="请输入密码" prefix-icon="Lock" show-password class="register-input" />
          </el-form-item>
          <el-form-item prop="confirmPassword">
            <el-input v-model="registerForm.confirmPassword" type="password" placeholder="请再次输入密码" prefix-icon="Lock" show-password class="register-input" />
          </el-form-item>
          <el-form-item prop="email">
            <el-input v-model="registerForm.email" placeholder="请输入邮箱" prefix-icon="Message" class="register-input" />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleRegister" class="register-btn" :loading="loading">
              <el-icon v-if="!loading"><Check /></el-icon>
              <span>{{ loading ? '注册中...' : '注册' }}</span>
            </el-button>
          </el-form-item>
          <div class="login-prompt">
            <span>已有账号？</span>
            <el-link type="primary" :underline="false" @click="$router.push('/login')" class="login-link">立即登录</el-link>
          </div>
        </el-form>
      </el-card>
    </div>
  </div>
</template>

<script>
import { Calendar, Check, User, Lock, Message } from '@element-plus/icons-vue'

export default {
  name: 'Register',
  components: {
    Calendar,
    Check,
    User,
    Lock,
    Message
  },
  data() {
    return {
      loading: false,
      registerForm: {
        username: '',
        password: '',
        confirmPassword: '',
        email: ''
      },
      registerRules: {
        username: [
          { required: true, message: '请输入用户名', trigger: 'blur' },
          { min: 3, max: 20, message: '用户名长度在 3 到 20 个字符', trigger: 'blur' }
        ],
        password: [
          { required: true, message: '请输入密码', trigger: 'blur' },
          { min: 6, max: 20, message: '密码长度在 6 到 20 个字符', trigger: 'blur' }
        ],
        confirmPassword: [
          { required: true, message: '请再次输入密码', trigger: 'blur' },
          {
            validator: (rule, value, callback) => {
              if (value !== this.registerForm.password) {
                callback(new Error('两次输入密码不一致'));
              } else {
                callback();
              }
            },
            trigger: 'blur'
          }
        ],
        email: [
          { required: true, message: '请输入邮箱', trigger: 'blur' },
          { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
        ]
      }
    }
  },
  methods: {
    async handleRegister() {
      this.$refs.registerFormRef.validate(async (valid) => {
        if (valid) {
          this.loading = true;
          try {
            const response = await this.$axios.post('/api/auth/register', {
              username: this.registerForm.username,
              password: this.registerForm.password,
              email: this.registerForm.email
            });
            
            if (response.data.success) {
              this.$message.success('注册成功，请登录');
              this.$router.push('/login');
            } else {
              this.$message.error(response.data.message || '注册失败');
            }
          } catch (error) {
            console.error('注册请求失败:', error);
            if (error.response?.data?.message) {
              this.$message.error(error.response.data.message);
            } else {
              this.$message.error('注册失败，请检查网络或稍后重试');
            }
          } finally {
            this.loading = false;
          }
        }
      });
    }
  }
}
</script>

<style scoped>
.register-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  position: relative;
  background: linear-gradient(135deg, #2c3e50 0%, #4b6cb7 50%, #182848 100%);
  padding: 20px;
}

.register-background {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-image: url('data:image/svg+xml,<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 1000 1000"><defs><pattern id="grid" width="60" height="60" patternUnits="userSpaceOnUse"><path d="M 60 0 L 0 0 0 60" fill="none" stroke="rgba(255,255,255,0.1)" stroke-width="1"/></pattern></defs><rect width="100%" height="100%" fill="url(%23grid)"/></svg>');
  opacity: 0.3;
}

.register-wrapper {
  display: flex;
  flex-direction: column;
  align-items: center;
  z-index: 1;
  width: 100%;
  max-width: 480px;
}

.register-card {
  width: 100%;
  border-radius: 20px;
  box-shadow: 0 25px 70px rgba(0, 0, 0, 0.35);
  background: rgba(255, 255, 255, 0.96);
  backdrop-filter: blur(15px);
  overflow: hidden;
  transition: all 0.3s ease;
}

.register-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 30px 80px rgba(0, 0, 0, 0.4);
}

.register-header {
  text-align: center;
  padding: 40px 20px 30px;
  background: linear-gradient(135deg, #1e3c72 0%, #2a5298 100%);
  color: white;
  margin: -20px -20px 30px -20px;
  position: relative;
  overflow: hidden;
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
}

.register-header h1 {
  margin: 0 0 10px 0;
  font-size: 28px;
  font-weight: bold;
  text-shadow: 2px 2px 4px rgba(0, 0, 0, 0.3);
  position: relative;
  z-index: 1;
  letter-spacing: 1px;
}

.register-header p {
  margin: 0;
  font-size: 16px;
  opacity: 0.9;
  font-weight: 300;
  position: relative;
  z-index: 1;
}

.register-input {
  border-radius: 10px;
  height: 50px;
  font-size: 16px;
  border: 2px solid #e0e0e0;
  transition: all 0.3s ease;
  background: rgba(255, 255, 255, 0.9);
}

.register-input:focus {
  border-color: #4b6cb7;
  box-shadow: 0 0 0 3px rgba(75, 108, 183, 0.15);
  transform: translateY(-1px);
}

.register-btn {
  width: 100%;
  height: 50px;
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

.register-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 10px 25px rgba(30, 60, 114, 0.4);
  background: linear-gradient(135deg, #2a5298 0%, #1e3c72 100%);
}

.register-btn:active {
  transform: translateY(0);
}

.login-prompt {
  display: flex;
  justify-content: center;
  align-items: center;
  margin-top: 25px;
  font-size: 14px;
  color: #606266;
  gap: 10px;
}

.login-link {
  transition: all 0.3s ease;
  font-weight: 500;
}

.login-link:hover {
  color: #1e3c72 !important;
  text-decoration: underline !important;
  transform: translateY(-1px);
}

@media (max-width: 480px) {
  .register-card {
    margin: 0 15px;
  }

  .register-header h1 {
    font-size: 24px;
  }

  .register-header p {
    font-size: 14px;
  }

  .register-header {
    padding: 30px 20px 25px;
  }

  .system-logo {
    font-size: 40px;
    padding: 12px;
  }

  .register-input {
    height: 46px;
  }

  .register-btn {
    height: 46px;
    font-size: 16px;
  }
}
</style>
