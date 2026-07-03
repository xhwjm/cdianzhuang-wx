import request from './request'

export const login = (data) => request.post('/admin/login', data)
