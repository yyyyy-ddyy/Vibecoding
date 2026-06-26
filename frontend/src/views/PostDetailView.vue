<template>
  <div class="page-container detail-page" v-loading="loading">
    <el-button text class="back-btn" @click="$router.back()">
      <el-icon><ArrowLeft /></el-icon> 返回
    </el-button>

    <article v-if="post" class="detail-card">
      <div class="detail-tags">
        <el-tag v-if="post.isTop" type="danger" effect="dark">置顶</el-tag>
        <el-tag v-if="post.isEssence" type="warning" effect="dark">精华</el-tag>
        <el-tag v-if="post.category">{{ post.category }}</el-tag>
      </div>

      <h1 class="detail-title">{{ post.title }}</h1>

      <div class="detail-meta">
        <SafeAvatar :src="post.authorAvatar" :seed="post.authorName" :size="36" />
        <div class="meta-text">
          <div class="author">{{ post.authorName }}</div>
          <div class="time">{{ post.createdAt }}</div>
        </div>
        <div class="meta-stats">
          <span><el-icon><View /></el-icon> {{ post.viewCount }}</span>
          <span :class="{ 'liked': liked }"><el-icon><Star /></el-icon> {{ post.likeCount }}</span>
          <span><el-icon><ChatLineRound /></el-icon> {{ post.commentCount }}</span>
        </div>
      </div>

      <div v-if="post.coverImage" class="detail-cover">
        <el-image :src="post.coverImage" fit="cover" />
      </div>

      <div class="detail-content">{{ post.content }}</div>

      <div class="detail-actions">
        <el-button
          :type="liked ? 'danger' : 'default'"
          round
          :icon="Star"
          @click="handleLike"
        >
          {{ liked ? '已点赞' : '点赞' }} ({{ post.likeCount }})
        </el-button>
        <el-button round :icon="ChatLineRound">评论 ({{ post.commentCount }})</el-button>
      </div>
    </article>

    <el-empty v-else-if="!loading" description="帖子不存在或已被删除" />
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ArrowLeft, View, Star, ChatLineRound } from '@element-plus/icons-vue'
import SafeAvatar from '@/components/SafeAvatar.vue'
import { postApi } from '@/api'
import { useUserStore } from '@/store/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const post = ref(null)
const loading = ref(false)
const liked = ref(false)

async function loadDetail() {
  loading.value = true
  try {
    const res = await postApi.detail(route.params.id)
    post.value = res.data
    liked.value = !!res.data.liked
  } catch (e) {
    post.value = null
  } finally {
    loading.value = false
  }
}

async function handleLike() {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录')
    return router.push({ path: '/login', query: { redirect: route.fullPath } })
  }
  if (!post.value) return
  const wasLiked = liked.value
  // 乐观更新
  liked.value = !wasLiked
  post.value.likeCount += wasLiked ? -1 : 1
  try {
    const res = await postApi.like(post.value.id)
    liked.value = !!res.data.liked
    post.value.likeCount = res.data.likeCount
  } catch (e) {
    // 回滚
    liked.value = wasLiked
    post.value.likeCount += wasLiked ? 1 : -1
  }
}

onMounted(loadDetail)
</script>

<style scoped lang="scss">
.detail-page {
  max-width: 880px;
}

.back-btn {
  margin-bottom: 12px;
}

.detail-card {
  background: #fff;
  border-radius: 12px;
  padding: 32px 40px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.04);
}

.detail-tags {
  display: flex;
  gap: 6px;
  margin-bottom: 12px;
}

.detail-title {
  font-size: 26px;
  font-weight: 700;
  margin: 0 0 18px;
  line-height: 1.4;
}

.detail-meta {
  display: flex;
  align-items: center;
  gap: 12px;
  padding-bottom: 18px;
  border-bottom: 1px solid #ebeef5;
  margin-bottom: 24px;
}

.meta-text {
  flex: 1;
  min-width: 0;
}

.author {
  font-size: 14px;
  font-weight: 600;
  color: #303133;
}

.time {
  font-size: 12px;
  color: #909399;
  margin-top: 2px;
}

.meta-stats {
  display: flex;
  gap: 16px;
  color: #909399;
  font-size: 13px;

  span {
    display: flex;
    align-items: center;
    gap: 4px;

    &.liked {
      color: #f56c6c;
    }
  }
}

.detail-cover {
  margin: 0 0 20px;
  border-radius: 8px;
  overflow: hidden;
  max-height: 400px;
}

.detail-content {
  font-size: 15px;
  line-height: 1.8;
  color: #303133;
  white-space: pre-wrap;
  word-break: break-word;
}

.detail-actions {
  display: flex;
  gap: 12px;
  margin-top: 30px;
  padding-top: 24px;
  border-top: 1px solid #ebeef5;
}
</style>
