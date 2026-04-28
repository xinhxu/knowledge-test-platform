<template>
  <el-container class="layout-container">
    <el-aside :width="sidebarCollapsed ? '64px' : '240px'" class="layout-sidebar">
      <div class="sidebar-header">
        <div class="logo-text" v-if="!sidebarCollapsed">KP</div>
        <div class="logo-text collapsed" v-else>K</div>
        <span class="title" v-if="!sidebarCollapsed">管理后台</span>
      </div>
      <el-menu
        :default-active="currentRoute"
        :collapse="sidebarCollapsed"
        :collapse-transition="false"
        class="sidebar-menu"
        background-color="#304156"
        text-color="#bfcbd9"
        active-text-color="#409eff"
        router
      >
        <template v-for="item in menuItems" :key="item.path">
          <el-menu-item :index="item.path" v-if="!item.children">
            <component :is="item.icon" class="menu-icon" />
            <template #title>{{ item.title }}</template>
          </el-menu-item>
          <el-sub-menu :index="item.path" v-else>
            <template #title>
              <component :is="item.icon" class="menu-icon" />
              <span>{{ item.title }}</span>
            </template>
            <el-menu-item
              v-for="child in item.children"
              :key="child.path"
              :index="child.path"
            >
              {{ child.title }}
            </el-menu-item>
          </el-sub-menu>
        </template>
      </el-menu>
    </el-aside>

    <el-container class="layout-main">
      <el-header class="layout-header">
        <div class="header-left">
          <el-button
            type="text"
            @click="toggleSidebar"
            class="toggle-btn"
          >
            <el-icon><component :is="sidebarCollapsed ? 'Expand' : 'Fold'" /></el-icon>
          </el-button>
          <el-breadcrumb separator="/">
            <el-breadcrumb-item
              v-for="item in breadcrumbs"
              :key="item.path"
              :to="item.path"
            >
              {{ item.title }}
            </el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        <div class="header-right">
          <el-dropdown>
            <span class="user-info">
              <el-avatar :src="avatar" :size="32" class="user-avatar">
                {{ username.charAt(0) }}
              </el-avatar>
              <span class="username">{{ username }}</span>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item @click="handleProfile">个人信息</el-dropdown-item>
                <el-dropdown-item @click="handleTheme" divided>
                  <el-icon><component :is="isDark ? 'Sunny' : 'Moon'" /></el-icon>
                  {{ isDark ? '浅色模式' : '深色模式' }}
                </el-dropdown-item>
                <el-dropdown-item @click="handleLogout" divided>退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>

      <el-main class="layout-content">
        <router-view v-slot="{ Component }">
          <transition name="fade-transform" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { ref, computed, watch } from 'vue'
import { useRoute } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { useAppStore } from '@/stores/app'
import { ElMessageBox } from 'element-plus'

const route = useRoute()
const userStore = useUserStore()
const appStore = useAppStore()

const sidebarCollapsed = computed(() => appStore.sidebarCollapsed)
const currentRoute = computed(() => route.path)
const username = computed(() => userStore.username)
const avatar = computed(() => userStore.avatar)
const isDark = computed(() => appStore.isDark)

const menuItems = [
  {
    path: '/',
    title: '仪表板',
    icon: 'Monitor',
  },
  {
    path: '/users',
    title: '用户管理',
    icon: 'User',
  },
  {
    path: '/questions',
    title: '题目管理',
    icon: 'Document',
  },
  {
    path: '/categories',
    title: '分类管理',
    icon: 'Folder',
  },
  {
    path: '/tests',
    title: '测试发布',
    icon: 'Promotion',
  },
  {
    path: '/exams',
    title: '考试管理',
    icon: 'Edit',
  },
  {
    path: '/statistics',
    title: '统计分析',
    icon: 'TrendCharts',
  },
]

const breadcrumbs = ref([])

watch(
  () => route.path,
  (path) => {
    const matched = route.matched
    breadcrumbs.value = matched.map((item) => ({
      path: item.path,
      title: item.meta.title || item.name,
    }))
  },
  { immediate: true }
)

const toggleSidebar = () => {
  appStore.toggleSidebar()
}

const handleProfile = () => {
  // TODO: 实现个人信息页面
  console.log('个人信息')
}

const handleTheme = () => {
  appStore.toggleTheme()
}

const handleLogout = () => {
  ElMessageBox.confirm('确定要退出登录吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning',
  }).then(() => {
    userStore.logout()
    window.location.href = '/login'
  })
}
</script>

<style scoped>
.layout-container {
  height: 100vh;
}

.layout-sidebar {
  background-color: #304156;
  transition: width 0.3s;
  overflow-x: hidden;
}

.sidebar-header {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0 20px;
  color: #fff;
  background-color: #263445;
}

.logo-text {
  width: 32px;
  height: 32px;
  margin-right: 12px;
  border-radius: 8px;
  background: #409eff;
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 14px;
  font-weight: 700;
  flex-shrink: 0;
}

.logo-text.collapsed {
  margin-right: 0;
}


.title {
  font-size: 18px;
  font-weight: bold;
}

.sidebar-menu {
  border-right: none;
}

.menu-icon {
  margin-right: 12px;
  font-size: 18px;
}

.layout-main {
  background-color: #f5f7fa;
}

.layout-header {
  background-color: #fff;
  border-bottom: 1px solid #dcdfe6;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
  height: 60px;
}

.header-left {
  display: flex;
  align-items: center;
}

.toggle-btn {
  margin-right: 16px;
  font-size: 18px;
}

.header-right {
  display: flex;
  align-items: center;
}

.user-info {
  display: flex;
  align-items: center;
  cursor: pointer;
}

.user-avatar {
  margin-right: 8px;
}

.username {
  margin-left: 8px;
  font-size: 14px;
}

.layout-content {
  padding: 20px;
  background-color: #f5f7fa;
  overflow-y: auto;
}

.fade-transform-enter-active,
.fade-transform-leave-active {
  transition: all 0.3s;
}

.fade-transform-enter-from {
  opacity: 0;
  transform: translateX(-30px);
}

.fade-transform-leave-to {
  opacity: 0;
  transform: translateX(30px);
}
</style>