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
          <h3 style="margin: 0">回收站</h3>
          <div style="display: flex; gap: 10px">
            <el-button type="primary" @click="handleRestoreAll" :disabled="trashList.length === 0">
              <el-icon><RefreshRight /></el-icon>
              全部恢复
            </el-button>
            <el-button type="danger" @click="handleEmptyTrash" :disabled="trashList.length === 0">
              <el-icon><Delete /></el-icon>
              清空回收站
            </el-button>
          </div>
        </div>

        <el-card v-loading="loading">
          <div v-if="trashList.length === 0" class="empty-state">
            <el-icon :size="80" style="color: #dcdfe6; margin-bottom: 20px"><Delete /></el-icon>
            <p>回收站为空</p>
            <p style="margin-top: 10px; color: #909399">删除的文件将在15天后自动清空</p>
          </div>
          <div v-else>
            <el-table :data="trashList" style="width: 100%">
              <el-table-column label="名称" width="300">
                <template #default="scope">
                  <div style="display: flex; align-items: center">
                    <el-icon :size="24" :class="getIconClass(scope.row)" style="margin-right: 10px">
                      <component :is="getIconName(scope.row)" />
                    </el-icon>
                    <span>{{ scope.row.fileName }}</span>
                  </div>
                </template>
              </el-table-column>
              <el-table-column label="大小" width="120">
                <template #default="scope">
                  <span>{{ scope.row.isFolder ? '-' : formatSize(scope.row.fileSize) }}</span>
                </template>
              </el-table-column>
              <el-table-column label="删除时间" width="180">
                <template #default="scope">
                  <span>{{ formatDate(scope.row.deletedAt) }}</span>
                </template>
              </el-table-column>
              <el-table-column label="过期时间" width="180">
                <template #default="scope">
                  <span>{{ formatDate(scope.row.expireAt) }}</span>
                </template>
              </el-table-column>
              <el-table-column label="操作" width="200" fixed="right">
                <template #default="scope">
                  <el-button type="primary" link @click="handleRestore(scope.row)">
                    恢复
                  </el-button>
                  <el-button type="danger" link @click="handlePermanentDelete(scope.row)">
                    永久删除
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
import { getTrashList, restoreFile, restoreAll, permanentDelete, emptyTrash } from '@/api/trash'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const activeMenu = computed(() => route.path)
const trashList = ref([])
const loading = ref(false)

onMounted(() => {
  loadTrashList()
})

const loadTrashList = async () => {
  loading.value = true
  try {
    const response = await getTrashList()
    trashList.value = response.data
  } catch (error) {
    console.error('加载回收站失败:', error)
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

const handleRestore = async (item) => {
  try {
    await restoreFile(item.id)
    ElMessage.success('恢复成功')
    loadTrashList()
  } catch (error) {
    console.error('恢复失败:', error)
  }
}

const handleRestoreAll = async () => {
  try {
    await ElMessageBox.confirm('确定要恢复所有文件吗？', '确认恢复', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'info'
    })
    await restoreAll()
    ElMessage.success('全部恢复成功')
    loadTrashList()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('恢复失败:', error)
    }
  }
}

const handlePermanentDelete = async (item) => {
  try {
    await ElMessageBox.confirm('确定要永久删除此文件吗？删除后无法恢复！', '确认删除', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await permanentDelete(item.id)
    ElMessage.success('删除成功')
    loadTrashList()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
    }
  }
}

const handleEmptyTrash = async () => {
  try {
    await ElMessageBox.confirm('确定要清空回收站吗？所有文件将永久删除！', '确认清空', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await emptyTrash()
    ElMessage.success('回收站已清空')
    loadTrashList()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('清空失败:', error)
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

const formatSize = (bytes) => {
  if (bytes === 0) return '0 B'
  const k = 1024
  const sizes = ['B', 'KB', 'MB', 'GB']
  const i = Math.floor(Math.log(bytes) / Math.log(k))
  return parseFloat((bytes / Math.pow(k, i)).toFixed(2)) + ' ' + sizes[i]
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