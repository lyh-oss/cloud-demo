import request from '@/utils/request'
import { mockHomeData, mockHotSearch, mockCategories, mockProducts, mockBanners } from './mock'

export const bannerApi = {
  async getBanners() {
    try {
      const res = await request({
        url: '/api/client/banners',
        method: 'get'
      })
      return res
    } catch (error) {
      console.log('使用Mock数据 - 轮播图')
      return { code: 200, data: mockBanners }
    }
  }
}

export const productApi = {
  async getHomeData() {
    try {
      const res = await request({
        url: '/api/client/products/home',
        method: 'get'
      })
      return res
    } catch (error) {
      console.log('使用Mock数据 - 首页')
      return { code: 200, data: mockHomeData }
    }
  },

  async getHotSearch() {
    try {
      const res = await request({
        url: '/api/client/products/hot-search',
        method: 'get'
      })
      return res
    } catch (error) {
      console.log('使用Mock数据 - 热门搜索')
      return { code: 200, data: mockHotSearch }
    }
  },

  async searchProducts(params) {
    try {
      const res = await request({
        url: '/api/client/products/search',
        method: 'get',
        params
      })
      return res
    } catch (error) {
      console.log('使用Mock数据 - 搜索')
      const filtered = mockProducts.filter(p => 
        !params.keyword || p.name.includes(params.keyword)
      )
      return { 
        code: 200, 
        data: { 
          content: filtered, 
          totalElements: filtered.length 
        } 
      }
    }
  },

  async getProductById(id) {
    try {
      const res = await request({
        url: `/api/client/products/${id}`,
        method: 'get'
      })
      return res
    } catch (error) {
      console.log('使用Mock数据 - 商品详情')
      const product = mockProducts.find(p => p.id === parseInt(id))
      return { code: 200, data: product || mockProducts[0] }
    }
  },

  async getProductsByCategory(categoryId, params) {
    try {
      const res = await request({
        url: `/api/client/products/category/${categoryId}`,
        method: 'get',
        params
      })
      return res
    } catch (error) {
      console.log('使用Mock数据 - 分类商品')
      return { 
        code: 200, 
        data: { 
          content: mockProducts, 
          totalElements: mockProducts.length 
        } 
      }
    }
  }
}

export const categoryApi = {
  async getAllCategories() {
    try {
      const res = await request({
        url: '/api/client/categories',
        method: 'get'
      })
      return res
    } catch (error) {
      console.log('使用Mock数据 - 分类列表')
      return { code: 200, data: mockCategories }
    }
  },

  async getCategoryTree() {
    try {
      const res = await request({
        url: '/api/client/categories/tree',
        method: 'get'
      })
      return res
    } catch (error) {
      console.log('使用Mock数据 - 分类树')
      return { code: 200, data: mockCategories }
    }
  }
}

export * from './evaluation'
