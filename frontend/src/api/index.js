import request from '@/utils/request'

export const authApi = {
  register: (data) => request.post('/auth/register', data),
  login: (data) => request.post('/auth/login', data),
  me: () => request.get('/auth/me'),
  logout: () => request.post('/auth/logout')
}

export const postApi = {
  hot: (page = 1, size = 10) => request.get('/posts/hot', { params: { page, size } }),
  latest: (page = 1, size = 10) => request.get('/posts/list', { params: { page, size } }),
  detail: (id) => request.get(`/posts/${id}`),
  byCategory: (category, page = 1, size = 10) =>
    request.get(`/posts/category/${category}`, { params: { page, size } }),
  byUser: (userId, page = 1, size = 10) =>
    request.get(`/posts/user/${userId}`, { params: { page, size } }),
  create: (data) => request.post('/posts', data),
  like: (id) => request.post(`/posts/${id}/like`)
}

export const userApi = {
  getById: (id) => request.get(`/users/${id}`),
  me: () => request.get('/users/me'),
  update: (data) => request.put('/users/me', data),
  stats: (id) => request.get(`/users/${id}/stats`)
}
