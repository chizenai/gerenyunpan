import request from '@/utils/request'

export function setFilePermission(fileId, permissionType) {
  return request({
    url: `/permissions/file/${fileId}`,
    method: 'put',
    params: { permissionType }
  })
}

export function addUserPermission(fileId, userId, level) {
  return request({
    url: `/permissions/file/${fileId}/user`,
    method: 'post',
    params: { userId, level }
  })
}

export function removeUserPermission(fileId, userId) {
  return request({
    url: `/permissions/file/${fileId}/user/${userId}`,
    method: 'delete'
  })
}

export function updateUserPermission(fileId, userId, level) {
  return request({
    url: `/permissions/file/${fileId}/user/${userId}`,
    method: 'put',
    params: { level }
  })
}

export function getFilePermissions(fileId) {
  return request({
    url: `/permissions/file/${fileId}`,
    method: 'get'
  })
}

export function canView(fileId) {
  return request({
    url: `/permissions/file/${fileId}/can-view`,
    method: 'get'
  })
}

export function canDownload(fileId) {
  return request({
    url: `/permissions/file/${fileId}/can-download`,
    method: 'get'
  })
}

export function canEdit(fileId) {
  return request({
    url: `/permissions/file/${fileId}/can-edit`,
    method: 'get'
  })
}