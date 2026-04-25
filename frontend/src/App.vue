<template>
  <div id="app">
    <el-container>
      <el-header>
        <div class="header-left">
          <el-icon class="header-logo"><Calendar /></el-icon>
          <h1>历史文化学习系统</h1>
        </div>
        <el-menu :default-active="activeIndex" mode="horizontal" background-color="#1e3c72" text-color="rgba(255,255,255,0.85)" active-text-color="#ffd04b">
          <el-menu-item index="1" @click="$router.push('/')"><el-icon><House /></el-icon>首页</el-menu-item>
          <el-menu-item index="2" @click="$router.push('/literature')"><el-icon><Document /></el-icon>史料阅读</el-menu-item>
          <el-menu-item index="3" @click="$router.push('/media')"><el-icon><VideoPlay /></el-icon>音视频资源</el-menu-item>
          <el-sub-menu index="4">
            <template #title>
              <el-icon><EditPen /></el-icon>题库练习
            </template>
            <el-menu-item @click="$router.push('/question-daily')">每日练习</el-menu-item>
            <el-menu-item @click="$router.push('/question-section')">章节练习</el-menu-item>
            <el-menu-item @click="$router.push('/wrong-questions')">错题集</el-menu-item>
          </el-sub-menu>
          <el-menu-item index="5" @click="$router.push('/forum')"><el-icon><ChatDotRound /></el-icon>讨论区</el-menu-item>
          <el-menu-item index="6" @click="$router.push('/profile')"><el-icon><User /></el-icon>个人中心</el-menu-item>
          <el-menu-item index="7" @click="handleLogin"><el-icon><SwitchButton /></el-icon>{{ isLogin ? '退出' : '登录' }}</el-menu-item>
        </el-menu>
      </el-header>
      <el-main>
        <router-view :key="$route.fullPath"></router-view>
      </el-main>
      <el-footer>
        <div class="footer-content">
          <p>历史文化学习系统 © 2026</p>
        </div>
      </el-footer>
    </el-container>
  </div>
</template>

<script>
import { ref, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { House, Document, VideoPlay, EditPen, ChatDotRound, User, SwitchButton, Calendar } from '@element-plus/icons-vue'

export default {
  name: 'App',
  components: {
    House,
    Document,
    VideoPlay,
    EditPen,
    ChatDotRound,
    User,
    SwitchButton,
    Calendar
  },
  setup() {
    const router = useRouter()
    const route = useRoute()
    const activeIndex = ref('1')
    const isLogin = ref(localStorage.getItem('isLoggedIn') === 'true')

    const setActiveIndex = () => {
      const path = route.path
      if (path === '/') {
        activeIndex.value = '1'
      } else if (path.startsWith('/literature')) {
        activeIndex.value = '2'
      } else if (path.startsWith('/media')) {
        activeIndex.value = '3'
      } else if (path.startsWith('/question-') || path === '/wrong-questions') {
        activeIndex.value = '4'
      } else if (path.startsWith('/forum')) {
        activeIndex.value = '5'
      } else if (path.startsWith('/profile')) {
        activeIndex.value = '6'
      }
    }

    watch(() => route.path, () => {
      setActiveIndex()
      isLogin.value = localStorage.getItem('isLoggedIn') === 'true'
    })

    watch(() => isLogin.value, (newValue) => {
      if (!newValue) {
        activeIndex.value = '1'
      }
    })

    window.addEventListener('storage', (event) => {
      if (event.key === 'isLoggedIn') {
        isLogin.value = event.newValue === 'true'
      }
    })

    setActiveIndex()

    const handleLogin = () => {
      if (isLogin.value) {
        localStorage.removeItem('isLoggedIn')
        localStorage.removeItem('userType')
        localStorage.removeItem('username')
        isLogin.value = false
        router.push('/login')
      } else {
        router.push('/login')
      }
    }

    return {
      activeIndex,
      isLogin,
      handleLogin
    }
  }
}
</script>

<style>
#app {
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', 'Roboto', 'Oxygen',
    'Ubuntu', 'Cantarell', 'Fira Sans', 'Droid Sans', 'Helvetica Neue',
    sans-serif;
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
  color: #2c3e50;
}

.el-header {
  background: linear-gradient(135deg, #1e3c72 0%, #2a5298 100%);
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
  height: auto;
  min-height: 60px;
  box-shadow: 0 2px 12px rgba(30, 60, 114, 0.3);
  position: relative;
  z-index: 100;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-shrink: 0;
}

.header-logo {
  font-size: 28px;
  color: #ffd04b;
}

.el-header h1 {
  margin: 0;
  font-size: 20px;
  font-weight: 700;
  letter-spacing: 1px;
  white-space: nowrap;
}

.el-header .el-menu {
  border-bottom: none !important;
}

.el-header .el-menu--horizontal .el-menu-item {
  border-bottom: none !important;
}

.el-header .el-menu--horizontal .el-sub-menu .el-sub-menu__title {
  border-bottom: none !important;
}

.el-main {
  padding: 24px;
  min-height: calc(100vh - 180px);
  background-color: #f5f7fa;
}

.el-footer {
  background: linear-gradient(135deg, #1e3c72 0%, #2a5298 100%);
  text-align: center;
  padding: 20px;
  color: rgba(255, 255, 255, 0.8);
}

.footer-content {
  max-width: 1200px;
  margin: 0 auto;
}

.footer-content p {
  margin: 0;
  font-size: 14px;
}

@media (max-width: 768px) {
  .el-header {
    flex-direction: column;
    padding: 12px;
  }

  .header-left {
    margin-bottom: 8px;
  }

  .el-header .el-menu {
    width: 100%;
  }

  .el-header h1 {
    font-size: 16px;
  }
}
</style>
