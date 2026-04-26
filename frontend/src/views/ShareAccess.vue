<template>
  <div class="share-access-container">
    <div class="share-access-box">
      <h2 class="share-title">文件分享</h2>
      
      <div v-if="loading" class="loading-wrapper">
        <el-icon :size="48" class="is-loading"><Loading /></el-icon>
        <p>加载中...</p>
      </div>

      <div v-else-if="error" class="error-wrapper">
        <el-icon :size="64" style="color: #f56c6c"><Warning /></el-icon>
        <p style="margin-top: 20px; color: #606266">{{ errorMessage }}</p>
        <el-button type="primary" style="margin-top: 20px" @click="goHome">
          返回首页
        </el-button>
      </div>

      <div v-else-if="needPassword" class="password-wrapper">
        <p style="margin-bottom: 20px; color: #606266">此分享需要提取密码</p>
        <el-form :model="passwordForm" label-width="0px">
          <el-form-item>
            <el-input
              v-model="passwordForm.password"
              type="password"
              placeholder="请输入提取密码"
              size="large"
              show-password
              @keyup.enter="handleVerifyPassword"
            />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" size="large" style="width: 100%" :loading="verifying" @click="handleVerifyPassword">
              确认提取
            </el-button>
          </el-form-item>
        </el-form>
      </div>

      <div v-else class="share-info-wrapper">
        <div class="file-info">
          <el-icon :size="80" :class="getIconClass(shareInfo)">
            <component :is="getIconName(shareInfo)" />
          </el-icon>
          <div class="file-details">
            <h3 style="margin: 0 0 10px 0">{{ shareInfo.fileName }}</h3>
            <p style="margin: 0; color: #909399">
              分享者: {{ shareInfo.username }}
            </p>
            <p style="margin: 5px 0 0 0; color: #909399">
              有效期: {{ getExpireTypeText(shareInfo.expireType) }}
            </p>
          </div>
        </div>

        <div class="action-buttons">
          <el-button type="primary" size="large" @click="handleDownload" :disabled="shareInfo.isFolder">
            <el-icon><Download /></el-icon>
            下载文件
          </el-button>
          <el-button type="success" size="large" @click="handlePreview" :disabled="!canPreview">
            <el-icon><View /></el-icon>
            在线预览
          </el-button>
        </div>
      </div>
    </div>

    <el-dialog v-model="previewVisible" title="文件预览" width="800px" top="5vh">
      <div v-if="shareInfo">
        <div v-if="isImage(shareInfo)" class="preview-image">
          <img :src="previewUrl" :alt="shareInfo.fileName" style="max-width: 100%; max-height: 70vh" />
        </div>
        <div v-else-if="isVideo(shareInfo)" class="preview-video">
          <video :src="previewUrl" controls style="width: 100%; max-height: 70vh">
            您的浏览器不支持视频播放
          </video>
        </div>
        <div v-else class="preview-unsupported">
          <el-icon :size="80"><Document /></el-icon>
          <p>此文件类型不支持在线预览</p>
          <p style="margin-top: 10px">请下载后查看</p>
          <el-button type="primary" style="margin-top: 20px" @click="handleDownload">
            下载文件
          </el-button>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getShareByCode, verifySharePassword } from '@/api/shares'

const route = useRoute()
const router = useRouter()

const shareCode = computed(() => route.params.shareCode)
const loading = ref(true)
const error = ref(false)
const errorMessage = ref('')
const needPassword = ref(false)
const shareInfo = ref(null)
const verifiedPassword = ref('')
const verifying = ref(false)
const previewVisible = ref(false)

const passwordForm = ref({
  password: ''
})

const previewUrl = computed(() => {
  if (shareInfo.value && verifiedPassword.value) {
    const url = `/api/preview/share/${shareCode.value}`
    if (verifiedPassword.value) {
      return `${url}?password=${encodeURIComponent(verifiedPassword.value)}`
    }
    return url
  }
  return ''
})

const canPreview = computed(() => {
  if (!shareInfo.value || shareInfo.value.isFolder) return false
  return isImage(shareInfo.value) || isVideo(shareInfo.value)
})

onMounted(() => {
  loadShareInfo()
})

const loadShareInfo = async () => {
  loading.value = true
  error.value = false
  try {
    const response = await getShareByCode(shareCode.value)
    shareInfo.value = response.data
    needPassword.value = response.data.hasPassword
    if (!needPassword.value) {
      verifiedPassword.value = ''
    }
  } catch (err) {
    error.value = true
    errorMessage.value = err.message || '分享链接无效或已过期'
  } finally {
    loading.value = false
  }
}

