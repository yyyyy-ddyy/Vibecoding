<template>
  <div class="moderation-result" :class="resultClass">
    <!-- 状态图标 -->
    <div class="result-icon">
      <el-icon :size="48">
        <component :is="iconComponent" />
      </el-icon>
    </div>

    <!-- 标题与摘要 -->
    <div class="result-body">
      <h3 class="result-title">{{ titleText }}</h3>
      <p class="result-message">{{ moderation.reason }}</p>

      <!-- 详情标签 -->
      <div class="result-tags">
        <span class="result-tag" v-if="moderation.category">
          风险类别：<b>{{ categoryLabel }}</b>
        </span>
        <span class="result-tag" v-if="moderation.score != null">
          风险分：<b :class="scoreClass">{{ (moderation.score * 100).toFixed(0) }}</b>
          <span class="score-bar">
            <span class="score-bar-fill" :style="scoreBarStyle" />
          </span>
        </span>
      </div>

      <!-- 帖子预览（通过时） -->
      <div v-if="post" class="result-post">
        <div class="result-post-title text-ellipsis">{{ post.title }}</div>
        <div class="result-post-meta">
          <el-tag size="small" effect="plain" v-if="post.category">{{ post.category }}</el-tag>
          <span>状态：<b>{{ statusLabel }}</b></span>
        </div>
      </div>

      <!-- 建议 -->
      <div v-if="advice" class="result-advice">
        <el-icon><InfoFilled /></el-icon>
        <span>{{ advice }}</span>
      </div>

      <!-- 操作按钮 -->
      <div class="result-actions">
        <el-button v-if="approved" type="primary" round @click="goDetail">
          <el-icon><View /></el-icon>查看帖子
        </el-button>
        <el-button v-if="rejected" type="primary" round @click="$emit('reedit')">
          <el-icon><Edit /></el-icon>修改后重新发布
        </el-button>
        <el-button v-if="rejected" @click="$emit('clear')">清空重写</el-button>
        <el-button v-if="approved" @click="$emit('continue')">
          <el-icon><Plus /></el-icon>再发一篇
        </el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import {
  CircleCheckFilled,
  CircleCloseFilled,
  WarningFilled,
  View,
  Edit,
  Plus,
  InfoFilled
} from '@element-plus/icons-vue'

const props = defineProps({
  moderation: {
    type: Object,
    required: true
  },
  post: {
    type: Object,
    default: null
  }
})

defineEmits(['reedit', 'continue', 'clear'])

const approved = computed(() => props.moderation.approved)
const rejected = computed(() => !props.moderation.approved && !props.moderation.needReview)
const review = computed(() => !props.moderation.approved && props.moderation.needReview)

const resultClass = computed(() => ({
  'is-success': approved.value,
  'is-error': rejected.value,
  'is-warning': review.value
}))

const iconComponent = computed(() => {
  if (approved.value) return CircleCheckFilled
  if (rejected.value) return CircleCloseFilled
  return WarningFilled
})

const titleText = computed(() => {
  if (approved.value) return '发布成功'
  if (rejected.value) return '内容未通过 AI 审核'
  return '内容已提交，等待人工复审'
})

const categoryMap = {
  normal: '正常',
  politics: '政治敏感',
  porn: '色情低俗',
  violence: '暴力危险',
  ad: '广告营销',
  spam: '垃圾外链',
  hate: '仇恨言论',
  self_harm: '自残倾向',
  low_quality: '内容质量低',
  system: '系统异常'
}

const categoryLabel = computed(() => categoryMap[props.moderation.category] || props.moderation.category)

const scoreClass = computed(() => {
  const s = props.moderation.score || 0
  if (s >= 0.8) return 'high'
  if (s >= 0.5) return 'mid'
  return 'low'
})

