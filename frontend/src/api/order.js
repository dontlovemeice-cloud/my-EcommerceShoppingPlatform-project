import request from './request'

export function createOrder() {
  return request.post('/order')
}

export function getOrderPage(params) {
  return request.get('/order/page', { params })
}

export function getOrderById(id) {
  return request.get(`/order/${id}`)
}

export function cancelOrder(id) {
  return request.put(`/order/${id}/cancel`)
}

export function payOrder(id) {
  return request.put(`/order/${id}/pay`)
}
