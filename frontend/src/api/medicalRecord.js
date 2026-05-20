import request from '../utils/request'

export function createMedicalRecord(data) { return request({ url: '/medical/records', method: 'post', data }) }
export function updateMedicalRecord(id, data) { return request({ url: `/medical/records/${id}`, method: 'put', data }) }
export function getMedicalRecord(id) { return request({ url: `/medical/records/${id}` }) }
export function getPatientRecords(patientId, params) { return request({ url: `/medical/records/patient/${patientId}`, params }) }
export function deleteMedicalRecord(id) { return request({ url: `/medical/records/${id}`, method: 'delete' }) }
