import request from '../utils/request'

export function queryLogs(params) { return request({ url: '/logs/operation', params }) }
