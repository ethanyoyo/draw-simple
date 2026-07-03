import request from '@/utils/request'

/**
 * 获取所有图表列表
 */
export function getDiagrams() {
  return request({
    url: '/diagrams',
    method: 'get'
  })
}

/**
 * 根据 ID 获取图表
 * @param {string|number} id 图表 ID
 */
export function getDiagramById(id) {
  return request({
    url: `/diagrams/${id}`,
    method: 'get'
  })
}

/**
 * 创建新图表
 * @param {Object} data 图表数据
 */
export function createDiagram(data) {
  return request({
    url: '/diagrams',
    method: 'post',
    data
  })
}

/**
 * 更新图表
 * @param {string|number} id 图表 ID
 * @param {Object} data 图表数据
 */
export function updateDiagram(id, data) {
  return request({
    url: `/diagrams/${id}`,
    method: 'put',
    data
  })
}

/**
 * 删除图表
 * @param {string|number} id 图表 ID
 */
export function deleteDiagram(id) {
  return request({
    url: `/diagrams/${id}`,
    method: 'delete'
  })
}

/**
 * 搜索图表
 * @param {string} keyword 搜索关键词
 */
export function searchDiagrams(keyword) {
  return request({
    url: '/diagrams/search',
    method: 'get',
    params: { keyword }
  })
}
