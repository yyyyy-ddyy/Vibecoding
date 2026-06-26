<template>
  <div class="page-container category-page" v-loading="loading">
    <div class="page-header">
      <h1 class="page-title"># {{ categoryLabel }}</h1>
      <p class="page-desc">分类下的全部帖子</p>
    </div>

    <template v-if="postList.length">
      <PostCard v-for="post in postList" :key="post.id" :post="post" class="post-item" />
      <div class="pagination-wrap">
        <el-pagination
          v-model:current-page="page"
          v-model:page-size="size"
          :total="total"
          layout="total, prev, pager, next"
          background
          @current-change="loadPosts"
        />
      </div>
    </template>
    <el-empty v-else-if="!loading" description="该分类下暂无帖子" />
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRoute } from 'vue-router'
import PostCard from '@/components/PostCard.vue'
import { postApi } from '@/api'

const route = useRoute()
const loading = ref(false)
const postList = ref([])
const page = ref(1)
const size = ref(10)
const total = ref(0)

const category = ref(route.params.category)

const categoryMap = {
  tech: '技术',
  life: '生活',
  share: '分享',
  discuss: '讨论',
  help: '求助'
}

const categoryLabel = computed(() => categoryMap[category.value] || category.value)

async function loadPosts() {
  loading.value = true
  try {
    const res = await postApi.byCategory(category.value, page.value, size.value)
    postList.value = res.data.list || []
    total.value = res.data.total || 0
  } catch (e) {
    postList.value = []
  } finally {
    loading.value = false
  }
}

watch(
  () => route.params.category,
  (v) => {
    category.value = v
    page.value = 1
    loadPosts()
  }
)

onMounted(loadPosts)
</script>

<style scoped lang="scss">
.page-header {
  margin-bottom: 20px;
}

.page-title {
  font-size: 24px;
  font-weight: 700;
  margin: 0 0 4px;
  color: #667eea;
}

.page-desc {
  font-size: 13px;
  color: #909399;
  margin: 0;
}

.post-item {
  margin-bottom: 14px;
}

.pagination-wrap {
  display: flex;
  justify-content: center;
  margin-top: 24px;
}
</style>
