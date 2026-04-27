<template>
  <el-container style="height: 100vh">
    <el-header style="background-color: #409eff; color: #fff; display: flex; align-items: center; justify-content: space-between; padding: 0 20px">
      <div style="display: flex; align-items: center">
        <el-icon :size="28" style="margin-right: 10px"><FolderOpened /></el-icon>
        <span style="font-size: 20px; font-weight: 500">个人云盘</span>
      </div>
      <div style="display: flex; align-items: center; gap: 20px">
        <el-input
          v-model="searchKeyword"
          placeholder="搜索文件..."
          style="width: 300px"
          prefix-icon="Search"
          @keyup.enter="handleSearch"
        >
          <template #append>
            <el-button icon="Search" @click="handleSearch" />
          </template>
        </el-input>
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
          <div style="display: flex; gap: 10px">
            <el-button type="primary" @click="showCreateFolderDialog">
              <el-icon><FolderAdd /></el-icon>
              新建文件夹
            </el-button>
            <el-upload
              :action="uploadUrl"
              :headers="uploadHeaders"
              :data="uploadData"
              :on-success="handleUploadSuccess"
              :on-error="handleUploadError"
              :show-file-list="false"
            >
              <el-button type="success">
                <el-icon><Upload /></el-icon>
                上传文件
              </el-button>
            </el-upload>
          </div>
          <div>
            <el-breadcrumb separator="/" v-if="!searchKeyword">
              <el-breadcrumb-item :to="{ path: '/files' }" @click="goToRoot">根目录</el-breadcrumb-item>
              <el-breadcrumb-item v-for="(item, index) in pathStack" :key="index">
                <span @click="goToPath(index)">{{ item.name }}</span>
              </el-breadcrumb-item>
            </el-breadcrumb>
            <span v-else>搜索结果: "{{ searchKeyword }}"</span>
          </div>
        </div>

        <el-card v-loading="fileStore.loading">
          <div v-if="fileStore.files.length === 0" class="empty-state">
            <el-icon :size="80" style="color: #dcdfe6; margin-bottom: 20px"><FolderOpened /></el-icon>
            <p>{{ searchKeyword ? '没有找到相关文件' : '文件夹为空' }}</p>
            <p style="margin-top: 10px; color: #909399">点击"上传文件"或"新建文件夹"开始</p>
          </div>
          <div v-else class="file-grid">
            <div
              v-for="file in fileStore.files"
              :key="file.id"
              class="file-card card-hover"
              @click="handleFileClick(file)"
              @contextmenu.prevent="showContextMenu($event, file)"
            >
              <div class="file-icon-wrapper">
                <el-icon
                  :size="60"
                  :class="getIconClass(file)"
                >
                  <component :is="getIconName(file)" />
                </el-icon>
              </div>
              <div class="file-info">
                <div class="file-name" :title="file.name">{{ file.name }}</div>
                <div class="file-meta">
                  <span v-if="!file.isFolder">{{ formatSize(file.size) }}</span>
                  <span>{{ formatDate(file.updatedAt) }}</span>
                </div>
              </div>
            </div>
          </div>
        </el-card>
      </el-main>
    </el-container>

    <el-dialog v-model="createFolderVisible" title="新建文件夹" width="400px">
      <el-form :model="folderForm" label-width="80px">
        <el-form-item label="文件夹名">
          <el-input v-model="folderForm.name" placeholder="请输入文件夹名" @keyup.enter="handleCreateFolder" />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="createFolderVisible = false">取消</el-button>
          <el-button type="primary" @click="handleCreateFolder">确定</el-button>
        </span>
      </template>
    </el-dialog>

    <el-dialog v-model="renameVisible" title="重命名" width="400px">
      <el-form :model="renameForm" label-width="80px">
        <el-form-item label="新名称">
          <el-input v-model="renameForm.name" placeholder="请输入新名称" @keyup.enter="handleRename" />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="renameVisible = false">取消</el-button>
          <el-button type="primary" @click="handleRename">确定</el-button>
        </span>
      </template>
    </el-dialog>

    <el-dialog v-model="shareVisible" title="创建分享链接" width="500px">
      <el-form :model="shareForm" label-width="100px">
        <el-form-item label="有效期">
          <el-select v-model="shareForm.expireType" placeholder="请选择有效期">
            <el-option label="永久有效" value="FOREVER" />
            <el-option label="1天" value="ONE_DAY" />
            <el-option label="7天" value="SEVEN_DAYS" />
            <el-option label="30天" value="THIRTY_DAYS" />
          </el-select>
        </el-form-item>
        <el-form-item label="访问密码">
          <el-input v-model="shareForm.password" placeholder="留空则不需要密码" show-password />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="shareVisible = false">取消</el-button>
          <el-button type="primary" @click="handleShare">创建分享</el-button>
        </span>
      </template>
    </el-dialog>

    <el-dialog v-model="shareResultVisible" title="分享链接" width="500px">
      <el-descriptions :column="1" border>
        <el-descriptions-item label="分享链接">
          <el-input :value="shareLink" readonly style="width: 300px">
            <template #append>
              <el-button @click="copyShareLink">复制</el-button>
            </template>
          </el-input>
        </el-descriptions-item>
        <el-descriptions-item label="提取密码">
          {{ shareForm.password || '无密码' }}
        </el-descriptions-item>
        <el-descriptions-item label="有效期">
          {{ getExpireTypeText(shareForm.expireType) }}
        </el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <el-button type="primary" @click="shareResultVisible = false">关闭</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="permissionVisible" title="权限设置" width="500px">
      <el-form :model="permissionForm" label-width="100px">
        <el-form-item label="权限类型">
          <el-radio-group v-model="permissionForm.permissionType">
            <el-radio value="PRIVATE">私有</el-radio>
            <el-radio value="PUBLIC">公开</el-radio>
            <el-radio value="SPECIFIED">指定成员</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="当前用户" v-if="permissionForm.permissionType === 'SPECIFIED'">
          <el-table :data="permissionUsers" border style="width: 100%">
            <el-table-column prop="username" label="用户名" />
            <el-table-column prop="permissionLevel" label="权限">
              <template #default="scope">
                <el-select v-model="scope.row.permissionLevel" placeholder="选择权限" @change="handlePermissionChange(scope.row)">
                  <el-option label="查看" value="VIEW" />
                  <el-option label="下载" value="DOWNLOAD" />
                  <el-option label="编辑" value="EDIT" />
                </el-select>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="80">
              <template #default="scope">
                <el-button type="danger" link @click="removePermissionUser(scope.$index)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
          <el-button style="margin-top: 10px" @click="showAddUserDialog">添加用户</el-button>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="permissionVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSavePermission">保存</el-button>
        </span>
      </template>
    </el-dialog>

    <div 
      v-if="contextMenuVisible" 
      class="context-menu"
      :style="{ left: contextMenuX + 'px', top: contextMenuY + 'px' }"
    >
      <div class="context-menu-item" @click="handleOpenFile">
        <el-icon><View /></el-icon>
        <span>打开</span>
      </div>
      <div class="context-menu-item" @click="showRenameDialog">
        <el-icon><Edit /></el-icon>
        <span>重命名</span>
      </div>
      <div class="context-menu-item" @click="showMoveDialog">
        <el-icon><Operation /></el-icon>
        <span>移动</span>
      </div>
      <div class="context-menu-item" @click="showShareDialog">
        <el-icon><Share /></el-icon>
        <span>分享</span>
      </div>
      <div class="context-menu-item" @click="showPermissionDialog">
        <el-icon><Lock /></el-icon>
        <span>权限</span>
      </div>
      <div class="context-menu-item" @click="handleDownload">
        <el-icon><Download /></el-icon>
        <span>下载</span>
      </div>
      <div class="context-menu-item" @click="handleDelete">
        <el-icon><Delete /></el-icon>
        <span>删除</span>
      </div>
    </div>

    <el-dialog v-model="moveVisible" title="移动到" width="500px">
      <el-tree
        ref="moveTreeRef"
        :data="folderTree"
        :props="{ label: 'name', children: 'children' }"
        node-key="id"
        default-expand-all
        highlight-current
        @node-click="handleFolderSelect"
      />
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="moveVisible = false">取消</el-button>
          <el-button type="primary" @click="handleMove">确定</el-button>
        </span>
      </template>
    </el-dialog>

    <el-dialog v-model="previewVisible" title="文件预览" width="800px" top="5vh">
      <div v-if="previewFile">
        <div v-if="isImage(previewFile)" class="preview-image">
          <img :src="previewUrl" :alt="previewFile.name" style="max-width: 100%; max-height: 70vh" />
        </div>
        <div v-else-if="isVideo(previewFile)" class="preview-video">
          <video :src="previewUrl" controls style="width: 100%; max-height: 70vh">
            您的浏览器不支持视频播放
          </video>
        </div>
        <div v-else class="preview-unsupported">
          <el-icon :size="80"><Document /></el-icon>
          <p>此文件类型不支持在线预览</p>
          <p style="margin-top: 10px">请下载后查看</p>
          <el-button type="primary" style="margin-top: 20px" @click="handleDownloadFromPreview">
            下载文件
          </el-button>
        </div>
      </div>
    </el-dialog>
  </el-container>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onUnmounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '@/store/user'
