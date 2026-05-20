import request from '../utils/request'

export function generateBill(patientId) { return request({ url: `/bills/generate/${patientId}`, method: 'post' }) }
export function getBillByPatient(patientId) { return request({ url: `/bills/patient/${patientId}` }) }
export function getBill(id) { return request({ url: `/bills/${id}` }) }
export function settleBill(id, data) { return request({ url: `/bills/${id}/settle`, method: 'post', data }) }
export function refundBill(id, data) { return request({ url: `/bills/${id}/refund`, method: 'post', data }) }
export function listBills(params) { return request({ url: '/bills/list', params }) }
