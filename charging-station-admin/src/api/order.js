import request from './request'

export const getOrderList = (params) => request.get('/admin/order/list', { params })
export const getOrderStatistics = () => request.get('/admin/order/statistics')
