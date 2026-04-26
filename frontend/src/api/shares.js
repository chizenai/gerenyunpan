import request from '@/utils/request'

export function createShare(fileId, expireType, password) {
  return request({
    url: '/shares/create',
    method: 'post',
    params: { fileId, expireType, password }
  })
}

export function cancelShare(shareId) {
  return request({
    url: `/shares/${shareId}`,
    method: 'delete'
  })
}

export function getUserShares() {
  return request({
    url: '/shares/list',
    method: 'get'
  })
}

export function getActiveUserShares() {
  return request({
    url: '/shares/active',
    method: 'get'
  })
}

export function getShareByCode(shareCode) {
  return request({
    url: `/shares/code/${shareCode}`,
    method: 'get'
  })
}

export function verifySharePassword(shareCode, password) {
  return request({
    url: `/shares/verify/${shareCode}`,
    method: 'post',
    params: { password }
  })
}