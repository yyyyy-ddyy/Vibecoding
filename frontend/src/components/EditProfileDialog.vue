<template>
  <el-dialog
    v-model="visible"
    title="编辑个人资料"
    width="500px"
    :close-on-click-modal="false"
    @open="initForm"
    @close="handleClose"
  >
    <el-form
      ref="formRef"
      :model="form"
      :rules="rules"
      label-position="top"
      size="default"
    >
      <el-form-item label="头像 URL">
        <div class="avatar-edit">
          <el-avatar :size="64" :src="form.avatar" />
          <div class="avatar-actions">
            <el-input v-model="form.avatar" placeholder="https://..." />
            <el-button size="small" @click="randomAvatar" style="margin-top: 6px">
              <el-icon><Refresh /></el-icon> 随机生成
            </el-button>
          </div>
        </div>
      </el-form-item>

      <el-form-item label="昵称" prop="nickname">
        <el-input v-model="form.nickname" maxlength="50" show-word-limit />
      </el-form-item>

      <el-form-item label="邮箱" prop="email">
        <el-input v-model="form.email" placeholder="example@xxx.com" />
      </el-form-item>

      <el-form-item label="个人简介" prop="bio">
        <el-input
          v-model="form.bio"
          type="textarea"
          :rows="3"
          maxlength="500"
          show-word-limit
          placeholder="一句话介绍下自己..."
        />
      </el-form-item>
    </el-form>

    <template #footer>
      <el-button @click="visible = false">取消</el-button>
      <el-button type="primary" :loading="submitting" @click="handleSubmit">
        保存
      </el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, reactive, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { Refresh } from '@element-plus/icons-vue'
import { userApi } from '@/api'
import { useUserStore } from '@/store/user'

const props = defineProps({
  modelValue: Boolean,
  userData: Object
})

const emit = defineEmits(['update:modelValue', 'updated'])

const userStore = useUserStore()
const formRef = ref(null)
const submitting = ref(false)

const visible = ref(props.modelValue)
watch(() => props.modelValue, (v) => (visible.value = v))
watch(visible, (v) => emit('update:modelValue', v))

const form = reactive({
  nickname: '',
  email: '',
  avatar: '',
  bio: ''
})

const rules = {
  nickname: [
    { required: true, message: '请输入昵称', trigger: 'blur' },
    { min: 1, max: 50, message: '昵称长度 1-50', trigger: 'blur' }
  ],
  email: [
    { type: 'email', message: '邮箱格式不正确', trigger: 'blur' }
  ]
}

function initForm() {
  if (props.userData) {
    form.nickname = props.userData.nickname || ''
    form.email = props.userData.email || ''
    form.avatar = props.userData.avatar || ''
    form.bio = props.userData.bio || ''
  }
}

function randomAvatar() {
  const seed = form.nickname || 'user' + Date.now()
  form.avatar = `/api/avatar/svg?seed=${encodeURIComponent(seed)}&size=200`
}

async function handleSubmit() {
  if (!formRef.value) return
  try {
    await formRef.value.validate()
  } catch {
    return
  }
  submitting.value = true
  try {
    const res = await userApi.update({
      nickname: form.nickname,
      email: form.email || undefined,
      avatar: form.avatar || undefined,
      bio: form.bio
    })
    // 更新本地用户状态
    userStore.user = res.data
    localStorage.setItem('user', JSON.stringify(res.data))
    ElMessage.success('资料已更新')
    emit('updated', res.data)
    visible.value = false
  } catch (e) {
    // 拦截器已提示
  } finally {
    submitting.value = false
  }
}

function handleClose() {
  formRef.value?.clearValidate()
}
</script>

<style scoped lang="scss">
.avatar-edit {
  display: flex;
  align-items: flex-start;
  gap: 14px;
  width: 100%;
}

.avatar-actions {
  flex: 1;
  min-width: 0;
}
</style>
