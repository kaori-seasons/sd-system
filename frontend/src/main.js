import Vue from 'vue'
import App from './App.vue'
import router from './router'
import store from './store'
import ElementUI from 'element-ui'
import 'element-ui/lib/theme-chalk/index.css'
import axios from 'axios'
import { Message, MessageBox } from 'element-ui'

Vue.use(ElementUI)

// 配置axios
axios.defaults.baseURL = process.env.NODE_ENV === 'development' 
  ? ''  // 开发模式使用相对路径，让webpack代理处理
  : 'http://localhost:8080'   // 生产模式直接指向后端

// 请求拦截器
axios.interceptors.request.use(
  config => {
    // 添加token
    const token = localStorage.getItem('token')
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  error => {
    return Promise.reject(error)
  }
)

// 响应拦截器
axios.interceptors.response.use(
  response => {
    // 直接返回response.data，这样前端代码中可以直接使用response.code等
    return response.data
  },
  error => {
    if (error.response) {
      switch (error.response.status) {
        case 401:
          Message.error('未授权，请重新登录')
          localStorage.removeItem('token')
          router.push('/login')
          break
        case 403:
          Message.error('拒绝访问')
          break
        case 404:
          Message.error('请求错误,未找到该资源')
          break
        case 405:
          Message.error('请求方法未允许')
          break
        case 408:
          Message.error('请求超时')
          break
        case 500:
          Message.error('服务器端出错')
          break
        case 501:
          Message.error('网络未实现')
          break
        case 502:
          Message.error('网络错误')
          break
        case 503:
          Message.error('服务不可用')
          break
        case 504:
          Message.error('网络超时')
          break
        case 505:
          Message.error('http版本不支持该请求')
          break
        default:
          Message.error(`连接错误${error.response.status}`)
      }
    } else {
      Message.error('连接到服务器失败')
    }
    return Promise.reject(error)
  }
)

Vue.prototype.$http = axios
Vue.prototype.$message = Message
Vue.prototype.$confirm = MessageBox.confirm

Vue.config.productionTip = false

new Vue({
  router,
  store,
  render: h => h(App)
}).$mount('#app')