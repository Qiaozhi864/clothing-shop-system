import { createApp } from 'vue'
import App from './App.vue'
import router from './router'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import request from './utils/request'
import { User, Goods, ShoppingTrolley } from '@element-plus/icons-vue'

const app = createApp(App)
app.use(ElementPlus)
app.use(router)
app.config.globalProperties.$request = request
// 全局注册图标
app.component('User', User)
app.component('Goods', Goods)
app.component('ShoppingTrolley', ShoppingTrolley)
app.mount('#app')