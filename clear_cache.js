// 清除前端缓存的脚本
// 在浏览器控制台中运行以下代码

console.log('开始清除前端缓存...')

// 清除localStorage中的用户信息
localStorage.removeItem('token')
localStorage.removeItem('user')

// 清除sessionStorage
sessionStorage.clear()

// 清除所有localStorage（可选）
// localStorage.clear()

console.log('缓存清除完成！')
console.log('当前localStorage内容:', localStorage)

// 刷新页面
// location.reload()