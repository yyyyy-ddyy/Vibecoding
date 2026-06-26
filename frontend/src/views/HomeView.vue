<template>
  <div class="page-container home-page">
    <!-- Banner 轮播 / 欢迎区 -->
    <section class="hero-card">
      <div class="hero-left">
        <h1 class="hero-title">
          欢迎来到 <span class="gradient-text">Vibe Forum</span>
        </h1>
        <p class="hero-desc">分享技术、记录生活、遇见同好 · 由 AI 守护社区氛围</p>
        <div class="hero-actions">
          <el-button
            v-if="!userStore.isLoggedIn"
            type="primary"
            size="large"
            round
            @click="$router.push('/register')"
          >
            立即加入
          </el-button>
          <el-button v-else size="large" round @click="scrollToList">
            浏览帖子
          </el-button>
        </div>
      </div>
      <div class="hero-right">
        <div class="hero-stat">
          <div class="stat-num">{{ stats.total }}</div>
          <div class="stat-label">总帖子数</div>
        </div>
        <div class="hero-stat">
          <div class="stat-num">{{ stats.hot }}</div>
          <div class="stat-label">热门内容</div>
        </div>
      </div>
    </section>

    <!-- 主体两栏 -->
    <div class="home-body" ref="listRef">
      <div class="home-main">
        <div class="section-header">
          <h2 class="section-title">
            <el-icon class="title-icon"><TrendCharts /></el-icon>
            热门帖子
          </h2>
          <el-radio-group v-model="sortMode" size="default" @change="handleSortChange">
            <el-radio-button value="hot">最热</el-radio-button>
            <el-radio-button value="latest">最新</el-radio-button>
          </el-radio-group>
        </div>

        <div v-loading="loading" class="post-list">
          <template v-if="postList.length > 0">
            <PostCard
              v-for="post in postList"
              :key="post.id"
              :post="post"
              class="post-item"
            />
            <div class="pagination-wrap">
              <el-pagination
                v-model:current-page="page"
                v-model:page-size="size"
                :total="total"
                :page-sizes="[10, 20, 50]"
                layout="total, sizes, prev, pager, next, jumper"
                background
                @current-change="loadPosts"
                @size-change="loadPosts"
              />
            </div>
          </template>
          <el-empty
            v-else-if="!loading"
            description="暂无帖子，快来发第一篇吧～"
          />
        </div>
      </div>

      <aside class="home-aside">
        <div class="aside-card">
          <h3 class="aside-title">
            <el-icon><Trophy /></el-icon>
            社区准则
          </h3>
          <ul class="aside-list">
            <li>友善表达，尊重他人观点</li>
            <li>原创内容，注明转载来源</li>
            <li>AI 审核会过滤违规内容</li>
            <li>优质内容将获得推荐曝光</li>
          </ul>
        </div>

        <div class="aside-card">
          <h3 class="aside-title">
            <el-icon><Histogram /></el-icon>
            热度榜单
          </h3>
          <ol v-if="topRank.length" class="rank-list">
            <li
              v-for="(p, idx) in topRank"
              :key="p.id"
              @click="$router.push(`/post/${p.id}`)"
            >
              <span :class="['rank-num', `rank-${idx + 1}`]">{{ idx + 1 }}</span>
              <span class="rank-title text-ellipsis">{{ p.title }}</span>
              <span class="rank-hot">🔥 {{ p.hotScore?.toFixed(1) || 0 }}</span>
            </li>
          </ol>
          <el-empty v-else description="暂无数据" :image-size="60" />
        </div>
      </aside>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { TrendCharts, Trophy, Histogram } from '@element-plus/icons-vue'
import PostCard from '@/components/PostCard.vue'
import { postApi } from '@/api'
import { useUserStore } from '@/store/user'

const userStore = useUserStore()

const loading = ref(false)
const sortMode = ref('hot') // hot | latest
const postList = ref([])
const topRank = ref([])
const page = ref(1)
const size = ref(10)
const total = ref(0)

const stats = reactive({ total: 0, hot: 0 })

const listRef = ref(null)

