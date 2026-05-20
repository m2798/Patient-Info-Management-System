import request from '../utils/request'

export function createPatient(data) { return request({ url: '/patients', method: 'post', data }) }
export function updatePatient(patientId, data) { return request({ url: `/patients/${patientId}`, method: 'put', data }) }
export function getPatient(patientId) { return request({ url: `/patients/${patientId}` }) }
export function listPatients(params) { return request({ url: '/patients/list', params }) }
export function deletePatient(patientId) { return request({ url: `/patients/${patientId}`, method: 'delete' }) }
