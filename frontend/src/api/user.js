import request from '../utils/request'

export function listUsersByRole(role, params) { return request({ url: `/users/role/${role}`, params }) }
export function updateUserStatus(userId, data) { return request({ url: `/users/${userId}/status`, method: 'put', data }) }