import { useFileStore } from '@/store/files'
import { createShare } from '@/api/shares'
import { setFilePermission, addUserPermission, getFilePermissions } from '@/api/permissions'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()
const fileStore = useFileStore()

const activeMenu = computed(() => route.path)
const searchKeyword = ref('')
const pathStack = ref([])
const selectedFile = ref(null)
const createFolderVisible = ref(false)
const renameVisible = ref(false)
const shareVisible = ref(false)
const shareResultVisible = ref(false)
const permissionVisible = ref(false)
const contextMenuVisible = ref(false)
const contextMenuX = ref(0)
const contextMenuY = ref(0)
const moveVisible = ref(false)
const previewVisible = ref(false)

const folderForm = reactive({ name: '' })
const renameForm = reactive({ name: '' })
const shareForm = reactive({
  fileId: null,
  expireType: 'FOREVER',
  password: ''
})
const permissionForm = reactive({
  fileId: null,
  permissionType: 'PRIVATE'
})
const permissionUsers = ref([])
const previewFile = ref(null)
const selectedFolderId = ref(null)

const uploadUrl = computed(() => '/api/files/upload')
const uploadHeaders = computed(() => ({
  Authorization: `Bearer ${userStore.token}`
}))
const uploadData = computed(() => {
  const data = {}
  if (fileStore.currentFolder !== null && fileStore.currentFolder !== undefined) {
    data.parentId = fileStore.currentFolder
  }
  return data
})

