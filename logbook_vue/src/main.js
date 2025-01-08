import { createApp } from 'vue'
import App from './App.vue'
import router from './router'
import store from './store'
import axios from 'axios'
// 引入 element-plus
import ElementPlus from 'element-plus';
import 'element-plus/dist/index.css';
import elementLocaleZhCn from 'element-plus/es/locale/lang/zh-cn'
import elementLocaleEn from 'element-plus/es/locale/lang/en'
import * as ElementPlusIconsVue from '@element-plus/icons-vue'

// 引入国际化
import { createI18n } from 'vue-i18n'
import zhCn from './language/zh-cn'
import en from './language/en'

// 用于限制函数在短时间内频繁触发
const debounce = (fn, delay) => {
  let timer
  return (...args) => {
    if (timer) {
      clearTimeout(timer)
    }
    timer = setTimeout(() => {
      fn(...args)
    }, delay)
  }
}
const _ResizeObserver = window.ResizeObserver;
window.ResizeObserver = class ResizeObserver extends _ResizeObserver {
  constructor(callback) {
    callback = debounce(callback, 200);
    super(callback);
  }
}

// 国际化设置
//组合语言包
const messages = {
  en,
  zhCn
}

// 检测浏览器默认语言
const browserLanguage = navigator.language.toLowerCase()
var defaultLocale = browserLanguage.includes('zh') ? 'zhCn' : 'en'

//检查本地是否有存储语言
const localLanguage = localStorage.getItem('lang')
if (localLanguage) {
  defaultLocale = localLanguage
}

// 创建 i18n 实例
const i18nInstance = createI18n({
  legacy: false,  // 设置为 false，启用 composition API 模式
  locale: defaultLocale,  // 设置默认语言
  messages
})

// 创建 app 实例
const app = createApp(App)
app.use(ElementPlus, { locale: defaultLocale === 'zhCn' ? elementLocaleZhCn : elementLocaleEn })
app.use(store)
app.use(router)
app.use(i18nInstance)
for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
  app.component(key, component)
}


// 全局挂载 axios
app.config.globalProperties.$axios = axios

app.mount('#app')
