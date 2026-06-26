<template>
  <div
    class="safe-avatar"
    :style="{
      width: size + 'px',
      height: size + 'px',
      fontSize: size * 0.42 + 'px'
    }"
  >
    <img
      v-if="!errored"
      :src="safeSrc"
      :alt="seed"
      @error="onError"
      @load="onLoad"
    />
    <span v-else class="fallback-initial">{{ initial }}</span>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { safeAvatar } from '@/utils/avatar'

const props = defineProps({
  src: { type: String, default: '' },
  size: { type: Number, default: 40 },
  seed: { type: String, default: 'user' }
})

const errored = ref(false)
const safeSrc = computed(() => safeAvatar(props.src, props.seed))

const initial = computed(() => {
  const s = (props.seed || '?').trim()
  return s.substring(0, 1).toUpperCase()
})

function onError() {
  errored.value = true
}
function onLoad() {
  errored.value = false
}
</script>

<style scoped lang="scss">
.safe-avatar {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  border-radius: 50%;
  overflow: hidden;
  background: linear-gradient(135deg, #667eea, #764ba2);
  color: #fff;
  font-weight: 600;
  user-select: none;
  flex-shrink: 0;
  vertical-align: middle;
}

.safe-avatar img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  display: block;
}

.fallback-initial {
  line-height: 1;
  letter-spacing: -0.5px;
}
</style>