const previewUrl = computed(() => {
  if (previewFile.value) {
    return `/api/preview/${previewFile.value.id}`
  }
  return ''
})

const shareLink = computed(() => {
  const baseUrl = window.location.origin
  return `${baseUrl}/share/${shareForm.shareCode}`
})

const folderTree = ref([{ id: null, name: '根目录', children: [] }])

onMounted(() => {
  loadFiles()
  document.addEventListener('click', handleDocumentClick)
})

onUnmounted(() => {
  document.removeEventListener('click', handleDocumentClick)
})

const loadFiles = async () => {
  try {
    await fileStore.fetchFiles(fileStore.currentFolder)
  } catch (error) {
    console.error('加载文件失败:', error)
  }
}

const handleCommand = (command) => {
  if (command === 'logout') {
    userStore.logout()
    router.push('/login')
    ElMessage.success('已退出登录')
  }
}

const showCreateFolderDialog = () => {
  folderForm.name = ''
  createFolderVisible.value = true
}

const handleCreateFolder = async () => {
  if (!folderForm.name.trim()) {
    ElMessage.warning('请输入文件夹名')
    return
  }
  try {
    await fileStore.handleCreateFolder(folderForm.name.trim(), fileStore.currentFolder)
    createFolderVisible.value = false
    ElMessage.success('文件夹创建成功')
  } catch (error) {
    console.error('创建文件夹失败:', error)
  }
}

const handleUploadSuccess = (response) => {
  if (response.code === 200) {
    ElMessage.success('文件上传成功')
    loadFiles()
  } else {
    ElMessage.error(response.message || '上传失败')
  }
}

const handleUploadError = (error) => {
  ElMessage.error('上传失败: ' + error.message)
}

const handleSearch = async () => {
  if (!searchKeyword.value.trim()) {
    await loadFiles()
    return
  }
  try {
    await fileStore.handleSearch(searchKeyword.value.trim())
  } catch (error) {
    console.error('搜索失败:', error)
  }
}

const goToRoot = async () => {
  pathStack.value = []
  await fileStore.fetchFiles(null)
}

