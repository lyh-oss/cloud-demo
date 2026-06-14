export const mockProducts = [
  {
    id: 1,
    name: 'Apple iPhone 15 Pro Max',
    price: 9999,
    imageUrl: 'https://picsum.photos/300/300?random=10',
    salesCount: 2580,
    stock: 100,
    description: '全新一代iPhone，搭载A17芯片，钛金属边框，专业级摄影系统'
  },
  {
    id: 2,
    name: 'MacBook Pro 14英寸',
    price: 14999,
    imageUrl: 'https://picsum.photos/300/300?random=11',
    salesCount: 1250,
    stock: 50,
    description: 'M3 Pro芯片，Liquid Retina XDR显示屏，专业创作利器'
  },
  {
    id: 3,
    name: 'Sony WH-1000XM5 耳机',
    price: 2499,
    imageUrl: 'https://picsum.photos/300/300?random=12',
    salesCount: 3800,
    stock: 200,
    description: '业界领先的降噪技术，极致舒适佩戴，30小时超长续航'
  },
  {
    id: 4,
    name: 'iPad Pro 12.9英寸',
    price: 8999,
    imageUrl: 'https://picsum.photos/300/300?random=13',
    salesCount: 1860,
    stock: 80,
    description: 'M2芯片，Liquid Retina XDR显示屏，Apple Pencil和Magic Keyboard支持'
  },
  {
    id: 5,
    name: 'AirPods Pro 2',
    price: 1899,
    imageUrl: 'https://picsum.photos/300/300?random=14',
    salesCount: 5600,
    stock: 300,
    description: '主动降噪，空间音频，自适应通透模式，MagSafe充电盒'
  },
  {
    id: 6,
    name: '任天堂 Switch OLED',
    price: 2599,
    imageUrl: 'https://picsum.photos/300/300?random=15',
    salesCount: 4200,
    stock: 150,
    description: '7英寸OLED屏幕，增强的音频，更宽的可调支架'
  },
  {
    id: 7,
    name: 'Samsung Galaxy S24 Ultra',
    price: 8999,
    imageUrl: 'https://picsum.photos/300/300?random=16',
    salesCount: 2100,
    stock: 120,
    description: 'Galaxy AI智能助手，2亿像素相机，S Pen手写笔'
  },
  {
    id: 8,
    name: 'Dyson V15 Detect 吸尘器',
    price: 4999,
    imageUrl: 'https://picsum.photos/300/300?random=17',
    salesCount: 1500,
    stock: 60,
    description: '激光灰尘检测，压电式声学传感器，智能灰尘感应'
  }
]

export const mockCategories = [
  { 
    id: 1, 
    name: '手机数码',
    icon: '📱',
    children: [
      { id: 11, name: '智能手机' },
      { id: 12, name: '手机配件' },
      { id: 13, name: '数码周边' }
    ]
  },
  { 
    id: 2, 
    name: '电脑办公',
    icon: '💻',
    children: [
      { id: 21, name: '笔记本电脑' },
      { id: 22, name: '台式机' },
      { id: 23, name: '办公配件' }
    ]
  },
  { 
    id: 3, 
    name: '家用电器',
    icon: '🏠',
    children: [
      { id: 31, name: '厨房电器' },
      { id: 32, name: '生活电器' },
      { id: 33, name: '智能家居' }
    ]
  },
  { 
    id: 4, 
    name: '智能穿戴',
    icon: '⌚',
    children: [
      { id: 41, name: '智能手表' },
      { id: 42, name: '智能手环' },
      { id: 43, name: '智能眼镜' }
    ]
  },
  { 
    id: 5, 
    name: '影音娱乐',
    icon: '🎧',
    children: [
      { id: 51, name: '耳机音响' },
      { id: 52, name: '播放器' },
      { id: 53, name: '影音配件' }
    ]
  },
  { 
    id: 6, 
    name: '游戏设备',
    icon: '🎮',
    children: [
      { id: 61, name: '游戏机' },
      { id: 62, name: '游戏手柄' },
      { id: 63, name: '游戏配件' }
    ]
  }
]

export const mockHotSearch = ['iPhone 15', 'MacBook Pro', 'AirPods', '耳机', '手机', '电脑', '游戏机', '手表']

export const mockHomeData = {
  recommendProducts: mockProducts.slice(0, 6),
  hotProducts: mockProducts.slice(2, 8)
}

export const mockBanners = [
  { id: 1, image: 'https://picsum.photos/1000/480?random=1', link: '#', title: '夏季特惠' },
  { id: 2, image: 'https://picsum.photos/1000/480?random=2', link: '#', title: '新品上市' },
  { id: 3, image: 'https://picsum.photos/1000/480?random=3', link: '#', title: '限时折扣' }
]

export function getGuessLike() {
  return Promise.resolve({ code: 200, data: mockProducts.slice(0, 10) })
}

export function getTodayRecommend() {
  return Promise.resolve({ code: 200, data: mockProducts.slice(0, 6) })
}

export function getBanners() {
  return Promise.resolve({ code: 200, data: mockBanners })
}

export function getCategories() {
  return Promise.resolve({ code: 200, data: mockCategories })
}

export function getHotSearch() {
  return Promise.resolve({ code: 200, data: mockHotSearch })
}

export function getHomeData() {
  return Promise.resolve({ code: 200, data: mockHomeData })
}
