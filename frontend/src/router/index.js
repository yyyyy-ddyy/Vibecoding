import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/store/user'

const routes = [
  {
    path: '/',
    component: () => import('@/layout/MainLayout.vue'),
    children: [
      {
        path: '',
        name: 'Home',
        component: () => import('@/views/HomeView.vue'),
        meta: { title: '首页 - 热门帖子' }
      },
      {
        path: 'post/:id',
        name: 'PostDetail',
        component: () => import('@/views/PostDetailView.vue'),
        meta: { title: '帖子详情' }
      },
      {
        path: 'category/:category',
        name: 'Category',
        component: () => import('@/views/CategoryView.vue'),
        meta: { title: '分类' }
      },
      {
        path: 'post/create',
        name: 'CreatePost',
        component: () => import('@/views/CreatePostView.vue'),
        meta: { title: '发布新帖', requireAuth: true }
      },
      {
        path: 'user/:id',
        name: 'Profile',
        component: () => import('@/views/ProfileView.vue'),
        meta: { title: '个人主页' }
      }
    ]
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/LoginView.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/RegisterView.vue'),
    meta: { title: '注册' }
  },
  {
    path: '/:pathMatch(.*)*',
    redirect: '/'
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  if (to.meta?.title) {
    document.title = to.meta.title
  }
  // 已登录用户访问登录/注册页时自动跳到首页
  const userStore = useUserStore()
  if ((to.name === 'Login' || to.name === 'Register') && userStore.isLoggedIn) {
    return next('/')
  }
  // 需要登录的页面
  if (to.meta?.requireAuth && !userStore.isLoggedIn) {
    return next({ path: '/login', query: { redirect: to.fullPath } })
  }
  next()
})

export default router
