/**
 * 头像 URL 处理工具
 *
 * 策略：
 *  1. 优先使用后端返回的 avatar
 *  2. 如果是已知不稳定的第三方服务（dicebear），强制改用本地
 *  3. 如果没有 avatar，fallback 到本地生成的 SVG
 */

const UNRELIABLE_HOSTS = ['api.dicebear.com', 'dicebear.com']

/**
 * 获取安全的头像 URL
 * @param {string} avatar 原始头像 URL
 * @param {string} seed   fallback 用 seed（用户名/邮箱）
 * @param {number} size
 */
export function safeAvatar(avatar, seed = 'user', size = 200) {
  if (!avatar || typeof avatar !== 'string' || avatar.trim() === '') {
    return localAvatar(seed, size)
  }
  const lower = avatar.toLowerCase()
  for (const h of UNRELIABLE_HOSTS) {
    if (lower.includes(h)) {
      return localAvatar(seed, size)
    }
  }
  return avatar
}

/**
 * 生成本地头像 URL
 */
export function localAvatar(seed, size = 200) {
  const s = encodeURIComponent(seed || 'user')
  return `/api/avatar/svg?seed=${s}&size=${size}`
}
