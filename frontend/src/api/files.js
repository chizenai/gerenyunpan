import request from '@/utils/request'

export function getFiles(parentId) {
  const params = {}
  if (parentId !== null && parentId !== undefined) {
    params.parentId = parentId
  }
  return request({
    url: '/files/list',
    method: 'get',
    params
  })
}

export function getFileById(fileId) {
  return request({
    url: `/files/${fileId}`,
    method: 'get'
  })
}

export function createFolder(name, parentId) {
  const params = { name }
  if (parentId !== null && parentId !== undefined) {
    params.parentId = parentId
  }
  return request({
    url: '/files/folder',
    method: 'post',
    params
  })
}

export function uploadFile(file, parentId) {
  const formData = new FormData()
  formData.append('file', file)
  if (parentId) {
    formData.append('parentId', parentId)
  }
  
  return request({
    url: '/files/upload',
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

export function renameFile(fileId, newName) {
  return request({
    url: `/files/${fileId}/rename`,
    method: 'put',
    params: { newName }
  })
}

export function moveFile(fileId, targetParentId) {
  return request({
    url: `/files/${fileId}/move`,
    method: 'put',
    params: { targetParentId }
  })
}

export function deleteFile(fileId) {
  return request({
    url: `/files/${fileId}`,
    method: 'delete'
  })
}

export function searchFiles(keyword) {
  return request({
    url: '/files/search',
    method: 'get',
    params: { keyword }
  })
}