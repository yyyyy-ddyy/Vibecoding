<template>
  <div class="page-container profile-page" v-loading="loading">
    <!-- 顶部封面 + 头像 -->
    <section class="profile-hero">
      <div class="cover">
        <div class="cover-pattern" />
      </div>
      <div class="profile-main">
        <SafeAvatar
          class="profile-avatar"
          :src="user.avatar"
          :seed="user.username"
          :size="100"
        />
        <div class="profile-info">
          <h1 class="profile-name">
            {{ user.nickname || user.username }}
            <el-tag v-if="isMe" type="primary" size="small" effect="plain" class="me-tag">我</el-tag>
          </h1>
          <div class="profile-username">@{{ user.username }}</div>
          <p v-if="user.bio" class="profile-bio">{{ user.bio }}</p>
          <p v-else-if="isMe" class="profile-bio placeholder">还没有个人简介，点击编辑添加吧～</p>
          <div class="profile-meta">
            <span class="meta-item">
              <el-icon><Calendar /></el-icon>
              {{ formatDate(user.createdAt) }} 加入
            </span>
            <span v-if="user.email" class="meta-item">
              <el-icon><Message /></el-icon>
              {{ user.email }}
            </span>
          </div>
        </div>
        <div class="profile-actions">
          <el-button
            v-if="isMe"
            type="primary"
            round
            @click="showEditDialog = true"
          >
            <el-icon><Edit /></el-icon>编辑资料
          </el-button>
          <el-button v-else round>
            <el-icon><Plus /></el-icon>关注
          </el-button>
        </div>
      </div>

      <!-- 数据统计 -->
      <div class="stat-bar">
        <div class="stat-item" @click="scrollToList">
          <div class="stat-num">{{ user.postCount || 0 }}</div>
          <div class="stat-label">帖子</div>
        </div>
        <div class="stat-item">
          <div class="stat-num">{{ formatCount(user.totalLikesReceived) }}</div>
          <div class="stat-label">获赞</div>
        </div>
        <div class="stat-item">
          <div class="stat-num">{{ formatCount(user.totalViews) }}</div>
          <div class="stat-label">浏览</div>
        </div>
        <div class="stat-item">
          <div class="stat-num">{{ formatCount(user.totalComments) }}</div>
          <div class="stat-label">评论</div>
        </div>
        <div class="stat-divider" />
        <div class="stat-item">
          <div class="stat-num">{{ user.followerCount || 0 }}</div>
          <div class="stat-label">粉丝</div>
        </div>
        <div class="stat-item">
          <div class="stat-num">{{ user.followingCount || 0 }}</div>
          <div class="stat-label">关注</div>
        </div>
      </div>
    </section>

    <!-- 内容区 -->
    <div class="profile-body" ref="listRef">
      <el-tabs v-model="activeTab" class="profile-tabs">
        <el-tab-pane label="发布的帖子" name="posts">
          <div v-loading="postsLoading" class="post-list">
            <PostCard
              v-for="post in postList"
              :key="post.id"
              :post="post"
              class="post-item"
            />
            <el-empty
              v-if="!postsLoading && postList.length === 0"
              :description="isMe ? '你还没有发过帖子，去首页发一篇吧～' : '该用户还没有发布过帖子'"
            />
            <div v-if="total > size" class="pagination-wrap">
              <el-pagination
                v-model:current-page="page"
                v-model:page-size="size"
                :total="total"
                layout="prev, pager, next"
                background
                @current-change="loadPosts"
              />
            </div>
          </div>
        </el-tab-pane>

        <el-tab-pane label="回复" name="replies">
          <el-empty description="回复功能即将上线" />
        </el-tab-pane>

        <el-tab-pane label="收藏" name="favorites">
          <el-empty description="收藏功能即将上线" />
        </el-tab-pane>

        <el-tab-pane label="赞过" name="liked">
          <el-empty description="点赞记录功能即将上线" />
        </el-tab-pane>
      </el-tabs>
    </div>

    <!-- 编辑资料弹窗 -->
    <EditProfileDialog
      v-if="user"
      v-model="showEditDialog"
      :user-data="user"
      @updated="onProfileUpdated"
    />
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  Calendar,
  Message,
  Edit,
  Plus
} from '@element-plus/icons-vue'
import PostCard from '@/components/PostCard.vue'
import EditProfileDialog from '@/components/EditProfileDialog.vue'
import SafeAvatar from '@/components/SafeAvatar.vue'
import { postApi, userApi } from '@/api'
import { useUserStore } from '@/store/user'
import { formatCount } from '@/utils/format'

const route = useRoute()
const userStore = useUserStore()

const loading = ref(false)
const postsLoading = ref(false)
const user = ref({})
const postList = ref([])
const page = ref(1)
const size = ref(10)
const total = ref(0)
const activeTab = ref('posts')
const showEditDialog = ref(false)
const listRef = ref(null)

