<template>
  <div class="page-container create-page">
    <div class="create-header">
      <h1 class="page-title">
        <el-icon><EditPen /></el-icon>
        发布新帖
      </h1>
      <p class="page-desc">提交后内容将先经过 AI 审核，通过后立即在社区展示</p>
    </div>

    <div class="create-body">
      <!-- 左侧：编辑表单 -->
      <div class="form-card">
        <el-form
          ref="formRef"
          :model="form"
          :rules="rules"
          label-position="top"
          size="large"
        >
          <el-form-item label="标题" prop="title">
            <el-input
              v-model="form.title"
              placeholder="一句话说清楚你的内容（不超过 100 字）"
              maxlength="100"
              show-word-limit
              clearable
            />
          </el-form-item>

          <el-form-item label="分类" prop="category">
            <el-select
              v-model="form.category"
              placeholder="请选择分类"
              clearable
              style="width: 100%"
            >
              <el-option
                v-for="c in categoryOptions"
                :key="c.value"
                :label="c.label"
                :value="c.value"
              >
                <span>{{ c.label }}</span>
                <span style="float: right; color: #909399; font-size: 12px">
                  {{ c.desc }}
                </span>
              </el-option>
            </el-select>
          </el-form-item>

          <el-form-item label="标签" prop="tags">
            <el-input
              v-model="form.tags"
              placeholder="多个标签用英文逗号分隔，如：Vue,Spring Boot,教程"
              maxlength="500"
              clearable
            />
          </el-form-item>

          <el-form-item label="封面图 URL（可选）" prop="coverImage">
            <el-input
              v-model="form.coverImage"
              placeholder="https://..."
              clearable
            />
            <div v-if="form.coverImage" class="cover-preview">
              <el-image
                :src="form.coverImage"
                fit="cover"
                style="width: 160px; height: 100px; border-radius: 6px"
                lazy
              >
                <template #error>
                  <div class="image-error">封面图加载失败</div>
                </template>
              </el-image>
            </div>
          </el-form-item>

          <el-form-item label="正文" prop="content">
            <el-input
              v-model="form.content"
              type="textarea"
              :rows="12"
              placeholder="详细描述你的想法、问题或分享的内容...&#10;&#10;提示：内容应避免：&#10;  · 政治敏感、色情低俗、暴力危险&#10;  · 营销广告、外链引流&#10;  · 短于 5 字的无意义内容"
              maxlength="10000"
              show-word-limit
              resize="vertical"
            />
            <div class="content-counter">
              <span :class="{ 'is-warning': form.content.length < 5 }">
                {{ form.content.length }} / 10000
              </span>
            </div>
          </el-form-item>

          <el-form-item>
            <el-button
              type="primary"
              size="large"
              :loading="submitting"
              :icon="Promotion"
              @click="handleSubmit"
            >
              {{ submitting ? 'AI 审核中...' : '提交发布' }}
            </el-button>
            <el-button size="large" @click="handleReset" :disabled="submitting">
              清空
            </el-button>
          </el-form-item>
        </el-form>
      </div>

      <!-- 右侧：审核结果 / 提示 -->
      <div class="side-card">
        <div v-if="!result" class="tips-card">
          <h3 class="tips-title">
            <el-icon><Aim /></el-icon>
            AI 审核说明
          </h3>
          <ul class="tips-list">
            <li><b>智能识别</b>：政治、色情、暴力、广告、垃圾外链等违规内容</li>
            <li><b>毫秒级响应</b>：通常 100ms 内给出审核结果</li>
            <li><b>三级处理</b>：<span class="tag tag-success">通过</span> 立即发布 / <span class="tag tag-warning">复审</span> 人工处理 / <span class="tag tag-error">拒绝</span> 返回修改</li>
            <li><b>风险评分</b>：0~1 之间，越高表示违规可能性越大</li>
            <li><b>建议</b>：内容尽量原创、友善、有价值</li>
          </ul>

          <div class="user-card" v-if="userStore.user">
            <el-avatar :size="40" :src="userStore.avatar" />
            <div>
              <div class="user-name">{{ userStore.nickname || userStore.username }}</div>
              <div class="user-stats">
                发帖 {{ userStore.user?.postCount || 0 }} ·
                粉丝 {{ userStore.user?.followerCount || 0 }}
              </div>
            </div>
          </div>
        </div>

        <ModerationResult
          v-else
          :moderation="result.moderation"
          :post="result.post"
          @reedit="result = null"
          @continue="handleContinue"
          @clear="handleReset"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { EditPen, Promotion, Aim } from '@element-plus/icons-vue'
import ModerationResult from '@/components/ModerationResult.vue'
import { postApi } from '@/api'
import { useUserStore } from '@/store/user'

const router = useRouter()
const userStore = useUserStore()

