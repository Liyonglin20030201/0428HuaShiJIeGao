<template>
  <div class="home-page">
    <el-header class="home-header">
      <div class="header-content">
        <div class="logo">
          <el-icon :size="28" color="#409eff"><Brush /></el-icon>
          <span>画师接稿平台</span>
        </div>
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
        <div class="header-right">
          <template v-if="userStore.isLoggedIn">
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
                  <el-dropdown-item command="user">个人中心</el-dropdown-item>
                  <el-dropdown-item v-if="userStore.userInfo?.role === 'ADMIN'" command="admin">管理后台</el-dropdown-item>
                  <el-dropdown-item divided command="logout">退出登录</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
          <template v-else>
            <router-link to="/login" class="login-link">登录</router-link>
            <el-button type="primary" @click="router.push('/register')">注册</el-button>
          </template>
        </div>
      </div>
    </el-header>
    
    <el-main class="home-main">
      <div class="banner">
        <div class="banner-content">
          <h1>专业画师接稿平台</h1>
          <p>连接创意与需求，让每一幅作品都找到归属</p>
          <div class="banner-actions">
            <el-button type="primary" size="large" v-if="userStore.userInfo?.role === 'CUSTOMER' || !userStore.isLoggedIn" @click="router.push('/requirement')">
              <el-icon><DocumentAdd /></el-icon>
              发布需求
            </el-button>
            <el-button size="large" v-if="userStore.userInfo?.role === 'ARTIST' || !userStore.isLoggedIn" @click="router.push('/portfolio')">
              <el-icon><Browse /></el-icon>
              浏览作品
            </el-button>
          </div>
        </div>
      </div>
      
      <div class="section">
        <div class="section-header">
          <h2>精选作品</h2>
          <router-link to="/portfolio" class="more-link">查看更多 ></router-link>
        </div>
        <el-row :gutter="20" v-loading="portfoliosLoading">
          <el-col :span="6" v-for="item in portfolios" :key="item.id">
            <el-card class="portfolio-card" shadow="hover" @click="viewPortfolio(item.id)">
              <div class="card-image">
                <img :src="item.coverImage" alt="作品封面" />
              </div>
              <div class="card-content">
                <h3>{{ item.title }}</h3>
                <div class="card-footer">
                  <span class="author">{{ item.artistName }}</span>
                  <span class="views">
                    <el-icon><View /></el-icon>
                    {{ item.viewCount }}
                  </span>
                </div>
              </div>
            </el-card>
          </el-col>
        </el-row>
      </div>
      
      <div class="section">
        <div class="section-header">
          <h2>最新需求</h2>
          <router-link to="/requirement" class="more-link">查看更多 ></router-link>
        </div>
        <el-row :gutter="20" v-loading="requirementsLoading">
          <el-col :span="8" v-for="item in requirements" :key="item.id">
            <el-card class="requirement-card" shadow="hover" @click="viewRequirement(item.id)">
              <h3>{{ item.title }}</h3>
              <p class="desc">{{ item.description?.slice(0, 100) }}...</p>
              <div class="card-footer">
                <span class="budget">
                  预算: ¥{{ item.budgetMin }} - ¥{{ item.budgetMax }}
                </span>
                <span class="date">{{ item.createTime?.slice(0, 10) }}</span>
              </div>
            </el-card>
          </el-col>
        </el-row>
      </div>
    </el-main>
    
    <el-footer class="home-footer">
      <div class="footer-content">
        <p>© 2024 画师接稿平台 版权所有</p>
      </div>
    </el-footer>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '@/store/user'
import { getPublicPortfolios } from '@/api/portfolio'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const activeMenu = computed(() => route.path)
const portfoliosLoading = ref(false)
const requirementsLoading = ref(false)
const portfolios = ref([])
const requirements = ref([])

const handleCommand = (command) => {
  switch (command) {
    case 'user':
      router.push('/user/profile')
      break
    case 'admin':
      router.push('/admin/dashboard')
      break
    case 'logout':
      userStore.logout()
      break
  }
}

const viewPortfolio = (id) => {
  router.push(`/portfolio/${id}`)
}

