<template>
  <div class="product-form">
    <div class="page-header">
      <h2>{{ isEdit ? '编辑产品' : '新增产品' }}</h2>
      <el-button @click="handleBack">返回</el-button>
    </div>
    
    <el-card>
      <el-form
        ref="productForm"
        :model="productForm"
        :rules="rules"
        label-width="120px"
        style="max-width: 600px;">
        
        <el-form-item label="产品编码" prop="productCode">
          <el-input v-model="productForm.productCode" placeholder="请输入产品编码"></el-input>
        </el-form-item>
        
        <el-form-item label="产品名称" prop="productName">
          <el-input v-model="productForm.productName" placeholder="请输入产品名称"></el-input>
        </el-form-item>
        
        <el-form-item label="产品描述" prop="description">
          <el-input
            type="textarea"
            v-model="productForm.description"
            placeholder="请输入产品描述"
            :rows="3">
          </el-input>
        </el-form-item>
        
        <el-form-item label="单位" prop="unit">
          <el-input v-model="productForm.unit" placeholder="请输入单位"></el-input>
        </el-form-item>
        
        <el-form-item label="单价" prop="price">
          <el-input-number
            v-model="productForm.price"
            :precision="2"
            :step="0.01"
            :min="0"
            placeholder="请输入单价">
          </el-input-number>
        </el-form-item>
        
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="productForm.status">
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
  name: 'ProductForm',
  data() {
    return {
      isEdit: false,
      loading: false,
      productForm: {
        productCode: '',
        productName: '',
        description: '',
        unit: '',
        price: 0,
        status: 1
      },
      rules: {
        productName: [
          { required: true, message: '请输入产品名称', trigger: 'blur' }
        ],
        unit: [
          { required: true, message: '请输入单位', trigger: 'blur' }
        ],
        price: [
          { required: true, message: '请输入单价', trigger: 'blur' }
        ]
      }
    }
  },
  created() {
    this.isEdit = this.$route.name === 'ProductEdit'
    if (this.isEdit) {
      this.loadProduct()
    }
  },
  methods: {
    async loadProduct() {
      try {
        const id = this.$route.params.id
        const response = await this.$http.get(`/api/products/${id}`)
        if (response.code === 200) {
          this.productForm = { ...response.data }
        }
      } catch (error) {
        console.error('加载产品信息失败:', error)
        this.$message.error('加载产品信息失败')
      }
    },
    
    async handleSubmit() {
      try {
        await this.$refs.productForm.validate()
        
        this.loading = true
        const url = this.isEdit ? `/api/products/${this.productForm.id}` : '/api/products'
        const method = this.isEdit ? 'put' : 'post'
        
        const response = await this.$http[method](url, this.productForm)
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
      this.$router.push('/products')
    }
  }
}
</script>

<style scoped>
.product-form {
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