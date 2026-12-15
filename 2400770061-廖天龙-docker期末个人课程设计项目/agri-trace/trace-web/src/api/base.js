import request from '@/utils/request'

export const listBases = keyword => request.get('/bases', { params: { keyword } })
export const getBase = id => request.get(`/bases/${id}`)
export const createBase = data => request.post('/bases', data)
export const updateBase = (id, data) => request.put(`/bases/${id}`, data)
export const deleteBase = id => request.delete(`/bases/${id}`)
