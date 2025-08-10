// 缓存管理工具
export const clearUserCache = () => {
  localStorage.removeItem('token')
  localStorage.removeItem('user')
  console.log('用户缓存已清除')
}

export const clearAllCache = () => {
  localStorage.clear()
  console.log('所有缓存已清除')
}

export const getUserInfo = () => {
  const userStr = localStorage.getItem('user')
  return userStr ? JSON.parse(userStr) : null
}

export const getToken = () => {
  return localStorage.getItem('token')
}

export const isLoggedIn = () => {
  return !!getToken()
} 