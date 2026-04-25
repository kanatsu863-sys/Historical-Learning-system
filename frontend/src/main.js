import { createApp } from 'vue'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import App from './App.vue'
import axios from 'axios'
import router from './router'
import './assets/styles/unified.css'

const app = createApp(App)

// 配置Axios
// 注意：由于Vite配置中已经设置了代理，这里不需要设置baseURL
axios.defaults.headers.common['Content-Type'] = 'application/json'
app.config.globalProperties.$axios = axios

// 使用Element Plus和Router
app.use(ElementPlus)
app.use(router)

app.mount('#app')
