<template>
  <div class="main-layout">
    <header class="app-header">
      <div class="header-inner">
        <div class="header-left">
          <router-link to="/" class="logo">
            <div class="logo-icon">
              <el-icon :size="20" color="#fff"><ChatDotRound /></el-icon>
            </div>
            <span class="logo-text">Vibe Forum</span>
          </router-link>
          <nav class="nav-menu">
            <router-link to="/" class="nav-item" exact-active-class="active">
              <el-icon><HomeFilled /></el-icon>
              <span>首页</span>
            </router-link>
            <a class="nav-item" @click="goCategory('tech')">
              <el-icon><Cpu /></el-icon>
              <span>技术</span>
            </a>
            <a class="nav-item" @click="goCategory('life')">
              <el-icon><Sunny /></el-icon>
              <span>生活</span>
            </a>
            <a class="nav-item" @click="goCategory('share')">
              <el-icon><Share /></el-icon>
              <span>分享</span>
            </a>
          </nav>
        </div>

        <div class="header-right">
          <template v-if="!userStore.isLoggedIn">
            <el-button text @click="$router.push('/login')">登录</el-button>
            <el-button type="primary" round @click="$router.push('/register')">注册</el-button>
          </template>
          <template v-else>
            <el-button
              type="primary"
              round
              class="create-btn"
              @click="$router.push('/post/create')"
            >
              <el-icon style="vertical-align: middle; margin-right: 2px"><EditPen /></el-icon>
              发帖
            </el-button>
            <el-dropdown trigger="click" @command="handleCommand">
              <div class="user-info">
                <SafeAvatar :src="userStore.avatar" :seed="userStore.username" :size="34" />
                <span class="username">{{ userStore.nickname || userStore.username }}</span>
                <el-icon><ArrowDown /></el-icon>
              </div>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="me">
                    <el-icon><User /></el-icon>个人主页
                  </el-dropdown-item>
                  <el-dropdown-item command="logout" divided>
                    <el-icon><SwitchButton /></el-icon>退出登录
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
        </div>
      </div>
    </header>

    <main class="app-main">
      <router-view v-slot="{ Component }">
        <transition name="fade" mode="out-in">
          <component :is="Component" />
        </transition>
      </router-view>
    </main>

    <footer class="app-footer">
      <span>© 2026 Vibe Forum · Powered by Vue 3 + Spring Boot</span>
    </footer>
  </div>
</template>

<script setup>
import { onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessageBox, ElMessage } from 'element-plus'
import {
  ChatDotRound,
  HomeFilled,
  Cpu,
  Sunny,
  Share,
  ArrowDown,
  User,
  SwitchButton,
  EditPen
} from '@element-plus/icons-vue'
import { useUserStore } from '@/store/user'

const router = useRouter()
const userStore = useUserStore()

onMounted(() => {
  if (userStore.isLoggedIn) {
    userStore.fetchProfile().catch(() => {})
  }
})

function goCategory(category) {
  router.push(`/category/${category}`)
}

async function handleCommand(cmd) {
  if (cmd === 'logout') {
    try {
      await ElMessageBox.confirm('确定要退出登录吗？', '提示', {
        confirmButtonText: '退出',
        cancelButtonText: '取消',
        type: 'warning'
      })
    } catch {
      return
    }
    await userStore.logout()
    ElMessage.success('已退出登录')
    router.push('/')
  } else if (cmd === 'me') {
    if (userStore.userId) {
      router.push(`/user/${userStore.userId}`)
    }
  }
}
</script>

<style scoped lang="scss">
.main-layout {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background: #f5f7fa;
}

.app-header {
  position: sticky;
  top: 0;
  z-index: 100;
  background: #fff;
  border-bottom: 1px solid #ebeef5;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.04);
}

.header-inner {
  max-width: 1200px;
  margin: 0 auto;
  height: 60px;
  padding: 0 20px;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 32px;
}

.logo {
  display: flex;
  align-items: center;
  gap: 10px;
}

.logo-icon {
  width: 32px;
  height: 32px;
  border-radius: 8px;
  background: linear-gradient(135deg, #667eea, #764ba2);
  display: flex;
  align-items: center;
  justify-content: center;
}

.logo-text {
  font-size: 18px;
  font-weight: 700;
  background: linear-gradient(135deg, #667eea, #764ba2);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.nav-menu {
  display: flex;
  align-items: center;
  gap: 4px;
}

.nav-item {
  display: flex;
  align-items: center;
  gap: 4px;
  padding: 8px 14px;
  border-radius: 8px;
  font-size: 14px;
  color: #606266;
  cursor: pointer;
  transition: all 0.2s;

  &:hover {
    color: #667eea;
    background: #f0f2f5;
  }

  &.active {
    color: #667eea;
    background: rgba(102, 126, 234, 0.1);
    font-weight: 500;
  }
}

.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 4px 10px;
  border-radius: 20px;
  cursor: pointer;
  transition: background 0.2s;

  &:hover {
    background: #f5f7fa;
  }

  .username {
    font-size: 14px;
    color: #303133;
    max-width: 100px;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }
}

.app-main {
  flex: 1;
}

.app-footer {
  text-align: center;
  padding: 24px 20px;
  color: #909399;
  font-size: 13px;
  border-top: 1px solid #ebeef5;
  background: #fff;
}

.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.2s;
}
.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
</style>
