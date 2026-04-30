import Vue from 'vue'
import VueI18n from 'vue-i18n'
import zh from './langs/zh'
import en from './langs/en'

Vue.use(VueI18n)

const messages = {
  zh: {
    ...zh
  },
  en: {
    ...en
  }
}

const i18n = new VueI18n({
  locale: localStorage.getItem('language') || 'zh',
  messages
})

export default i18n

export function setI18nLanguage(lang) {
  i18n.locale = lang
  localStorage.setItem('language', lang)
  document.querySelector('html').setAttribute('lang', lang)
  return lang
}