const scoreBarStyle = computed(() => ({
  width: `${(props.moderation.score || 0) * 100}%`,
  background:
    (props.moderation.score || 0) >= 0.8
      ? '#f56c6c'
      : (props.moderation.score || 0) >= 0.5
      ? '#e6a23c'
      : '#67c23a'
}))

const statusLabel = computed(() => {
  if (!props.post) return ''
  return { 0: '审核中', 1: '已发布', 2: '已拒绝', 3: '已下架' }[props.post.status] || '未知'
})

const advice = computed(() => {
  if (approved.value) return '内容已合规发布，正在进入社区热门榜单。'
  if (rejected.value) {
    if (props.moderation.category === 'porn') return '建议删除色情、低俗相关描述，保持内容健康。'
    if (props.moderation.category === 'politics') return '建议避免政治敏感话题，遵守国家相关法规。'
    if (props.moderation.category === 'violence') return '建议删除暴力、血腥或危险行为描述。'
    if (props.moderation.category === 'ad') return '建议删除明显的营销引流话术，专注内容本身。'
    if (props.moderation.category === 'spam') return '建议精简外链并补充实质性内容。'
    return '请根据提示修改内容后重新发布。'
  }
  return '内容已转交人工审核员，预计 1-24 小时内出结果。'
})

function goDetail() {
  if (props.post?.id) {
    window.location.href = `/post/${props.post.id}`
  }
}
</script>

<style scoped lang="scss">
.moderation-result {
  display: flex;
  gap: 18px;
  padding: 24px 28px;
  border-radius: 12px;
  background: #f0f9eb;
  border: 1px solid #e1f3d8;
  margin-top: 20px;
  animation: slide-in 0.35s ease;

  &.is-error {
    background: #fef0f0;
    border-color: #fde2e2;
  }
  &.is-warning {
    background: #fdf6ec;
    border-color: #faecd8;
  }
}

@keyframes slide-in {
  from {
    opacity: 0;
    transform: translateY(8px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.result-icon {
  flex-shrink: 0;
  width: 64px;
  height: 64px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #fff;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);

  .is-success & {
    color: #67c23a;
  }
  .is-error & {
    color: #f56c6c;
  }
  .is-warning & {
    color: #e6a23c;
  }
}

.result-body {
  flex: 1;
  min-width: 0;
}

.result-title {
  font-size: 18px;
  font-weight: 600;
  margin: 0 0 6px;
  color: #303133;
}

.result-message {
  font-size: 14px;
  color: #606266;
  margin: 0 0 12px;
  line-height: 1.6;
}

.result-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  margin-bottom: 12px;
  font-size: 13px;
  color: #606266;
}

.result-tag {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 4px 10px;
  background: rgba(255, 255, 255, 0.7);
  border-radius: 6px;

  b {
    color: #303133;
    font-weight: 600;
  }
  b.high {
    color: #f56c6c;
  }
  b.mid {
    color: #e6a23c;
  }
  b.low {
    color: #67c23a;
  }
}

.score-bar {
  display: inline-block;
  width: 60px;
  height: 4px;
  background: #ebeef5;
  border-radius: 2px;
  overflow: hidden;
  vertical-align: middle;
}

.score-bar-fill {
  display: block;
  height: 100%;
  transition: width 0.6s;
}

.result-post {
  background: #fff;
  border-radius: 8px;
  padding: 12px 14px;
  margin-bottom: 12px;
  border: 1px dashed #dcdfe6;
}

.result-post-title {
  font-size: 14px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 6px;
}

.result-post-meta {
  display: flex;
  gap: 12px;
  align-items: center;
  font-size: 12px;
  color: #909399;
}

.result-advice {
  display: flex;
  align-items: flex-start;
  gap: 6px;
  font-size: 13px;
  color: #606266;
  line-height: 1.6;
  margin-bottom: 16px;
  padding: 8px 12px;
  background: rgba(255, 255, 255, 0.6);
  border-radius: 6px;

  .el-icon {
    color: #909399;
    margin-top: 2px;
  }
}

.result-actions {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}
</style>
