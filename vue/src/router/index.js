import Vue from 'vue'
import Router from 'vue-router'
// in development env not use Lazy Loading,because Lazy Loading too many pages will cause webpack hot update too slow.so only in production use Lazy Loading
/* layout */
import Layout from '../views/layout/Layout'

const _import = require('./_import_' + process.env.NODE_ENV)
Vue.use(Router)
export const constantRouterMap = [
  {path: '/login', component: _import('login/index'), hidden: true},
  {path: '/404', component: _import('404'), hidden: true},
  {
    path: '/',
    component: Layout,
    redirect: '/dashboard',
    name: '首页',
    meta: {title: '核心数据', icon: 'table'},
    children: [
      {
        path: 'dashboard',
        name: '核心数据',
        component: _import('dashboard/index'),
        meta: {title: '核心数据', icon: 'table'}
      },
      {
        path: 'profile', name: '个人中心', component: _import('profile/index'), meta: {title: '个人中心', icon: 'user'}, hidden: true
      }
    ]
  },
  {
    path: '/forum',
    component: Layout,
    redirect: '/forum/index',
    name: '论坛',
    meta: {title: '论坛', icon: 'forum'},
    children: [
      {
        path: 'index',
        name: '论坛首页',
        component: _import('forum/index'),
        meta: {title: '论坛首页', icon: 'forum'}
      },
      {
        path: 'trash',
        name: '回收站',
        component: _import('forum/trash'),
        meta: {title: '回收站', icon: 'delete'}
      }
    ]
  },
  {
    path: '/mail',
    component: Layout,
    redirect: '/mail/index',
    name: '邮件',
    meta: {title: '邮件', icon: 'mail'},
    children: [
      {
        path: 'index',
        name: '邮件列表',
        component: _import('mail/index'),
        meta: {title: '邮件列表', icon: 'mail'}
      }
    ]
  }
]
export default new Router({
  // mode: 'history', //后端支持可开
  scrollBehavior: () => ({y: 0}),
  routes: constantRouterMap
})
export const asyncRouterMap = [
  {
    path: '/system',
    component: Layout,
    redirect: '/system/article',
    name: '功能模块',
    meta: {title: '功能模块', icon: 'tree'},
    children: [
      {
        path: 'article',
        name: '文章',
        component: _import('article/article'),
        meta: {title: '文章', icon: 'example'},
        menu: 'article'
      },
    ]
  },
  {
    path: '/user',
    component: Layout,
    redirect: '/user/',
    name: '',
    meta: {title: '用户权限', icon: 'table'},
    children: [
      {
        path: '', name: '用户列表', component: _import('user/user'), meta: {title: '用户列表', icon: 'user'}, menu: 'user'
      },
      {
        path: 'role',
        name: '权限管理',
        component: _import('user/role'),
        meta: {title: '权限管理', icon: 'password'},
        menu: 'role'
      },
      {
        path: 'report',
        name: '举报管理',
        component: _import('report/index'),
        meta: {title: '举报管理', icon: 'warning'},
        menu: 'report'
      },
    ]
  },
  {
    path: '/location',
    component: Layout,
    redirect: '/location/index',
    name: '定位管理',
    meta: {title: '定位管理', icon: 'location'},
    children: [
      {
        path: 'index',
        name: '用户定位',
        component: _import('location/index'),
        meta: {title: '用户定位', icon: 'location'},
        menu: 'location'
      }
    ]
  },
  {
    path: '/userStatus',
    component: Layout,
    redirect: '/userStatus/index',
    name: '用户状态管理',
    meta: {title: '用户状态管理', icon: 'userStatus'},
    children: [
      {
        path: 'index',
        name: '用户状态',
        component: _import('userStatus/index'),
        meta: {title: '用户状态', icon: 'userStatus'},
        menu: 'userStatus'
      }
    ]
  },
  {
    path: '/whitelist',
    component: Layout,
    redirect: '/whitelist/index',
    name: '白名单管理',
    meta: {title: '白名单管理', icon: 'whitelist'},
    children: [
      {
        path: 'index',
        name: '白名单列表',
        component: _import('whitelist/index'),
        meta: {title: '白名单列表', icon: 'whitelist'},
        menu: 'whitelist'
      }
    ]
  },
  {path: '*', redirect: '/404', hidden: true}
]
