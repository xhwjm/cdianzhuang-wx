<template>
  <el-container class="layout-container">
    <el-aside width="220px" class="aside">
      <div class="logo-section">
        <div class="logo-icon">
          <el-icon size="28" color="#fff"><Lightning /></el-icon>
        </div>
        <div class="logo-text">
          <span class="logo-title">充电站管理</span>
          <span class="logo-subtitle">Admin Panel</span>
        </div>
      </div>
      <el-menu
        :default-active="$route.path"
        router
        class="custom-menu"
        background-color="transparent"
        text-color="#94a3b8"
        active-text-color="#fff"
      >
        <el-menu-item v-for="item in menuList" :key="item.path" :index="item.path" class="menu-item">
          <el-icon class="menu-icon">
            <component :is="item.icon" />
          </el-icon>
          <span class="menu-title">{{ item.title }}</span>
        </el-menu-item>
      </el-menu>
      <div class="aside-footer">
        <div class="version">v1.0.0</div>
      </div>
    </el-aside>
    <el-container>
      <el-header class="header">
        <div class="header-left">
          <div class="breadcrumb">
            <el-icon><HomeFilled /></el-icon>
            <span class="breadcrumb-text">{{ currentMenuTitle }}</span>
          </div>
        </div>
        <div class="header-right">
          <el-dropdown @command="handleCommand" trigger="click">
            <div class="user-info">
              <div class="user-avatar">
                <el-icon size="20"><UserFilled /></el-icon>
              </div>
              <span class="user-name">{{ userStore.userInfo?.username || '管理员' }}</span>
              <el-icon class="dropdown-arrow"><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu class="custom-dropdown">
                <el-dropdown-item command="logout">
                  <el-icon><SwitchButton /></el-icon>
                  <span>退出登录</span>
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>
      <el-main class="main">
        <router-view v-slot="{ Component }">
          <transition name="fade" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'
import {
  DataLine, Location, Lightning, Document, User, Warning, Bell,
  ArrowDown, HomeFilled, UserFilled, SwitchButton
} from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const menuList = [
  { path: '/dashboard', title: '数据统计', icon: 'DataLine' },
  { path: '/station', title: '网点管理', icon: 'Location' },
  { path: '/charger', title: '充电桩管理', icon: 'Lightning' },
  { path: '/order', title: '订单管理', icon: 'Document' },
  { path: '/user', title: '用户管理', icon: 'User' },
  { path: '/feedback', title: '故障反馈', icon: 'Warning' },
  { path: '/notice', title: '公告管理', icon: 'Bell' }
]

const currentMenuTitle = computed(() => {
  const menu = menuList.find(item => item.path === route.path)
  return menu ? menu.title : '首页'
})

const handleCommand = (command) => {
  if (command === 'logout') {
    userStore.logout()
    ElMessage.success('已退出登录')
    router.push('/login')
  }
}
</script>

<style scoped>
.layout-container {
  height: 100vh;
}

.aside {
  background: linear-gradient(180deg, #1e293b 0%, #0f172a 100%);
  display: flex;
  flex-direction: column;
  position: relative;
  box-shadow: 4px 0 20px rgba(0, 0, 0, 0.1);
}

.logo-section {
  height: 80px;
  display: flex;
  align-items: center;
  padding: 0 20px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.06);
  gap: 12px;
}

.logo-icon {
  width: 42px;
  height: 42px;
  background: linear-gradient(135deg, #1890ff, #36cfc9);
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 4px 12px rgba(24, 144, 255, 0.3);
}

.logo-text {
  display: flex;
  flex-direction: column;
}

.logo-title {
  color: #fff;
  font-size: 17px;
  font-weight: 700;
  letter-spacing: 1px;
  line-height: 1.3;
}

.logo-subtitle {
  color: #64748b;
  font-size: 11px;
  letter-spacing: 0.5px;
  margin-top: 2px;
}

.custom-menu {
  border-right: none;
  flex: 1;
  padding: 12px 0;
}

.menu-item {
  height: 50px;
  line-height: 50px;
  margin: 4px 12px;
  border-radius: 10px;
  transition: all 0.3s ease;
  padding: 0 16px !important;
}

.menu-item:hover {
  background: rgba(24, 144, 255, 0.1) !important;
  color: #fff !important;
}

.menu-item.is-active {
  background: linear-gradient(135deg, #1890ff, #36cfc9) !important;
  box-shadow: 0 4px 15px rgba(24, 144, 255, 0.3);
}

.menu-item.is-active .menu-icon {
  color: #fff;
}

.menu-icon {
  margin-right: 12px;
  font-size: 18px;
  transition: all 0.3s ease;
}

.menu-title {
  font-size: 14px;
  font-weight: 500;
}

.aside-footer {
  padding: 16px;
  border-top: 1px solid rgba(255, 255, 255, 0.06);
  text-align: center;
}

.version {
  color: #475569;
  font-size: 12px;
}

.header {
  background-color: #fff;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.05);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
  height: 64px;
}

.breadcrumb {
  display: flex;
  align-items: center;
  gap: 10px;
  color: #6b7280;
  font-size: 14px;
}

.breadcrumb .el-icon {
  color: #1890ff;
}

.breadcrumb-text {
  font-weight: 600;
  color: #1f2937;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 10px;
  cursor: pointer;
  padding: 6px 12px;
  border-radius: 10px;
  transition: all 0.3s ease;
}

.user-info:hover {
  background: #f1f5f9;
}

.user-avatar {
  width: 36px;
  height: 36px;
  background: linear-gradient(135deg, #e0f2fe, #bae6fd);
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #1890ff;
}

.user-name {
  color: #374151;
  font-size: 14px;
  font-weight: 500;
}

.dropdown-arrow {
  color: #9ca3af;
  font-size: 12px;
  transition: transform 0.3s ease;
}

.user-info:hover .dropdown-arrow {
  transform: rotate(180deg);
}

.main {
  background-color: #f8fafc;
  padding: 24px;
}

/* 页面切换动画 */
.fade-enter-active,
.fade-leave-active {
  transition: all 0.3s ease;
}

.fade-enter-from {
  opacity: 0;
  transform: translateX(-10px);
}

.fade-leave-to {
  opacity: 0;
  transform: translateX(10px);
}

/* 下拉菜单样式 */
:deep(.custom-dropdown) {
  border-radius: 12px;
  box-shadow: 0 10px 40px rgba(0, 0, 0, 0.1);
  padding: 6px;
}

:deep(.custom-dropdown .el-dropdown-menu__item) {
  border-radius: 8px;
  padding: 10px 16px;
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
}

:deep(.custom-dropdown .el-dropdown-menu__item:hover) {
  background: #f0f9ff;
  color: #1890ff;
}
</style>