async function loadPosts() {
  loading.value = true
  try {
    const api = sortMode.value === 'hot' ? postApi.hot : postApi.latest
    const res = await api(page.value, size.value)
    postList.value = res.data.list || []
    total.value = res.data.total || 0
    stats.total = res.data.total || 0
  } catch (e) {
    postList.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

async function loadTopRank() {
  try {
    const res = await postApi.hot(1, 8)
    topRank.value = res.data.list || []
    stats.hot = topRank.value.length
  } catch (e) {
    topRank.value = []
  }
}

function handleSortChange() {
  page.value = 1
  loadPosts()
}

function scrollToList() {
  listRef.value?.scrollIntoView({ behavior: 'smooth' })
}

watch(sortMode, () => {
  loadPosts()
})

onMounted(() => {
  loadPosts()
  loadTopRank()
})
</script>

<style scoped lang="scss">
.home-page {
  padding-top: 28px;
}

.hero-card {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 36px 40px;
  border-radius: 16px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
  margin-bottom: 24px;
  position: relative;
  overflow: hidden;

  &::before {
    content: '';
    position: absolute;
    width: 300px;
    height: 300px;
    border-radius: 50%;
    background: rgba(255, 255, 255, 0.08);
    top: -150px;
    right: -100px;
  }
}

.hero-title {
  font-size: 28px;
  font-weight: 700;
  margin: 0 0 8px;
}

.gradient-text {
  background: linear-gradient(90deg, #ffd700, #ff6b9d);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.hero-desc {
  font-size: 14px;
  opacity: 0.9;
  margin: 0 0 18px;
}

.hero-actions :deep(.el-button) {
  background: rgba(255, 255, 255, 0.2);
  border: 1px solid rgba(255, 255, 255, 0.3);
  color: #fff;
  backdrop-filter: blur(10px);

  &:hover {
    background: rgba(255, 255, 255, 0.3);
  }
}

.hero-right {
  display: flex;
  gap: 30px;
  position: relative;
  z-index: 1;
}

.hero-stat {
  text-align: center;
}

.stat-num {
  font-size: 32px;
  font-weight: 700;
  line-height: 1;
}

.stat-label {
  font-size: 13px;
  opacity: 0.85;
  margin-top: 4px;
}

.home-body {
  display: grid;
  grid-template-columns: 1fr 300px;
  gap: 24px;
  align-items: start;
}

.section-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 16px;
}

.section-title {
  font-size: 20px;
  font-weight: 600;
  margin: 0;
  display: flex;
  align-items: center;
  gap: 6px;
}

.title-icon {
  color: #f56c6c;
  font-size: 22px;
}

.post-list {
  min-height: 400px;
}

.post-item {
  margin-bottom: 14px;
}

.pagination-wrap {
  display: flex;
  justify-content: center;
  padding: 24px 0 0;
}

.home-aside {
  display: flex;
  flex-direction: column;
  gap: 16px;
  position: sticky;
  top: 80px;
}

.aside-card {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.04);
}

.aside-title {
  font-size: 15px;
  font-weight: 600;
  margin: 0 0 14px;
  display: flex;
  align-items: center;
  gap: 6px;
  color: #303133;

  .el-icon {
    color: #667eea;
  }
}

.aside-list {
  margin: 0;
  padding-left: 18px;
  font-size: 13px;
  color: #606266;
  line-height: 1.9;
}

.rank-list {
  margin: 0;
  padding: 0;
  list-style: none;

  li {
    display: flex;
    align-items: center;
    gap: 8px;
    padding: 8px 0;
    font-size: 13px;
    cursor: pointer;
    transition: color 0.2s;

    &:hover .rank-title {
      color: #667eea;
    }

    &:not(:last-child) {
      border-bottom: 1px dashed #ebeef5;
    }
  }
}

.rank-num {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 20px;
  height: 20px;
  border-radius: 4px;
  background: #f0f2f5;
  color: #909399;
  font-size: 12px;
  font-weight: 600;
  flex-shrink: 0;

  &.rank-1 {
    background: #f56c6c;
    color: #fff;
  }
  &.rank-2 {
    background: #e6a23c;
    color: #fff;
  }
  &.rank-3 {
    background: #f0a020;
    color: #fff;
  }
}

.rank-title {
  flex: 1;
  color: #303133;
}

.rank-hot {
  color: #f56c6c;
  font-size: 12px;
  font-weight: 500;
  flex-shrink: 0;
}

@media (max-width: 960px) {
  .home-body {
    grid-template-columns: 1fr;
  }
  .home-aside {
    position: static;
  }
  .hero-card {
    flex-direction: column;
    text-align: center;
    padding: 30px 20px;
  }
  .hero-right {
    margin-top: 20px;
  }
}
</style>
