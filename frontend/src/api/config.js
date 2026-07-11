import request from './request'

/**
 * 公开接口：获取站点基本信息（站点名称、公告、备案号等），无需登录
 */
export function getConfigBasic() {
  return request.get('/config/basic')
}

/**
 * 公开接口：获取首页配置（首页公告、推荐商品ID等），无需登录
 */
export function getConfigHome() {
  return request.get('/config/home')
}
