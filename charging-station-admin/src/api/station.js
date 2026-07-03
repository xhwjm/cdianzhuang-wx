import request from './request'

export const getStationList = (params) => request.get('/admin/station/list', { params })
export const addStation = (data) => request.post('/admin/station', data)
export const updateStation = (data) => request.put('/admin/station', data)
export const deleteStation = (id) => request.delete(`/admin/station/${id}`)
