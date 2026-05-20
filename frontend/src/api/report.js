import request from '../utils/request'

export function admissionReport(params) { return request({ url: '/reports/admission', params }) }
export function inventoryReport(params) { return request({ url: '/reports/inventory', params }) }
export function financeReport(params) { return request({ url: '/reports/finance', params }) }
export function visitReport(params) { return request({ url: '/reports/patient-visit', params }) }
