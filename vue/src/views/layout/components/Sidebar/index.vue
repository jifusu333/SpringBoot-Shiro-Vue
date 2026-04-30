<template>
  <scroll-bar>
    <el-menu 
      mode="vertical" 
      unique-opened 
      :default-active="$route.path" 
      :collapse="isCollapse"
      :background-color="menuBgColor" 
      :text-color="menuTextColor" 
      :active-text-color="menuActiveColor">
      <sidebar-item :routes="permission_routers"></sidebar-item>
    </el-menu>
  </scroll-bar>
</template>
<script>
  import {mapGetters} from 'vuex'
  import SidebarItem from './SidebarItem'
  import ScrollBar from '@/components/ScrollBar'

  export default {
    components: {SidebarItem, ScrollBar},
    computed: {
      ...mapGetters([
        'permission_routers',
        'sidebar',
        'theme'
      ]),
      isCollapse() {
        return !this.sidebar.opened
      },
      menuBgColor() {
        return this.theme === 'dark' ? '#1a1a2e' : '#2d3748'
      },
      menuTextColor() {
        return '#e2e8f0'
      },
      menuActiveColor() {
        return '#ffffff'
      }
    }
  }
</script>