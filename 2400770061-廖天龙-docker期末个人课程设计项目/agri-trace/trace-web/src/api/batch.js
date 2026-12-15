import request from '@/utils/request'

export const pageBatches = params => request.get('/batches', { params })
export const getBatch = id => request.get(`/batches/${id}`)
export const createBatch = data => request.post('/batches', data)
export const advanceBatch = (id, data) => request.post(`/batches/${id}/advance`, data)
export const recallBatch = (id, data) => request.post(`/batches/${id}/recall`, data)
export const addInspection = (id, data) => request.post(`/batches/${id}/inspections`, data)
export const addLogistics = (id, data) => request.post(`/batches/${id}/logistics`, data)
export const deleteBatch = id => request.delete(`/batches/${id}`)

/** 导出批次 CSV（blob） */
export const exportBatches = params =>
  request.get('/batches/export', { params, responseType: 'blob' })
