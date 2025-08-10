<template>
  <div class="customer-form">
    <div class="page-header">
      <h2>{{ isEdit ? '编辑客户' : '新增客户' }}</h2>
      <el-button @click="handleBack">返回</el-button>
    </div>
    
    <el-card>
      <el-form
        ref="customerForm"
        :model="customerForm"
        :rules="rules"
        label-width="120px"
        style="max-width: 600px;">
        
        <el-form-item label="客户编码" prop="customerCode">
          <el-input v-model="customerForm.customerCode" placeholder="请输入客户编码"></el-input>
        </el-form-item>
        
        <el-form-item label="客户名称" prop="customerName">
          <el-input v-model="customerForm.customerName" placeholder="请输入客户名称"></el-input>
        </el-form-item>
        
        <el-form-item label="公司名称" prop="companyName">
          <el-input v-model="customerForm.companyName" placeholder="请输入公司名称"></el-input>
        </el-form-item>
        
        <el-form-item label="地址" prop="address">
          <el-input
            type="textarea"
            v-model="customerForm.address"
            placeholder="请输入地址"
            :rows="3">
          </el-input>
        </el-form-item>
        
        <el-form-item label="电话" prop="phone">
          <el-input v-model="customerForm.phone" placeholder="请输入电话"></el-input>
        </el-form-item>
        
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="customerForm.email" placeholder="请输入邮箱"></el-input>
        </el-form-item>
        
        <el-form-item label="税号" prop="taxNumber">
          <el-input v-model="customerForm.taxNumber" placeholder="请输入税号"></el-input>
        </el-form-item>
        
        <el-form-item label="银行账户" prop="bankAccount">
          <el-input v-model="customerForm.bankAccount" placeholder="请输入银行账户"></el-input>
        </el-form-item>
        
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="customerForm.status">
            <el-radio :label="1">正常</el-radio>
            <el-radio :label="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
        
        <el-form-item>
          <el-button type="primary" @click="handleSubmit" :loading="loading">
            {{ isEdit ? '更新' : '创建' }}
          </el-button>
          <el-button @click="handleBack">取消</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script>
export default {
  name: 'CustomerForm',
  data() {
    return {
      isEdit: false,
      loading: false,
      customerForm: {
        customerCode: '',
        customerName: '',
        companyName: '',
        address: '',
        phone: '',
        email: '',
        taxNumber: '',
        bankAccount: '',
        status: 1
      },
      rules: {
        customerName: [
          { required: true, message: '请输入客户名称', trigger: 'blur' }
        ],
        phone: [
          { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号码', trigger: 'blur' }
        ],
        email: [
          { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
        ]
      }
    }
  },
  created() {
    this.isEdit = this.$route.name === 'CustomerEdit'
    if (this.isEdit) {
      this.loadCustomer()
    }
  },
  methods: {
    async loadCustomer() {
      try {
        const id = this.$route.params.id
        const response = await this.$http.get(`/api/customers/${id}`)
        if (response.code === 200) {
          this.customerForm = { ...response.data }
        }
      } catch (error) {
        console.error('加载客户信息失败:', error)
        this.$message.error('加载客户信息失败')
      }
    },
    
    async handleSubmit() {
      try {
        await this.$refs.customerForm.validate()
        
        this.loading = true
        const url = this.isEdit ? `/api/customers/${this.customerForm.id}` : '/api/customers'
        const method = this.isEdit ? 'put' : 'post'
        
        const response = await this.$http[method](url, this.customerForm)
        if (response.code === 200) {
          this.$message.success(this.isEdit ? '更新成功' : '创建成功')
          this.handleBack()
        }
      } catch (error) {
        console.error('提交失败:', error)
      } finally {
        this.loading = false
      }
    },
    
    handleBack() {
      this.$router.push('/customers')
    }
  }
}
</script>

<style scoped>
.customer-form {
  padding: 20px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.page-header h2 {
  margin: 0;
  color: #303133;
}
</style> 