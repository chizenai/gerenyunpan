import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { getFiles, createFolder, uploadFile, renameFile, moveFile, deleteFile, searchFiles } from '@/api/files'

export const useFileStore = defineStore('files', () => {
  const files = ref([])
  const currentFolder = ref(null)
  const breadcrumbs = ref([])
  const loading = ref(false)

  const folders = computed(() => files.value.filter(f => f.isFolder))
  const fileItems = computed(() => files.value.filter(f => !f.isFolder))

  async function fetchFiles(parentId = null) {
    loading.value = true
    try {
      const response = await getFiles(parentId)
      files.value = response.data
      if (parentId) {
        currentFolder.value = parentId
        breadcrumbs.value.push(parentId)
      } else {
        currentFolder.value = null
        breadcrumbs.value = []
      }
      return response
    } catch (error) {
      throw error
    } finally {
      loading.value = false
    }
  }

  async function handleCreateFolder(name, parentId) {
    try {
      const response = await createFolder(name, parentId)
      await fetchFiles(currentFolder.value)
      return response
    } catch (error) {
      throw error
    }
  }

  async function handleUploadFile(file, parentId) {
    try {
      const response = await uploadFile(file, parentId)
      await fetchFiles(currentFolder.value)
      return response
    } catch (error) {
      throw error
    }
  }

  async function handleRenameFile(fileId, newName) {
    try {
      const response = await renameFile(fileId, newName)
      await fetchFiles(currentFolder.value)
      return response
    } catch (error) {
      throw error
    }
  }

  async function handleMoveFile(fileId, targetParentId) {
    try {
      const response = await moveFile(fileId, targetParentId)
      await fetchFiles(currentFolder.value)
      return response
    } catch (error) {
      throw error
    }
  }

  async function handleDeleteFile(fileId) {
    try {
      const response = await deleteFile(fileId)
      await fetchFiles(currentFolder.value)
      return response
    } catch (error) {
      throw error
    }
  }

  async function handleSearch(keyword) {
    loading.value = true
    try {
      const response = await searchFiles(keyword)
      files.value = response.data
      return response
    } catch (error) {
      throw error
    } finally {
      loading.value = false
    }
  }

  function goBack() {
    if (breadcrumbs.value.length > 0) {
      breadcrumbs.value.pop()
      const newParent = breadcrumbs.value.length > 0 ? breadcrumbs.value[breadcrumbs.value.length - 1] : null
      currentFolder.value = newParent
      return fetchFiles(newParent)
    }
  }

  return {
    files,
    currentFolder,
    breadcrumbs,
    loading,
    folders,
    fileItems,
    fetchFiles,
    handleCreateFolder,
    handleUploadFile,
    handleRenameFile,
    handleMoveFile,
    handleDeleteFile,
    handleSearch,
    goBack
  }
})