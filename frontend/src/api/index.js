import request from './request'

// 认证相关
export const login = (data) => request.post('/auth/login', data)

// 文章相关
export const getArticleList = (params) => request.get('/articles', { params })
export const getArticleById = (id) => request.get(`/articles/${id}`)
export const createArticle = (data) => request.post('/articles', data)
export const updateArticle = (id, data) => request.put(`/articles/${id}`, data)
export const deleteArticle = (id) => request.delete(`/articles/${id}`)
export const likeArticle = (id) => request.post(`/articles/${id}/like`)

// 分类相关
export const getCategoryList = () => request.get('/categories')
export const getCategoryById = (id) => request.get(`/categories/${id}`)
export const createCategory = (data) => request.post('/categories', data)
export const updateCategory = (id, data) => request.put(`/categories/${id}`, data)
export const deleteCategory = (id) => request.delete(`/categories/${id}`)

// 标签相关
export const getTagList = () => request.get('/tags')
export const getTagById = (id) => request.get(`/tags/${id}`)
export const createTag = (data) => request.post('/tags', data)
export const updateTag = (id, data) => request.put(`/tags/${id}`, data)
export const deleteTag = (id) => request.delete(`/tags/${id}`)
