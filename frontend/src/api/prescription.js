import request from '../utils/request'

export function createPrescription(data) { return request({ url: '/prescriptions', method: 'post', data }) }
export function checkPrescription(id, data) { return request({ url: `/prescriptions/${id}/check`, method: 'put', data }) }
export function getPrescription(id) { return request({ url: `/prescriptions/${id}` }) }
export function getPatientPrescriptions(patientId, params) { return request({ url: `/prescriptions/patient/${patientId}`, params }) }
