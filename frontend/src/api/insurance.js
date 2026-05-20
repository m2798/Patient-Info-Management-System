import request from '../utils/request'

export function submitClaim(data) { return request({ url: '/insurance/claim', method: 'post', data }) }
export function getClaim(id) { return request({ url: `/insurance/claim/${id}` }) }
export function callbackClaim(id, data) { return request({ url: `/insurance/claim/${id}/callback`, method: 'put', data }) }
