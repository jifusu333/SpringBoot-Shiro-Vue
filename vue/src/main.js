import Vue from 'vue'
import 'normalize.css/normalize.css'// A modern alternative to CSS resets
import ElementUI from 'element-ui'
import 'element-ui/lib/theme-chalk/index.css'
import zhLocale from 'element-ui/lib/locale/lang/zh-CN'
import enLocale from 'element-ui/lib/locale/lang/en'
import App from './App'
import router from './router'
import store from './store'
import i18n from './i18n'
import '@/icons' // icon
import '@/permission' // 权限
import {default as api} from './utils/api'
import directives from "@/directives";

import {hasPermission} from "./utils/hasPermission"

const savedLanguage = localStorage.getItem('language') || 'zh'
Vue.use(ElementUI, {
  locale: savedLanguage === 'zh' ? zhLocale : enLocale,
  i18n: (key, value) => i18n.t(key, value)
})

Vue.prototype.api = api
Vue.prototype.hasPerm = hasPermission
Vue.use(directives);

Vue.config.productionTip = (process.env.NODE_ENV != 'production')

new Vue({
  el: '#app',
  router,
  store,
  i18n,
  template: '<App/>',
  components: {App}
})

Vue.prototype.$switchLanguage = function(lang) {
  i18n.locale = lang
  localStorage.setItem('language', lang)
  document.querySelector('html').setAttribute('lang', lang)
}
