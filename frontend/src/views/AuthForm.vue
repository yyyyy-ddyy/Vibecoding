<template>
  <div class="auth-page">
    <div class="auth-bg" />
    <div class="auth-card">
      <div class="auth-header">
        <div class="auth-logo">
          <el-icon :size="32" color="#fff"><ChatDotRound /></el-icon>
        </div>
        <h1 class="auth-title">Vibe Forum</h1>
        <p class="auth-subtitle">分享你的想法，连接有趣的人</p>
      </div>

      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        size="large"
        @keyup.enter="handleSubmit"
      >
        <el-form-item prop="username">
          <el-input
            v-model="form.username"
            placeholder="用户名"
            :prefix-icon="User"
            clearable
          />
        </el-form-item>
        <el-form-item prop="password">
          <el-input
            v-model="form.password"
            type="password"
            placeholder="密码"
            :prefix-icon="Lock"
            show-password
            clearable
          />
        </el-form-item>
        <el-form-item v-if="mode === 'register'" prop="nickname">
          <el-input
            v-model="form.nickname"
            placeholder="昵称（选填）"
            :prefix-icon="Avatar"
            clearable
          />
        </el-form-item>
        <el-form-item v-if="mode === 'register'" prop="email">
          <el-input
            v-model="form.email"
            placeholder="邮箱（选填）"
            :prefix-icon="Message"
            clearable
          />
        </el-form-item>

        <el-button
          type="primary"
          class="auth-submit"
          :loading="loading"
          @click="handleSubmit"
        >
          {{ mode === 'login' ? '登录' : '注册' }}
        </el-button>
      </el-form>

      <div class="auth-footer">
        <span v-if="mode === 'login'">
          还没有账号？
          <a @click="switchMode('register')">立即注册</a>
        </span>
        <span v-else>
          已有账号？
          <a @click="switchMode('login')">返回登录</a>
        </span>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock, Avatar, Message, ChatDotRound } from '@element-plus/icons-vue'
import { useUserStore } from '@/store/user'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

// 通过组件名复用：mode 由传入的 props 控制
const props = defineProps({
  mode: {
    type: String,
    default: 'login',
    validator: (v) => ['login', 'register'].includes(v)
  }
})

const formRef = ref(null)
const loading = ref(false)

const form = reactive({
  username: '',
  password: '',
  nickname: '',
  email: ''
})

const rules = computed(() => ({
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度需在 3-20 之间', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度需在 6-20 之间', trigger: 'blur' }
  ],
  email: [
    { type: 'email', message: '邮箱格式不正确', trigger: 'blur' }
  ]
}))

async function handleSubmit() {
  if (!formRef.value) return
  try {
    await formRef.value.validate()
  } catch {
    return
  }
  loading.value = true
  try {
    if (props.mode === 'login') {
      await userStore.login({ username: form.username, password: form.password })
      ElMessage.success('登录成功')
    } else {
      await userStore.register({
        username: form.username,
        password: form.password,
        nickname: form.nickname || undefined,
        email: form.email || undefined
      })
      ElMessage.success('注册成功，已自动登录')
    }
    const redirect = route.query.redirect || '/'
    router.push(redirect)
  } catch (e) {
    // 已在 request.js 拦截器统一提示
  } finally {
    loading.value = false
  }
}

function switchMode(target) {
  if (target === 'register') {
    router.push({ path: '/register', query: route.query })
  } else {
    router.push({ path: '/login', query: route.query })
  }
}
</script>

<style scoped lang="scss">
.auth-page {
  position: relative;
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 20px;
  overflow: hidden;
}

.auth-bg {
  position: absolute;
  inset: 0;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 50%, #f093fb 100%);
  z-index: 0;

  &::after {
    content: '';
    position: absolute;
    inset: 0;
    background:
      radial-gradient(circle at 20% 20%, rgba(255, 255, 255, 0.15) 0%, transparent 40%),
      radial-gradient(circle at 80% 80%, rgba(255, 255, 255, 0.1) 0%, transparent 40%);
  }
}

.auth-card {
  position: relative;
  z-index: 1;
  width: 100%;
  max-width: 420px;
  background: #fff;
  border-radius: 16px;
  padding: 40px 36px 28px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.15);
}

.auth-header {
  text-align: center;
  margin-bottom: 28px;
}

.auth-logo {
  width: 60px;
  height: 60px;
  margin: 0 auto 12px;
  border-radius: 16px;
  background: linear-gradient(135deg, #667eea, #764ba2);
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 8px 20px rgba(102, 126, 234, 0.4);
}

.auth-title {
  font-size: 26px;
  font-weight: 700;
  margin: 0 0 4px;
  background: linear-gradient(135deg, #667eea, #764ba2);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.auth-subtitle {
  margin: 0;
  font-size: 13px;
  color: #909399;
}

.auth-submit {
  width: 100%;
  height: 44px;
  font-size: 15px;
  background: linear-gradient(135deg, #667eea, #764ba2);
  border: none;
  margin-top: 4px;

  &:hover {
    background: linear-gradient(135deg, #5a6fd8, #6a4391);
  }
}

.auth-footer {
  text-align: center;
  margin-top: 18px;
  font-size: 14px;
  color: #606266;

  a {
    color: #667eea;
    font-weight: 500;
    cursor: pointer;
    margin-left: 4px;

    &:hover {
      text-decoration: underline;
    }
  }
}
</style>
