import { createApp } from 'vue'
import App from './App.vue'
import { pinia } from './store'
import router from './router'
import './styles/global.css'
import 'vant/es/toast/style'
import 'vant/es/dialog/style'
import 'vant/es/notify/style'
import 'vant/es/image-preview/style'

const app = createApp(App)
app.use(pinia)
app.use(router)
app.mount('#app')
