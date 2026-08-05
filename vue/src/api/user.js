import request from '../utils/request'

export function login(data) {
  return request.post('/api/login', data)
}

export function sendSmsCode(data) {
  return request.post('/api/login/sms/send', data)
}

export function fetchUsers(params) {
  return request.get('/api/users', { params })
}

export function fetchUserDetail(id) {
  return request.get(`/api/users/${id}`)
}

export function createUser(data) {
  return request.post('/api/users', data)
}

export function updateUser(id, data) {
  return request.put(`/api/users/${id}`, data)
}

export function deleteUser(id) {
  return request.delete(`/api/users/${id}`)
}
