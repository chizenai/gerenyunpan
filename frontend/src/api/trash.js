import request from '@/utils/request'

export function getTrashList() {
  return request({
    url: '/trash/list',
    method: 'get'
  })
}

export function restoreFile(trashId) {
  return request({
    url: `/trash/restore/${trashId}`,
    method: 'post'
  })
}

export function restoreAll() {
  return request({
    url: '/trash/restore-all',
    method: 'post'
  })
}

export function permanentDelete(trashId) {
  return request({
    url: `/trash/${trashId}`,
    method: 'delete'
  })
}

export function emptyTrash() {
  return request({
    url: '/trash/empty',
    method: 'delete'
  })
}