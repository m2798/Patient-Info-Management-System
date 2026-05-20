import request from '../utils/request'

export function createAppointment(data) { return request({ url: '/appointments', method: 'post', data }) }
export function adjustAppointment(id, data) { return request({ url: `/appointments/${id}`, method: 'put', data }) }
export function cancelAppointment(id, data) { return request({ url: `/appointments/${id}`, method: 'delete', data }) }
export function getAppointment(id) { return request({ url: `/appointments/${id}` }) }
export function getDoctorSchedule(doctorId, date) { return request({ url: `/appointments/doctor/${doctorId}`, params: { date } }) }
export function getPatientAppointments(patientId, params) { return request({ url: `/appointments/patient/${patientId}`, params }) }
