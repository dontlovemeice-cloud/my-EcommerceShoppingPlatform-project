import request from './request'

export function getCartList() {
  return request.get('/cart')
}

export function addToCart(data) {
  return request.post('/cart', data)
}

export function updateCartQuantity(productId, quantity) {
  return request.put(`/cart/${productId}`, null, { params: { quantity } })
}

export function removeFromCart(productId) {
  return request.delete(`/cart/${productId}`)
}