const viewRequirement = (id) => {
  router.push(`/requirement/${id}`)
}

const loadPortfolios = async () => {
  portfoliosLoading.value = true
  try {
    const res = await getPublicPortfolios({ page: 1, size: 8 })
    if (res.code === 200) {
      portfolios.value = res.data?.records || []
    }
  } catch (error) {
    console.error('加载作品失败', error)
  } finally {
    portfoliosLoading.value = false
  }
}

onMounted(() => {
  if (userStore.isLoggedIn && !userStore.userInfo) {
    userStore.getUserInfo()
  }
  loadPortfolios()
})
</script>

<style lang="scss" scoped>
.home-page {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

.home-header {
  background: #fff;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  padding: 0;
  height: 64px;
  
  .header-content {
    max-width: 1200px;
    margin: 0 auto;
    display: flex;
    align-items: center;
    justify-content: space-between;
    height: 100%;
    
    .logo {
      display: flex;
      align-items: center;
      color: #409eff;
      font-size: 18px;
      font-weight: bold;
      
      span {
        margin-left: 8px;
      }
    }
    
    .header-right {
      display: flex;
      align-items: center;
      
      .login-link {
        color: #606266;
        text-decoration: none;
        margin-right: 16px;
        
        &:hover {
          color: #409eff;
        }
      }
      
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
}

.header-menu {
  border-bottom: none;
}

.home-main {
  flex: 1;
  padding: 0;
}

.banner {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 80px 0;
  text-align: center;
  
  .banner-content {
    max-width: 800px;
    margin: 0 auto;
    
    h1 {
      color: #fff;
      font-size: 42px;
      margin-bottom: 16px;
    }
    
    p {
      color: rgba(255, 255, 255, 0.85);
      font-size: 18px;
      margin-bottom: 32px;
    }
    
    .banner-actions {
      display: flex;
      justify-content: center;
      gap: 16px;
    }
  }
}

.section {
  max-width: 1200px;
  margin: 40px auto;
  padding: 0 20px;
  
  .section-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    margin-bottom: 24px;
    
    h2 {
      font-size: 24px;
      color: #303133;
    }
    
    .more-link {
      color: #409eff;
      text-decoration: none;
      
      &:hover {
        text-decoration: underline;
      }
    }
  }
}

.portfolio-card {
  cursor: pointer;
  margin-bottom: 20px;
  
  .card-image {
    height: 180px;
    overflow: hidden;
    margin: -20px -20px 16px;
    
    img {
      width: 100%;
      height: 100%;
      object-fit: cover;
      transition: transform 0.3s;
    }
    
    &:hover img {
      transform: scale(1.05);
    }
  }
  
  .card-content {
    h3 {
      font-size: 16px;
      color: #303133;
      margin-bottom: 12px;
      white-space: nowrap;
      overflow: hidden;
      text-overflow: ellipsis;
    }
    
    .card-footer {
      display: flex;
      justify-content: space-between;
      align-items: center;
      color: #909399;
      font-size: 14px;
      
      .views {
        display: flex;
        align-items: center;
        
        .el-icon {
          margin-right: 4px;
        }
      }
    }
  }
}

.requirement-card {
  cursor: pointer;
  margin-bottom: 20px;
  
  h3 {
    font-size: 18px;
    color: #303133;
    margin-bottom: 12px;
    white-space: nowrap;
    overflow: hidden;
    text-overflow: ellipsis;
  }
  
  .desc {
    color: #606266;
    font-size: 14px;
    line-height: 1.6;
    margin-bottom: 16px;
    display: -webkit-box;
    -webkit-line-clamp: 2;
    -webkit-box-orient: vertical;
    overflow: hidden;
  }
  
  .card-footer {
    display: flex;
    justify-content: space-between;
    align-items: center;
    
    .budget {
      color: #e6a23c;
      font-weight: 500;
    }
    
    .date {
      color: #909399;
      font-size: 14px;
    }
  }
}

.home-footer {
  background: #303133;
  color: #909399;
  text-align: center;
  padding: 24px 0;
}
</style>
