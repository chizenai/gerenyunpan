<template>
  <el-container style="height: 100vh">
    <el-header style="background-color: #409eff; color: #fff; display: flex; align-items: center; justify-content: space-between; padding: 0 20px">
      <div style="display: flex; align-items: center">
        <el-icon :size="28" style="margin-right: 10px"><FolderOpened /></el-icon>
        <span style="font-size: 20px; font-weight: 500">个人云盘</span>
      </div>
      <div style="display: flex; align-items: center; gap: 20px">
        <el-dropdown @command="handleCommand">
          <span style="cursor: pointer; display: flex; align-items: center">
            <el-icon :size="20" style="margin-right: 5px"><User /></el-icon>
            {{ userStore.username }}
            <el-icon style="margin-left: 5px"><ArrowDown /></el-icon>
          </span>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="logout">退出登录</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </div>
    </el-header>
    <el-container>
      <el-aside width="200px" style="background-color: #fff; border-right: 1px solid #e6e6e6">
        <el-menu
          :default-active="activeMenu"
          background-color="#fff"
          text-color="#303133"
          active-text-color="#409eff"
          router
        >
          <el-menu-item index="/files">
            <el-icon><Folder /></el-icon>
            <span>我的文件</span>
          </el-menu-item>
          <el-menu-item index="/trash">
            <el-icon><Delete /></el-icon>
            <span>回收站</span>
          </el-menu-item>
          <el-menu-item index="/shares">
            <el-icon><Share /></el-icon>
            <span>我的分享</span>
          </el-menu-item>
        </el-menu>
      </el-aside>
      <el-main>
        <div style="margin-bottom: 20px; display: flex; justify-content: space-between; align-items: center">
          <h3 style="margin: 0">我的分享</h3>
        </div>

        <el-card v-loading="loading">
          <div v-if="shareList.length === 0" class="empty-state">
            <el-icon :size="80" style="color: #dcdfe6; margin-bottom: 20px"><Share /></el-icon>
            <p>暂无分享记录</p>
            <p style="margin-top: 10px; color: #909399">在"我的文件"中选择文件进行分享</p>
          </div>
          <div v-else>
            <el-table :data="shareList" style="width: 100%">
              <el-table-column label="分享文件" width="300">
                <template #default="scope">
                  <div style="display: flex; align-items: center">
                    <el-icon :size="24" :class="getIconClass(scope.row)" style="margin-right: 10px">
                      <component :is="getIconName(scope.row)" />
                    </el-icon>
                    <span>{{ scope.row.fileName }}</span>
                  </div>
                </template>
              </el-table-column>
              <el-table-column label="分享码" width="150">
                <template #default="scope">
                  <el-tag>{{ scope.row.shareCode }}</el-tag>
                </template>
              </el-table-column>
              <el-table-column label="是否加密" width="100">
                <template #default="scope">
                  <el-tag :type="scope.row.hasPassword ? 'warning' : 'info'">
                    {{ scope.row.hasPassword ? '是' : '否' }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column label="有效期" width="120">
                <template #default="scope">
                  <span>{{ getExpireTypeText(scope.row.expireType) }}</span>
                </template>
              </el-table-column>
              <el-table-column label="状态" width="100">
                <template #default="scope">
                  <el-tag :type="isExpired(scope.row) ? 'danger' : 'success'">
                    {{ isExpired(scope.row) ? '已过期' : '有效' }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column label="访问/下载" width="150">
                <template #default="scope">
                  <span>{{ scope.row.viewCount }} / {{ scope.row.downloadCount }}</span>
                </template>
              </el-table-column>
              <el-table-column label="分享时间" width="180">
                <template #default="scope">
                  <span>{{ formatDate(scope.row.createdAt) }}</span>
                </template>
              </el-table-column>
              <el-table-column label="操作" width="200" fixed="right">
                <template #default="scope">
                  <el-button
                    type="primary"
                    link
                    @click="copyShareLink(scope.row)"
                    :disabled="isExpired(scope.row)"
                  >
                    复制链接
                  </el-button>
                  <el-button
                    type="danger"
                    link
                    @click="handleCancelShare(scope.row)"
                    :disabled="isExpired(scope.row)"
                  >
                    取消分享
                  </el-button>
                </template>
              </el-table-column>
            </el-table>
          </div>
        </el-card>
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '@/store/user'
import { getUserShares, cancelShare } from '@/api/shares'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const activeMenu = computed(() => route.path)
const shareList = ref([])
const loading = ref(false)

onMounted(() => {
  loadShareList()
})

const loadShareList = async () => {
  loading.value = true
  try {
    const response = await getUserShares()
    shareList.value = response.data
  } catch (error) {
    console.error('加载分享记录失败:', error)
  } finally {
    loading.value = false
  }
}

const handleCommand = (command) => {
  if (command === 'logout') {
    userStore.logout()
    router.push('/login')
    ElMessage.success('已退出登录')
  }
}

const isExpired = (share) => {
  if (!share.isActive) return true
  if (!share.expireAt) return false
  return new Date(share.expireAt) < new Date()
}

const getExpireTypeText = (type) => {
  const map = {
    'ONE_DAY': '1天',
    'SEVEN_DAYS': '7天',
    'THIRTY_DAYS': '30天',
    'FOREVER': '永久'
  }
  return map[type] || type
}

const copyShareLink = (share) => {
  const baseUrl = window.location.origin
  const link = `${baseUrl}/share/${share.shareCode}`
  navigator.clipboard.writeText(link).then(() => {
    ElMessage.success('链接已复制到剪贴板')
  })
}

const handleCancelShare = async (share) => {
  try {
    await ElMessageBox.confirm('确定要取消此分享吗？', '确认取消', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await cancelShare(share.id)
    ElMessage.success('已取消分享')
    loadShareList()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('取消分享失败:', error)
    }
  }
}

const getIconName = (item) => {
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
  if (item.isFolder) return 'folder-icon'
  const name = item.fileName.toLowerCase()
  if (/\.(jpg|jpeg|png|gif|bmp|webp|svg)$/.test(name)) return 'file-icon-img'
  if (/\.(mp4|webm|ogg|mov|avi|mkv)$/.test(name)) return 'file-icon-video'
  if (/\.(pdf|doc|docx|xls|xlsx|ppt|pptx|txt)$/.test(name)) return 'file-icon-doc'
  return 'file-icon-other'
}

const formatDate = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return date.toLocaleString('zh-CN')
}
</script>

<style scoped>
.empty-state {
  text-align: center;
  padding: 80px 0;
  color: #909399;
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
</style>