const goToPath = async (index) => {
  const newPath = pathStack.value.slice(0, index + 1)
  pathStack.value = newPath
  const parentId = newPath.length > 0 ? newPath[newPath.length - 1].id : null
  await fileStore.fetchFiles(parentId)
}

const handleFileClick = (file) => {
  if (file.isFolder) {
    pathStack.value.push({ id: file.id, name: file.name })
    fileStore.fetchFiles(file.id)
  } else {
    openPreview(file)
  }
}

const showContextMenu = (event, file) => {
  selectedFile.value = file
  contextMenuX.value = event.clientX
  contextMenuY.value = event.clientY
  contextMenuVisible.value = true
}

const closeContextMenu = () => {
  contextMenuVisible.value = false
}

const handleDocumentClick = (event) => {
  if (contextMenuVisible.value) {
    const contextMenuEl = document.querySelector('.context-menu')
    if (contextMenuEl && !contextMenuEl.contains(event.target)) {
      closeContextMenu()
    }
  }
}

const handleOpenFile = () => {
  contextMenuVisible.value = false
  if (selectedFile.value.isFolder) {
    handleFileClick(selectedFile.value)
  } else {
    openPreview(selectedFile.value)
  }
}

const openPreview = (file) => {
  previewFile.value = file
  previewVisible.value = true
}

const showRenameDialog = () => {
  contextMenuVisible.value = false
  renameForm.name = selectedFile.value.name
  renameVisible.value = true
}

const handleRename = async () => {
  if (!renameForm.name.trim()) {
    ElMessage.warning('请输入新名称')
    return
  }
  try {
    await fileStore.handleRenameFile(selectedFile.value.id, renameForm.name.trim())
    renameVisible.value = false
    ElMessage.success('重命名成功')
  } catch (error) {
    console.error('重命名失败:', error)
  }
}

const showMoveDialog = () => {
  contextMenuVisible.value = false
  buildFolderTree()
  moveVisible.value = true
}

const buildFolderTree = () => {
  folderTree.value = [{ id: null, name: '根目录', children: [] }]
  const buildChildren = (parent, parentId) => {
    const children = fileStore.folders.filter(f => f.parentId === parentId)
    parent.children = children.map(f => ({ id: f.id, name: f.name, children: [] }))
    parent.children.forEach(child => buildChildren(child, child.id))
  }
  buildChildren(folderTree.value[0], null)
}

const handleFolderSelect = (data) => {
  selectedFolderId.value = data.id
}

const handleMove = async () => {
  if (selectedFolderId.value === undefined) {
    ElMessage.warning('请选择目标文件夹')
    return
  }
  if (selectedFolderId.value === selectedFile.value.id) {
    ElMessage.warning('不能移动到自身')
    return
  }
  try {
    await fileStore.handleMoveFile(selectedFile.value.id, selectedFolderId.value)
    moveVisible.value = false
    ElMessage.success('移动成功')
  } catch (error) {
    console.error('移动失败:', error)
  }
}

const showShareDialog = () => {
  contextMenuVisible.value = false
  shareForm.fileId = selectedFile.value.id
  shareForm.expireType = 'FOREVER'
  shareForm.password = ''
  shareVisible.value = true
}

const handleShare = async () => {
  try {
    const response = await createShare(shareForm.fileId, shareForm.expireType, shareForm.password)
    shareForm.shareCode = response.data.shareCode
    shareVisible.value = false
    shareResultVisible.value = true
  } catch (error) {
    console.error('创建分享失败:', error)
  }
}