const isMe = computed(() => {
  return userStore.userId && String(user.value.id) === String(userStore.userId)
})

async function loadUser() {
  loading.value = true
  try {
    const res = await userApi.getById(route.params.id)
    user.value = res.data
  } catch (e) {
    user.value = {}
  } finally {
    loading.value = false
  }
}

async function loadPosts() {
  if (!user.value.id) return
  postsLoading.value = true
  try {
    const res = await postApi.byUser(user.value.id, page.value, size.value)
    postList.value = res.data.list || []
    total.value = res.data.total || 0
  } catch (e) {
    postList.value = []
  } finally {
    postsLoading.value = false
  }
}

function onProfileUpdated(updatedUser) {
  user.value = updatedUser
  // 同步更新 userStore
  if (userStore.user && String(userStore.user.id) === String(updatedUser.id)) {
    userStore.user = updatedUser
    localStorage.setItem('user', JSON.stringify(updatedUser))
  }
}

function scrollToList() {
  listRef.value?.scrollIntoView({ behavior: 'smooth' })
}

function formatDate(d) {
  if (!d) return ''
  return d.substring(0, 10)
}

async function loadUserAndPosts() {
  await loadUser()
  await loadPosts()
}

watch(
  () => route.params.id,
  () => {
    page.value = 1
    loadUserAndPosts()
  }
)

onMounted(() => {
  loadUserAndPosts()
})
</script>

<style scoped lang="scss">
.profile-page {
  padding-top: 20px;
  max-width: 1000px;
}

.profile-hero {
  background: #fff;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.04);
  margin-bottom: 20px;
}

.cover {
  position: relative;
  height: 160px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 50%, #f093fb 100%);
  overflow: hidden;
}

.cover-pattern {
  position: absolute;
  inset: 0;
  background:
    radial-gradient(circle at 30% 40%, rgba(255, 255, 255, 0.18) 0%, transparent 50%),
    radial-gradient(circle at 80% 60%, rgba(255, 255, 255, 0.12) 0%, transparent 50%);
}

.profile-main {
  position: relative;
  display: flex;
  align-items: flex-start;
  gap: 24px;
  padding: 0 32px 20px;
  margin-top: -50px;
}

.profile-avatar {
  flex-shrink: 0;
  border: 4px solid #fff;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.1);
  background: #fff;
}

.profile-info {
  flex: 1;
  min-width: 0;
  padding-top: 56px;
}

.profile-name {
  font-size: 24px;
  font-weight: 700;
  margin: 0 0 4px;
  display: flex;
  align-items: center;
  gap: 8px;
  color: #303133;
}

.me-tag {
  font-weight: 500;
}

.profile-username {
  font-size: 13px;
  color: #909399;
  margin-bottom: 8px;
}

.profile-bio {
  font-size: 14px;
  color: #606266;
  line-height: 1.6;
  margin: 0 0 8px;

  &.placeholder {
    color: #c0c4cc;
    font-style: italic;
  }
}

.profile-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 16px;
  font-size: 13px;
  color: #909399;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 4px;
}

.profile-actions {
  flex-shrink: 0;
  padding-top: 56px;
}

.stat-bar {
  display: flex;
  align-items: center;
  justify-content: space-around;
  padding: 18px 32px;
  border-top: 1px solid #ebeef5;
  background: #fafafa;
}

.stat-item {
  text-align: center;
  cursor: pointer;
  padding: 6px 14px;
  border-radius: 8px;
  transition: background 0.2s;

  &:hover {
    background: rgba(102, 126, 234, 0.08);
  }
}

.stat-num {
  font-size: 20px;
  font-weight: 700;
  color: #303133;
  line-height: 1;
}

.stat-label {
  font-size: 12px;
  color: #909399;
  margin-top: 4px;
}

.stat-divider {
  width: 1px;
  height: 28px;
  background: #dcdfe6;
}

.profile-body {
  background: #fff;
  border-radius: 12px;
  padding: 0 24px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.04);
}

.profile-tabs :deep(.el-tabs__nav-wrap)::after {
  background: #ebeef5;
}

.post-list {
  padding: 8px 0 24px;
  min-height: 300px;
}

.post-item {
  margin-bottom: 12px;
}

.pagination-wrap {
  display: flex;
  justify-content: center;
  padding: 20px 0 0;
}

@media (max-width: 720px) {
  .profile-main {
    flex-direction: column;
    align-items: center;
    text-align: center;
    padding: 0 20px 20px;
  }
  .profile-info {
    padding-top: 12px;
  }
  .profile-actions {
    padding-top: 0;
    width: 100%;
  }
  .profile-name {
    justify-content: center;
  }
  .profile-meta {
    justify-content: center;
  }
  .stat-bar {
    flex-wrap: wrap;
    gap: 8px;
  }
  .stat-divider {
    display: none;
  }
}
</style>