const formRef = ref(null)
const submitting = ref(false)
const result = ref(null)

const categoryOptions = [
  { value: 'tech', label: '💻 技术', desc: '编程、算法、工具' },
  { value: 'life', label: '🌅 生活', desc: '日常、随笔、分享' },
  { value: 'share', label: '🎁 分享', desc: '资源、教程、好物' },
  { value: 'discuss', label: '💬 讨论', desc: '问答、投票、互动' },
  { value: 'help', label: '🆘 求助', desc: '求解答、bug反馈' }
]

const form = reactive({
  title: '',
  category: '',
  tags: '',
  coverImage: '',
  content: ''
})

const rules = {
  title: [
    { required: true, message: '请输入标题', trigger: 'blur' },
    { min: 3, max: 100, message: '标题长度需在 3-100 之间', trigger: 'blur' }
  ],
  category: [
    { required: true, message: '请选择分类', trigger: 'change' }
  ],
  content: [
    { required: true, message: '请输入正文', trigger: 'blur' },
    { min: 5, max: 10000, message: '正文长度需在 5-10000 之间', trigger: 'blur' }
  ]
}

onMounted(() => {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录后再发帖')
    router.replace({ path: '/login', query: { redirect: '/post/create' } })
  }
})

async function handleSubmit() {
  if (!formRef.value) return
  try {
    await formRef.value.validate()
  } catch {
    return
  }

  submitting.value = true
  try {
    const res = await postApi.create({
      title: form.title.trim(),
      category: form.category || 'life',
      tags: form.tags || undefined,
      coverImage: form.coverImage || undefined,
      content: form.content
    })
    // res = { code, message, data: { post, moderation, message } }
    const { post, moderation, message } = res.data
    result.value = { post, moderation, message }

    // 顶部提示
    if (moderation.approved) {
      ElMessage.success(message || '发布成功！')
    } else if (moderation.needReview) {
      ElMessage.warning(message || '已提交，等待人工复审')
    } else {
      ElMessage.error(message || '内容未通过审核')
    }
  } catch (e) {
    // 已被拦截器提示
  } finally {
    submitting.value = false
  }
}

function handleReset() {
  form.title = ''
  form.category = ''
  form.tags = ''
  form.coverImage = ''
  form.content = ''
  result.value = null
  formRef.value?.clearValidate()
}

function handleContinue() {
  handleReset()
  window.scrollTo({ top: 0, behavior: 'smooth' })
}
</script>

<style scoped lang="scss">
.create-page {
  max-width: 1100px;
}

.create-header {
  margin-bottom: 20px;
}

.page-title {
  font-size: 22px;
  font-weight: 700;
  margin: 0 0 4px;
  display: flex;
  align-items: center;
  gap: 8px;
  color: #303133;
}

.page-desc {
  font-size: 13px;
  color: #909399;
  margin: 0;
}

.create-body {
  display: grid;
  grid-template-columns: 1fr 360px;
  gap: 20px;
  align-items: start;
}

.form-card {
  background: #fff;
  border-radius: 12px;
  padding: 28px 32px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.04);
}

.cover-preview {
  margin-top: 8px;
}

.image-error {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f0f2f5;
  color: #c0c4cc;
  font-size: 12px;
  border-radius: 6px;
}

.content-counter {
  text-align: right;
  font-size: 12px;
  color: #909399;
  margin-top: 4px;

  .is-warning {
    color: #e6a23c;
  }
}

.side-card {
  position: sticky;
  top: 80px;
}

.tips-card {
  background: #fff;
  border-radius: 12px;
  padding: 22px 24px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.04);
}

.tips-title {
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

.tips-list {
  margin: 0 0 18px;
  padding-left: 20px;
  font-size: 13px;
  color: #606266;
  line-height: 1.9;

  b {
    color: #303133;
    font-weight: 600;
  }
}

.tag {
  display: inline-block;
  padding: 1px 6px;
  border-radius: 4px;
  font-size: 12px;
  margin: 0 2px;

  &.tag-success {
    background: #f0f9eb;
    color: #67c23a;
  }
  &.tag-warning {
    background: #fdf6ec;
    color: #e6a23c;
  }
  &.tag-error {
    background: #fef0f0;
    color: #f56c6c;
  }
}

.user-card {
  display: flex;
  align-items: center;
  gap: 10px;
  padding-top: 16px;
  border-top: 1px dashed #ebeef5;
}

.user-name {
  font-size: 14px;
  font-weight: 600;
  color: #303133;
}

.user-stats {
  font-size: 12px;
  color: #909399;
  margin-top: 2px;
}

@media (max-width: 900px) {
  .create-body {
    grid-template-columns: 1fr;
  }
  .side-card {
    position: static;
  }
}
</style>