const copyShareLink = () => {
  navigator.clipboard.writeText(shareLink.value).then(() => {
    ElMessage.success('链接已复制到剪贴板')
  })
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

const showPermissionDialog = () => {
  contextMenuVisible.value = false
  permissionForm.fileId = selectedFile.value.id
  permissionForm.permissionType = selectedFile.value.permissionType || 'PRIVATE'
  permissionUsers.value = []
  if (permissionForm.permissionType === 'SPECIFIED') {
    loadFilePermissions()
  }
  permissionVisible.value = true
}

const loadFilePermissions = async () => {
  try {
    const response = await getFilePermissions(permissionForm.fileId)
    permissionUsers.value = response.data || []
  } catch (error) {
    console.error('加载权限失败:', error)
  }
}

const handleSavePermission = async () => {
  try {
    await setFilePermission(permissionForm.fileId, permissionForm.permissionType)
    permissionVisible.value = false
    ElMessage.success('权限设置成功')
  } catch (error) {
    console.error('设置权限失败:', error)
  }
}

const handlePermissionChange = (row) => {
  console.log('权限变更:', row)
}

const removePermissionUser = (index) => {
  permissionUsers.value.splice(index, 1)
}

const showAddUserDialog = () => {
  ElMessage.info('添加用户功能待实现')
}

const handleDownload = () => {
  contextMenuVisible.value = false
  downloadFile(selectedFile.value.id)
}

const handleDownloadFromPreview = () => {
  downloadFile(previewFile.value.id)
}

const downloadFile = async (fileId) => {
  const token = localStorage.getItem('token')
  const url = `/api/preview/${fileId}/download`
  
  try {
    const response = await fetch(url, {
      headers: {
        'Authorization': `Bearer ${token}`
      }
    })
    
    if (!response.ok) {
      throw new Error('下载失败')
    }
    
    const blob = await response.blob()
    const contentDisposition = response.headers.get('Content-Disposition')
    let filename = 'download'
    
    if (contentDisposition) {
      const matches = contentDisposition.match(/filename="?([^"]+)"?/)
      if (matches && matches[1]) {
        filename = decodeURIComponent(matches[1].replace(/\+/g, ' '))
      }
    }
    
    const blobUrl = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = blobUrl
    link.download = filename
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    window.URL.revokeObjectURL(blobUrl)
  } catch (error) {
    console.error('下载失败:', error)
    ElMessage.error('下载失败')
  }
}

const handleDelete = async () => {
  contextMenuVisible.value = false
  try {
    await ElMessageBox.confirm('确定要删除此文件/文件夹吗？', '确认删除', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await fileStore.handleDeleteFile(selectedFile.value.id)
    ElMessage.success('已移至回收站')
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
    }
  }
}

const getIconName = (file) => {
  if (file.isFolder) return 'Folder'
  const name = file.name.toLowerCase()
  if (/\.(jpg|jpeg|png|gif|bmp|webp|svg)$/.test(name)) return 'Picture'
  if (/\.(mp4|webm|ogg|mov|avi|mkv)$/.test(name)) return 'VideoCamera'
  if (/\.(doc|docx)$/.test(name)) return 'Document'
  if (/\.(xls|xlsx)$/.test(name)) return 'Grid'
  if (/\.(ppt|pptx)$/.test(name)) return 'Present'
  if (/\.pdf$/.test(name)) return 'Reading'
  if (/\.txt$/.test(name)) return 'EditPen'
  return 'Document'
}

const getIconClass = (file) => {
  if (file.isFolder) return 'folder-icon'
  const name = file.name.toLowerCase()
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
  return date.toLocaleDateString('zh-CN')
}

const isImage = (file) => {
  if (!file || !file.name) return false
  const name = file.name.toLowerCase()
  return /\.(jpg|jpeg|png|gif|bmp|webp|svg)$/.test(name)
}

const isVideo = (file) => {
  if (!file || !file.name) return false
  const name = file.name.toLowerCase()
  return /\.(mp4|webm|ogg|mov|avi|mkv)$/.test(name)
}
</script>

<style scoped>
.file-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(180px, 1fr));
  gap: 20px;
}

.file-card {
  padding: 20px;
  text-align: center;
  cursor: pointer;
  border: 1px solid #ebeef5;
  border-radius: 8px;
}

.file-icon-wrapper {
  margin-bottom: 12px;
}

.file-name {
  font-size: 14px;
  color: #303133;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  margin-bottom: 6px;
}

.file-meta {
  font-size: 12px;
  color: #909399;
  display: flex;
  justify-content: space-between;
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

.empty-state {
  text-align: center;
  padding: 80px 0;
  color: #909399;
}

.context-menu {
  position: fixed;
  z-index: 1000;
  background-color: #fff;
  border-radius: 4px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  min-width: 140px;
  padding: 4px 0;
}

.context-menu-item {
  display: flex;
  align-items: center;
  padding: 8px 16px;
  cursor: pointer;
  font-size: 14px;
  color: #606266;
  transition: background-color 0.2s;
}

.context-menu-item:hover {
  background-color: #ecf5ff;
  color: #409eff;
}

.context-menu-item .el-icon {
  margin-right: 8px;
}
</style>