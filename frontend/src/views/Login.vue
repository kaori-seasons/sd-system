<template>
  <div class="login-container">
    <div class="login-box">
      <div class="login-header">
        <h2>SD管理系统</h2>
        <p>销售与分销管理系统</p>
      </div>
      
      <el-form ref="loginForm" :model="loginForm" :rules="loginRules" class="login-form">
        <el-form-item prop="username">
          <el-input 
            v-model="loginForm.username" 
            placeholder="用户名"
            prefix-icon="el-icon-user"
            size="large">
          </el-input>
        </el-form-item>
        
        <el-form-item prop="password">
          <el-input 
            v-model="loginForm.password" 
            type="password" 
            placeholder="密码"
            prefix-icon="el-icon-lock"
            size="large"
            @keyup.enter.native="handleLogin">
          </el-input>
        </el-form-item>
        
        <el-form-item>
          <el-button 
            type="primary" 
            :loading="loading"
            size="large" 
            class="login-button"
            @click="handleLogin">
            {{ loading ? '登录中...' : '登录' }}
          </el-button>
        </el-form-item>
        
        <div class="login-footer">
          <el-link type="primary" @click="showRegisterDialog">注册新用户</el-link>
          <el-link type="warning" @click="clearCache" style="margin-left: 20px;">清除缓存</el-link>
        </div>
      </el-form>
    </div>
    
    <!-- 注册对话框 -->
    <el-dialog title="用户注册" :visible.sync="showRegister" width="400px">
      <el-form ref="registerForm" :model="registerForm" :rules="registerRules" label-width="80px">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="registerForm.username" placeholder="请输入用户名"></el-input>
        </el-form-item>
        
        <el-form-item label="密码" prop="password">
          <el-input v-model="registerForm.password" type="password" placeholder="请输入密码"></el-input>
        </el-form-item>
        
        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input v-model="registerForm.confirmPassword" type="password" placeholder="请确认密码"></el-input>
        </el-form-item>
        
        <el-form-item label="真实姓名" prop="realName">
          <el-input v-model="registerForm.realName" placeholder="请输入真实姓名"></el-input>
        </el-form-item>
        
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="registerForm.email" placeholder="请输入邮箱"></el-input>
        </el-form-item>
        
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="registerForm.phone" placeholder="请输入手机号"></el-input>
        </el-form-item>
        
        <el-form-item label="选择角色" prop="roleId">
          <el-select v-model="registerForm.roleId" placeholder="请选择角色" style="width: 100%">
            <el-option 
              v-for="role in roles" 
              :key="role.id" 
              :label="role.roleName" 
              :value="role.id">
              <span style="float: left">{{ role.roleName }}</span>
              <span style="float: right; color: #8492a6; font-size: 13px">{{ role.description }}</span>
            </el-option>
          </el-select>
          <!-- 调试信息 -->
          <div v-if="roles.length === 0" style="color: red; font-size: 12px; margin-top: 5px;">
            正在加载角色数据...
          </div>
          <div v-else style="color: green; font-size: 12px; margin-top: 5px;">
            已加载 {{ roles.length }} 个角色
          </div>
        </el-form-item>
      </el-form>
      
      <div slot="footer" class="dialog-footer">
        <el-button @click="showRegister = false">取消</el-button>
        <el-button type="primary" :loading="registerLoading" @click="handleRegister">
          {{ registerLoading ? '注册中...' : '注册' }}
        </el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import axios from 'axios'

export default {
  name: 'Login',
  data() {
    const validateConfirmPassword = (rule, value, callback) => {
      if (value !== this.registerForm.password) {
        callback(new Error('两次输入密码不一致'))
      } else {
        callback()
      }
    }
    
    return {
      loading: false,
      registerLoading: false,
      showRegister: false,
      loginForm: {
        username: '',
        password: ''
      },
      registerForm: {
        username: '',
        password: '',
        confirmPassword: '',
        realName: '',
        email: '',
        phone: '',
        roleId: null
      },
      roles: [],
      loginRules: {
        username: [
          { required: true, message: '请输入用户名', trigger: 'blur' }
        ],
        password: [
          { required: true, message: '请输入密码', trigger: 'blur' }
        ]
      },
      registerRules: {
        username: [
          { required: true, message: '请输入用户名', trigger: 'blur' },
          { min: 3, max: 20, message: '用户名长度在 3 到 20 个字符', trigger: 'blur' }
        ],
        password: [
          { required: true, message: '请输入密码', trigger: 'blur' },
          { min: 6, message: '密码长度不能少于 6 个字符', trigger: 'blur' }
        ],
        confirmPassword: [
          { required: true, message: '请确认密码', trigger: 'blur' },
          { validator: validateConfirmPassword, trigger: 'blur' }
        ],
        realName: [
          { required: true, message: '请输入真实姓名', trigger: 'blur' }
        ],
        email: [
          { required: true, message: '请输入邮箱', trigger: 'blur' },
          { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
        ],
        phone: [
          { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
        ],
        roleId: [
          { required: true, message: '请选择角色', trigger: 'change' }
        ]
      }
    }
  },
  async mounted() {
    // 获取角色列表
    await this.loadRoles()
  },
  methods: {
    async loadRoles() {
      try {
        console.log('开始加载角色列表...')
        const response = await axios.get('/api/auth/roles')
        console.log('角色接口响应:', response)
        if (response.code === 200) {
          this.roles = response.data
          console.log('角色列表加载成功:', this.roles)
        } else {
          console.error('角色接口返回错误:', response)
        }
      } catch (error) {
        console.error('获取角色列表失败:', error)
        this.$message.error('获取角色列表失败')
      }
    },
    
    async showRegisterDialog() {
      this.showRegister = true
      // 确保角色数据已加载
      if (this.roles.length === 0) {
        await this.loadRoles()
      }
    },
    clearCache() {
      localStorage.removeItem('token')
      localStorage.removeItem('user')
      this.$message.success('缓存已清除，请重新登录')
      console.log('用户缓存已清除')
    },
    
    async handleLogin() {
      try {
        await this.$refs.loginForm.validate()
        this.loading = true
        
        const response = await axios.post('/api/auth/login', this.loginForm)
        
        if (response.code === 200) {
          // 保存token和用户信息
          localStorage.setItem('token', response.data.token)
          localStorage.setItem('user', JSON.stringify(response.data.user))
          
          // 设置axios默认headers
          axios.defaults.headers.common['Authorization'] = `Bearer ${response.data.token}`
          
          this.$message.success('登录成功')
          this.$router.push('/dashboard')
        } else {
          this.$message.error(response.message || '登录失败')
        }
      } catch (error) {
        console.error('登录错误:', error)
        this.$message.error(error.response?.data?.message || '登录失败')
      } finally {
        this.loading = false
      }
    },
    
    async handleRegister() {
      try {
        await this.$refs.registerForm.validate()
        this.registerLoading = true
        
        const { confirmPassword, ...registerData } = this.registerForm
        const response = await axios.post('/api/auth/register', registerData)
        
        if (response.code === 200) {
          this.$message.success('注册成功，请登录')
          this.showRegister = false
          this.$refs.registerForm.resetFields()
        } else {
          this.$message.error(response.message || '注册失败')
        }
      } catch (error) {
        console.error('注册错误:', error)
        this.$message.error(error.response?.data?.message || '注册失败')
      } finally {
        this.registerLoading = false
      }
    }
  }
}
</script>