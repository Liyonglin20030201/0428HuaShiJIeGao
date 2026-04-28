<template>
  <el-container class="user-layout">
    <el-header class="layout-header">
      <div class="header-left">
        <router-link to="/home" class="logo">
          <el-icon :size="24"><Brush /></el-icon>
          <span>画师接稿平台</span>
        </router-link>
        <el-menu
          :default-active="activeMenu"
          class="header-menu"
          mode="horizontal"
          router
        >
          <el-menu-item index="/home">首页</el-menu-item>
          <el-menu-item index="/portfolio">作品广场</el-menu-item>
          <el-menu-item index="/requirement">需求广场</el-menu-item>
        </el-menu>
      </div>
      <div class="header-right">
        <el-dropdown @command="handleCommand">
          <span class="user-info">
            <el-avatar :size="32" :src="userStore.userInfo?.avatar">
              <el-icon><User /></el-icon>
            </el-avatar>
            <span class="username">{{ userStore.userInfo?.nickname || userStore.userInfo?.username }}</span>
            <el-icon><ArrowDown /></el-icon>
          </span>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="profile">个人中心</el-dropdown-item>
              <el-dropdown-item v-if="userStore.userInfo?.role === 'ARTIST'" command="portfolio">我的作品</el-dropdown-item>
              <el-dropdown-item v-if="userStore.userInfo?.role === 'ARTIST'" command="quote">我的报价</el-dropdown-item>
              <el-dropdown-item v-if="userStore.userInfo?.role === 'CUSTOMER'" command="requirement">我的需求</el-dropdown-item>
              <el-dropdown-item command="order">我的订单</el-dropdown-item>
              <el-dropdown-item v-if="userStore.userInfo?.role === 'ARTIST'" command="withdraw">提现申请</el-dropdown-item>
              <el-dropdown-item divided command="logout">退出登录</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </div>
    </el-header>
    <el-main class="layout-main">
      <el-container class="main-container">
        <el-aside width="200px" class="main-aside">
          <el-menu
            :default-active="activeAsideMenu"
            class="aside-menu"
            router
          >
            <el-menu-item index="/user/profile">
              <el-icon><User /></el-icon>
              <span>个人中心</span>
            </el-menu-item>
            <el-menu-item v-if="userStore.userInfo?.role === 'ARTIST'" index="/user/portfolio">
              <el-icon><Picture /></el-icon>
              <span>我的作品</span>
            </el-menu-item>
            <el-menu-item v-if="userStore.userInfo?.role === 'ARTIST'" index="/user/quote">
              <el-icon><Money /></el-icon>
              <span>我的报价</span>
            </el-menu-item>
            <el-menu-item v-if="userStore.userInfo?.role === 'CUSTOMER'" index="/user/requirement">
              <el-icon><Document /></el-icon>
              <span>我的需求</span>
            </el-menu-item>
            <el-menu-item index="/user/order">
              <el-icon><ShoppingCart /></el-icon>
              <span>我的订单</span>
            </el-menu-item>
            <el-menu-item v-if="userStore.userInfo?.role === 'ARTIST'" index="/user/withdraw">
              <el-icon><Wallet /></el-icon>
              <span>提现申请</span>
            </el-menu-item>
          </el-menu>
        </el-aside>
        <el-main class="main-content">
          <router-view />
        </el-main>
      </el-container>
    </el-main>
  </el-container>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const activeMenu = computed(() => route.path)
const activeAsideMenu = computed(() => route.path)

const handleCommand = (command) => {
  switch (command) {
    case 'profile':
      router.push('/user/profile')
      break
    case 'portfolio':
      router.push('/user/portfolio')
      break
    case 'quote':
      router.push('/user/quote')
      break
    case 'requirement':
      router.push('/user/requirement')
      break
    case 'order':
      router.push('/user/order')
      break
    case 'withdraw':
      router.push('/user/withdraw')
      break
    case 'logout':
      userStore.logout()
      router.push('/home')
      break
  }
}
</script>

<style lang="scss" scoped>
.user-layout {
  min-height: 100vh;
}

.layout-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: #fff;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  padding: 0 20px;
  
  .header-left {
    display: flex;
    align-items: center;
    
    .logo {
      display: flex;
      align-items: center;
      margin-right: 40px;
      color: #409eff;
      text-decoration: none;
      font-size: 20px;
      font-weight: bold;
      
      span {
        margin-left: 8px;
      }
    }
  }
  
  .header-right {
    .user-info {
      display: flex;
      align-items: center;
      cursor: pointer;
      
      .username {
        margin: 0 8px;
        color: #606266;
      }
    }
  }
}

.header-menu {
  border-bottom: none;
}

.layout-main {
  background: #f5f7fa;
  padding: 20px;
}

.main-container {
  background: #fff;
  border-radius: 8px;
  min-height: calc(100vh - 120px);
}

.main-aside {
  border-right: 1px solid #ebeef5;
  
  .aside-menu {
    border-right: none;
  }
}

.main-content {
  padding: 20px;
}
</style>
