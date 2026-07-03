import request from './request'

export const getChargerList = (params) => request.get('/admin/charger/list', { params })
export const getStationSelectList = () => request.get('/admin/charger/station/list')
export const addCharger = (data) => request.post('/admin/charger', data)
export const updateCharger = (data) => request.put('/admin/charger', data)
export const deleteCharger = (id) => request.delete(`/admin/charger/${id}`)

export const getGunList = (chargerId) => request.get('/admin/charger/gun/list', { params: { chargerId } })
export const addGun = (data) => request.post('/admin/charger/gun', data)
export const updateGun = (data) => request.put('/admin/charger/gun', data)
export const deleteGun = (id) => request.delete(`/admin/charger/gun/${id}`)
