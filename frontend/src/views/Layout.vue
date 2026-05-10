<template>
  <div class="layout">
    <!-- 顶部导航 -->
    <header class="header">
      <div class="header-content">
        <div class="logo" @click="$router.push('/')">
          <el-icon :size="28"><Reading /></el-icon>
          <span class="logo-text">我的博客</span>
        </div>
        
        <div class="nav-menu">
          <el-menu mode="horizontal" :ellipsis="false" router :default-active="$route.path">
            <el-menu-item index="/">首页</el-menu-item>
            <el-sub-menu index="categories">
              <template #title>分类</template>
              <el-menu-item 
                v-for="cat in categories" 
                :key="cat.id" 
                :index="`/category/${cat.id}`">
                {{ cat.name }}
              </el-menu-item>
            </el-sub-menu>
            <el-sub-menu v-if="userStore.user" index="admin">
              <template #title>管理后台</template>
              <el-menu-item index="/admin">文章管理</el-menu-item>
              <el-menu-item index="/admin/categories">分类管理</el-menu-item>
              <el-menu-item index="/admin/tags">标签管理</el-menu-item>
            </el-sub-menu>
          </el-menu>
        </div>
        
        <div class="user-actions">
          <el-input
            v-model="searchKeyword"
            placeholder="搜索文章..."
            :prefix-icon="Search"
            @keyup.enter="handleSearch"
            style="width: 200px; margin-right: 16px"
          />
          
          <el-dropdown v-if="userStore.user" @command="handleCommand">
            <div class="user-info">
              <el-avatar :src="userStore.user.avatar" :size="36" />
              <span class="username">{{ userStore.user.nickname }}</span>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="admin">文章管理</el-dropdown-item>
                <el-dropdown-item command="categories">分类管理</el-dropdown-item>
                <el-dropdown-item command="tags">标签管理</el-dropdown-item>
                <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
          
          <el-button v-else type="primary" @click="$router.push('/login')">
            管理员登录
          </el-button>
        </div>
      </div>
    </header>
    
    <!-- 主要内容 -->
    <main class="main-content">
      <router-view v-slot="{ Component }">
        <transition name="fade" mode="out-in">
          <component :is="Component" :key="$route.fullPath" />
        </transition>
      </router-view>
    </main>
    
    <!-- 底部 -->
    <footer class="footer">
      <div class="footer-content">
        <p>© 2024 我的个人博客. All rights reserved.</p>
        <p>基于 Spring Boot + Vue 3 + Element Plus 构建</p>
      </div>
    </footer>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Search, Reading } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import { getCategoryList } from '@/api'
import { ElMessage } from 'element-plus'

const router = useRouter()
const userStore = useUserStore()
const categories = ref([])
const searchKeyword = ref('')

const loadCategories = async () => {
  try {
    const res = await getCategoryList()
    categories.value = res.data
  } catch (error) {
    console.error('加载分类失败:', error)
  }
}

const handleSearch = () => {
  if (searchKeyword.value.trim()) {
    router.push({ path: '/', query: { keyword: searchKeyword.value } })
  }
}

const handleCommand = (command) => {
  if (command === 'logout') {
    userStore.logout()
    ElMessage.success('退出成功')
    router.push('/')
  } else if (command === 'admin') {
    router.push('/admin')
  } else if (command === 'categories') {
    router.push('/admin/categories')
  } else if (command === 'tags') {
    router.push('/admin/tags')
  }
}

onMounted(() => {
  loadCategories()
})
</script>

<style scoped>
.layout {
  display: flex;
  flex-direction: column;
  min-height: 100vh;
}

.header {
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(10px);
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  position: sticky;
  top: 0;
  z-index: 1000;
}

.header-content {
  max-width: 1400px;
  margin: 0 auto;
  padding: 0 24px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 64px;
}

.logo {
  display: flex;
  align-items: center;
  gap: 12px;
  cursor: pointer;
  transition: transform 0.3s;
}

.logo:hover {
  transform: scale(1.05);
}

.logo-text {
  font-size: 20px;
  font-weight: 600;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
}

.nav-menu {
  flex: 1;
  margin: 0 48px;
}

.user-actions {
  display: flex;
  align-items: center;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  padding: 4px 12px;
  border-radius: 20px;
  transition: background 0.3s;
}

.user-info:hover {
  background: #f5f7fa;
}

.username {
  font-size: 14px;
  color: #303133;
}

.main-content {
  flex: 1;
  max-width: 1400px;
  width: 100%;
  margin: 32px auto;
  padding: 0 24px;
}

.footer {
  background: rgba(255, 255, 255, 0.95);
  border-top: 1px solid #e4e7ed;
  margin-top: 48px;
}

.footer-content {
  max-width: 1400px;
  margin: 0 auto;
  padding: 32px 24px;
  text-align: center;
  color: #909399;
  font-size: 14px;
}

.footer-content p {
  margin: 4px 0;
}

/* 过渡动画 */
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.3s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}

:deep(.el-menu--horizontal) {
  border-bottom: none;
}

:deep(.el-menu--horizontal .el-menu-item) {
  border-bottom: 2px solid transparent;
  transition: all 0.3s;
}

:deep(.el-menu--horizontal .el-menu-item:hover),
:deep(.el-menu--horizontal .el-menu-item.is-active) {
  border-bottom-color: #409eff;
  background: transparent;
}
</style>
