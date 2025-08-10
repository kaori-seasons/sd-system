<template>
  <el-container style="height: 100vh;">
    <el-header>
      <div style="display: flex; justify-content: space-between; align-items: center;">
        <span>SD管理系统</span>
        <div style="display: flex; align-items: center;">
          <span style="margin-right: 20px;">欢迎，{{ userInfo.realName || userInfo.username }}</span>
          <el-button 
            type="danger" 
            size="small" 
            @click="logout" 
            style="margin-right: 10px; font-weight: bold; border-radius: 4px; box-shadow: 0 2px 4px rgba(0,0,0,0.1);">
            退出登录
          </el-button>
          <el-dropdown @command="handleCommand">
            <span class="el-dropdown-link">
              <i class="el-icon-user"></i>
              <i class="el-icon-arrow-down el-icon--right"></i>
            </span>
            <el-dropdown-menu slot="dropdown">
              <el-dropdown-item command="profile">个人信息</el-dropdown-item>
              <el-dropdown-item command="logout">退出登录</el-dropdown-item>
            </el-dropdown-menu>
          </el-dropdown>
        </div>
      </div>
    </el-header>
    
    <el-container>
      <el-aside width="200px">
        <el-menu
          :default-active="$route.path"
          class="el-menu-vertical"
          background-color="#545c64"
          text-color="#fff"
          active-text-color="#409EFF"
          router>
          
          <el-menu-item index="/dashboard">
            <i class="el-icon-s-data"></i>
            <span slot="title">仪表板</span>
          </el-menu-item>
          
          <el-menu-item index="/customers" v-if="hasPermission('customer:view')">
            <i class="el-icon-user"></i>
            <span slot="title">客户管理</span>
          </el-menu-item>
          
          <el-menu-item index="/products" v-if="hasPermission('product:view')">
            <i class="el-icon-goods"></i>
            <span slot="title">产品管理</span>
          </el-menu-item>
          
          <el-menu-item index="/inventory" v-if="hasPermission('inventory:view')">
            <i class="el-icon-box"></i>
            <span slot="title">库存管理</span>
          </el-menu-item>
          
          <el-menu-item index="/inquiries" v-if="hasPermission('inquiry:view')">
            <i class="el-icon-document"></i>
            <span slot="title">询价管理</span>
          </el-menu-item>
          
          <el-menu-item index="/quotations" v-if="hasPermission('quotation:view')">
            <i class="el-icon-price-tag"></i>
            <span slot="title">报价管理</span>
          </el-menu-item>
          
          <el-menu-item index="/orders" v-if="hasPermission('order:view')">
            <i class="el-icon-s-order"></i>
            <span slot="title">订单管理</span>
          </el-menu-item>
          
          <el-menu-item index="/deliveries" v-if="hasPermission('delivery:view')">
            <i class="el-icon-truck"></i>
            <span slot="title">发货管理</span>
          </el-menu-item>
          
          <el-menu-item index="/invoices" v-if="hasPermission('invoice:view')">
            <i class="el-icon-money"></i>
            <span slot="title">发票管理</span>
          </el-menu-item>
          
          <el-menu-item index="/payments" v-if="hasPermission('payment:view')">
            <i class="el-icon-bank-card"></i>
            <span slot="title">付款管理</span>
          </el-menu-item>
          
          <el-menu-item index="/audit-logs" v-if="hasPermission('audit:view')">
            <i class="el-icon-document-copy"></i>
            <span slot="title">审计日志</span>
          </el-menu-item>
          

        </el-menu>
      </el-aside>
      
      <el-main>
        <router-view/>
      </el-main>
    </el-container>
  </el-container>
</template>

<script>
export default {
  name: 'Layout',
  data() {
    return {
      userInfo: {}
    }
  },
  mounted() {
    this.loadUserInfo()
  },
  methods: {
    loadUserInfo() {
      const userStr = localStorage.getItem('user')
      if (userStr) {
        this.userInfo = JSON.parse(userStr)
      }
    },
    hasPermission(permission) {
      const userStr = localStorage.getItem('user')
      if (userStr) {
        const user = JSON.parse(userStr)
        return user.permissions && user.permissions.includes(permission)
      }
      return false
    },
    logout() {
      localStorage.removeItem('token')
      localStorage.removeItem('user')
      this.$router.push('/login')
      this.$message.success('已退出登录')
    },
    handleCommand(command) {
      if (command === 'logout') {
        this.logout()
      } else if (command === 'profile') {
        this.$message.info('个人信息功能开发中...')
      }
    }
  }
}
</script>

<style scoped>
.el-header {
  background-color: #409EFF;
  color: white;
  line-height: 60px;
  font-size: 16px;
  font-weight: bold;
}

.el-aside {
  background-color: #545c64;
}

.el-menu-vertical {
  border-right: none;
}

.el-dropdown-link {
  cursor: pointer;
  color: white;
}

.el-dropdown-link:hover {
  color: #f0f0f0;
}
</style>