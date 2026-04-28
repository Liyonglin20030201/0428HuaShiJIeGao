import request from '@/utils/request'

export function getPublicPortfolios(params) {
  return request({
    url: '/portfolio/public/list',
    method: 'get',
    params
  })
}

export function getPortfolioById(id) {
  return request({
    url: `/portfolio/public/${id}`,
    method: 'get'
  })
}

export function getArtistPortfolios(artistId, params) {
  return request({
    url: `/portfolio/artist/${artistId}`,
    method: 'get',
    params
  })
}

export function getMyPortfolios(params) {
  return request({
    url: '/portfolio/my',
    method: 'get',
    params
  })
}

export function createPortfolio(data) {
  return request({
    url: '/portfolio',
    method: 'post',
    data
  })
}

export function updatePortfolio(id, data) {
  return request({
    url: `/portfolio/${id}`,
    method: 'put',
    data
  })
}

export function deletePortfolio(id) {
  return request({
    url: `/portfolio/${id}`,
    method: 'delete'
  })
}