const handleVerifyPassword = async () => {
  if (!passwordForm.value.password.trim()) {
    ElMessage.warning('请输入提取密码')
    return
  }
  verifying.value = true
  try {
    await verifySharePassword(shareCode.value, passwordForm.value.password)
    verifiedPassword.value = passwordForm.value.password
    needPassword.value = false
  } catch (err) {
    ElMessage.error('密码错误')
  } finally {
    verifying.value = false
  }
}

const handleDownload = () => {
  if (!shareInfo.value || shareInfo.value.isFolder) {
    ElMessage.warning('文件夹暂不支持下载')
    return
  }
  let url = `/api/preview/share/${shareCode.value}/download`
  if (verifiedPassword.value) {
    url += `?password=${encodeURIComponent(verifiedPassword.value)}`
  }
  const link = document.createElement('a')
  link.href = url
  link.target = '_blank'
  link.click()
}

const handlePreview = () => {
  if (!canPreview.value) return
  previewVisible.value = true
}

const goHome = () => {
  router.push('/')
}

const getIconName = (item) => {
  if (!item) return 'Document'
  if (item.isFolder) return 'Folder'
  const name = item.fileName.toLowerCase()
  if (/\.(jpg|jpeg|png|gif|bmp|webp|svg)$/.test(name)) return 'Picture'
  if (/\.(mp4|webm|ogg|mov|avi|mkv)$/.test(name)) return 'VideoCamera'
  if (/\.(doc|docx)$/.test(name)) return 'Document'
  if (/\.(xls|xlsx)$/.test(name)) return 'Grid'
  if (/\.(ppt|pptx)$/.test(name)) return 'Present'
  if (/\.pdf$/.test(name)) return 'Reading'
  if (/\.txt$/.test(name)) return 'EditPen'
  return 'Document'
}

const getIconClass = (item) => {
  if (!item) return 'file-icon-other'
  if (item.isFolder) return 'folder-icon'
  const name = item.fileName.toLowerCase()
  if (/\.(jpg|jpeg|png|gif|bmp|webp|svg)$/.test(name)) return 'file-icon-img'
  if (/\.(mp4|webm|ogg|mov|avi|mkv)$/.test(name)) return 'file-icon-video'
  if (/\.(pdf|doc|docx|xls|xlsx|ppt|pptx|txt)$/.test(name)) return 'file-icon-doc'
  return 'file-icon-other'
}

const getExpireTypeText = (type) => {
  const map = {
    'ONE_DAY': '1天',
    'SEVEN_DAYS': '7天',
    'THIRTY_DAYS': '30天',
    'FOREVER': '永久有效'
  }
  return map[type] || type
}

const isImage = (item) => {
  if (!item || !item.fileName) return false
  const name = item.fileName.toLowerCase()
  return /\.(jpg|jpeg|png|gif|bmp|webp|svg)$/.test(name)
}

const isVideo = (item) => {
  if (!item || !item.fileName) return false
  const name = item.fileName.toLowerCase()
  return /\.(mp4|webm|ogg|mov|avi|mkv)$/.test(name)
}
</script>

<style scoped>
.share-access-container {
  width: 100%;
  min-height: 100vh;
  display: flex;
  justify-content: center;
  align-items: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 20px;
}

.share-access-box {
  width: 100%;
  max-width: 500px;
  padding: 40px;
  background-color: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.share-title {
  text-align: center;
  margin-bottom: 30px;
  color: #333;
  font-size: 28px;
  font-weight: 500;
}

.loading-wrapper, .error-wrapper {
  text-align: center;
  padding: 40px 0;
}

.password-wrapper {
  text-align: center;
}

.file-info {
  display: flex;
  align-items: center;
  margin-bottom: 30px;
}

.file-details {
  margin-left: 20px;
  flex: 1;
}

.action-buttons {
  display: flex;
  justify-content: center;
  gap: 20px;
}

.folder-icon {
  color: #409eff;
}

.file-icon-doc {
  color: #67c23a;
}

.file-icon-img {
  color: #e6a23c;
}

.file-icon-video {
  color: #f56c6c;
}

.file-icon-other {
  color: #909399;
}

.preview-image, .preview-video {
  display: flex;
  justify-content: center;
  align-items: center;
}

.preview-unsupported {
  text-align: center;
  padding: 60px 0;
  color: #909399;
}
</style>