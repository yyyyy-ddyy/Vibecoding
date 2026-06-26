<template>
  <article class="post-card" @click="goDetail">
    <div class="post-cover" v-if="post.coverImage">
      <el-image :src="post.coverImage" fit="cover" lazy>
        <template #error>
          <div class="image-error">
            <el-icon><Picture /></el-icon>
          </div>
        </template>
      </el-image>
    </div>

    <div class="post-content">
      <div class="post-tags">
        <el-tag v-if="post.isTop" type="danger" size="small" effect="dark">置顶</el-tag>
        <el-tag v-if="post.isEssence" type="warning" size="small" effect="dark">精华</el-tag>
        <el-tag v-if="post.category" size="small" effect="plain">{{ post.category }}</el-tag>
      </div>

      <h2 class="post-title text-ellipsis-2">{{ post.title }}</h2>
      <p class="post-summary text-ellipsis-2">{{ post.summary }}</p>

      <div class="post-meta">
        <div class="author">
          <SafeAvatar :src="post.authorAvatar" :seed="post.authorName" :size="22" />
          <span class="author-name">{{ post.authorName }}</span>
        </div>
        <div class="meta-right">
          <span class="meta-item">
            <el-icon><View /></el-icon>{{ formatCount(post.viewCount) }}
          </span>
          <span class="meta-item">
            <el-icon><ChatLineRound /></el-icon>{{ formatCount(post.commentCount) }}
          </span>
          <span class="meta-item" :class="{ 'is-liked': post.liked }">
            <el-icon><Star /></el-icon>{{ formatCount(post.likeCount) }}
          </span>
          <span class="meta-time">{{ formatTime(post.createdAt) }}</span>
        </div>
      </div>
    </div>
  </article>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { View, ChatLineRound, Star, Picture } from '@element-plus/icons-vue'
import { formatCount, formatTime } from '@/utils/format'
import SafeAvatar from '@/components/SafeAvatar.vue'

const props = defineProps({
  post: {
    type: Object,
    required: true
  }
})

const router = useRouter()
function goDetail() {
  router.push(`/post/${props.post.id}`)
}
</script>

<style scoped lang="scss">
.post-card {
  display: flex;
  gap: 18px;
  padding: 18px;
  background: #fff;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.25s;
  border: 1px solid transparent;

  &:hover {
    transform: translateY(-2px);
    box-shadow: 0 6px 20px rgba(0, 0, 0, 0.08);
    border-color: rgba(102, 126, 234, 0.2);
  }
}

.post-cover {
  flex-shrink: 0;
  width: 200px;
  height: 130px;
  border-radius: 8px;
  overflow: hidden;
  background: #f0f2f5;

  :deep(.el-image) {
    width: 100%;
    height: 100%;
  }

  .image-error {
    width: 100%;
    height: 100%;
    display: flex;
    align-items: center;
    justify-content: center;
    color: #c0c4cc;
    font-size: 24px;
  }
}

.post-content {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
}

.post-tags {
  display: flex;
  gap: 6px;
  margin-bottom: 8px;
}

.post-title {
  font-size: 17px;
  font-weight: 600;
  line-height: 1.4;
  margin: 0 0 6px;
  color: #303133;

  &:hover {
    color: #667eea;
  }
}

.post-summary {
  font-size: 13px;
  color: #606266;
  line-height: 1.6;
  margin: 0 0 12px;
  flex: 1;
}

.post-meta {
  display: flex;
  align-items: center;
  justify-content: space-between;
  font-size: 12px;
  color: #909399;
}

.author {
  display: flex;
  align-items: center;
  gap: 6px;
}

.author-name {
  color: #606266;
  font-weight: 500;
}

.meta-right {
  display: flex;
  align-items: center;
  gap: 14px;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 3px;

  .el-icon {
    font-size: 14px;
  }

  &.is-liked {
    color: #f56c6c;

    .el-icon {
      color: #f56c6c;
    }
  }
}

.meta-time {
  margin-left: 4px;
}
</style>
