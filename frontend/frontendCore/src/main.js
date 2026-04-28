/*淘宝镜像仓库：npm config set registry https://registry.npmmirror.com*/
import { createApp } from 'vue'
import {createPinia} from 'pinia'
import element from 'element-plus'
import 'element-plus/dist/index.css'
import App from './App.vue'
import router from './routers/router'

const app = createApp(App)  
const pinia = createPinia()
app.use(element)
app.use(pinia)
app.use(router)
/*
app.directive('click-outside',vClickOutside)
directive自定义指令，前者为自定义的名字，后者为功能
*/
app.mount('#app')
