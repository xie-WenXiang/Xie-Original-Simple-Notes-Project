import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

// https://vite.dev/config/
export default defineConfig({
  plugins: [vue()],

   server: {
    host: '0.0.0.0',  // 允许局域网访问
    /*'localhost'​ (默认)：只能本机访问
      '127.0.0.1'：只能本机访问
      '0.0.0.0'：监听所有网络接口*/
    port: 5173,       // 开发服务器端口
    open: true,       // 启动开发服务器时自动打开浏览器

    proxy: {
      // 代理所有 /app 开头的请求到后端
      '/app': {
        target: 'http://localhost:8080',  // 后端地址
        /*注意如果是校园网这种局域网，电脑ip会变的*/
        changeOrigin: true,               // 修改 Origin 修改请求的 Origin 头
        secure: false,                    // 如果是 https
        // 不需要 rewrite，因为路径完全匹配
      }
    }
  }
})
