import request from '@/utils/request'

export const pageUsers = params => request.get('/users', { params })
export const getUser = id => request.get(`/users/${id}`)
export const updateUserStatus = (id, status) =>
  request.put(`/users/${id}/status`, null, { params: { status } })
export const updateUserRole = (id, role) =>
  request.put(`/users/${id}/role`, null, { params: { role } })
export const resetUserPassword = id => request.put(`/users/${id}/reset-password`)
export const updateProfile = data => request.put('/users/profile', data)
export const changePassword = data => request.put('/users/password', data)
