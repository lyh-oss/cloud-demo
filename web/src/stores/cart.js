import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { getCartList, addCartItem, updateCartQuantity, deleteCartItem, toggleCartItemSelect, toggleSelectAll } from '@/api/cart'

export const useCartStore = defineStore('cart', () => {
  const cartList = ref(null)
  const loading = ref(false)

  const isLoggedIn = () => {
    return !!localStorage.getItem('token') && !!localStorage.getItem('userId')
  }

  const getUserId = () => {
    const userId = localStorage.getItem('userId')
    if (!userId) {
      throw new Error('请先登录')
    }
    return parseInt(userId)
  }

  const fetchCartList = async () => {
    loading.value = true
    try {
      const res = await getCartList(getUserId())
      cartList.value = res.data
    } catch (error) {
      console.error('获取购物车失败:', error)
    } finally {
      loading.value = false
    }
  }

  const addToCart = async (productId, quantity = 1, spec = '默认') => {
    try {
      await addCartItem(getUserId(), { productId, quantity, spec })
      await fetchCartList()
      return true
    } catch (error) {
      console.error('添加购物车失败:', error)
      return false
    }
  }

  const updateQuantity = async (cartItemId, quantity) => {
    try {
      await updateCartQuantity(getUserId(), cartItemId, quantity)
      await fetchCartList()
      return true
    } catch (error) {
      console.error('更新数量失败:', error)
      return false
    }
  }

  const removeItem = async (cartItemId) => {
    try {
      await deleteCartItem(getUserId(), cartItemId)
      await fetchCartList()
      return true
    } catch (error) {
      console.error('删除商品失败:', error)
      return false
    }
  }

  const toggleSelect = async (cartItemId) => {
    try {
      await toggleCartItemSelect(getUserId(), cartItemId)
      await fetchCartList()
      return true
    } catch (error) {
      console.error('切换选中失败:', error)
      return false
    }
  }

  const toggleAll = async (selected) => {
    try {
      await toggleSelectAll(getUserId(), selected)
      await fetchCartList()
      return true
    } catch (error) {
      console.error('全选失败:', error)
      return false
    }
  }

  const selectedCount = computed(() => {
    if (!cartList.value || !cartList.value.items) return 0
    return cartList.value.items.filter(item => item.selected).length
  })

  const selectedTotal = computed(() => {
    if (!cartList.value || !cartList.value.items) return 0
    return cartList.value.items
      .filter(item => item.selected)
      .reduce((sum, item) => sum + item.subtotal, 0)
  })

  const isAllSelected = computed(() => {
    if (!cartList.value || !cartList.value.items || cartList.value.items.length === 0) return false
    return cartList.value.items.every(item => item.selected)
  })

  return {
    cartList,
    loading,
    fetchCartList,
    addToCart,
    updateQuantity,
    removeItem,
    toggleSelect,
    toggleAll,
    selectedCount,
    selectedTotal,
    isAllSelected
  }
})