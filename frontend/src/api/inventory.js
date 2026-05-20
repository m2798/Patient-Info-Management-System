import request from '../utils/request'

export function listInventory(params) { return request({ url: '/inventory', params }) }
export function checkInventory(data) { return request({ url: '/inventory/check', method: 'post', data }) }
export function getAlerts(params) { return request({ url: '/inventory/alert', params }) }
