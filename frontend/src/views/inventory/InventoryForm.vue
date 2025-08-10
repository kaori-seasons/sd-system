<template>
  <div class="inventory-form">
    <div class="page-header">
      <h2>{{ isEdit ? '编辑库存' : '新增库存' }}</h2>
    </div>
    
    <el-card>
      <el-form 
        :model="form" 
        :rules="rules" 
        ref="inventoryForm" 
        label-width="120px"
        style="max-width: 600px;">
        
        <el-form-item label="产品" prop="productId" required>
          <el-select 
            v-model="form.productId" 
            placeholder="请选择产品"
            style="width: 100%;"
            filterable
            :loading="productLoading"
            @change="handleProductChange">
            <el-option
              v-for="product in productList"
              :key="product.id"
              :label="`${product.productName} (${product.productCode})`"
              :value="product.id">
              <span>{{ product.productName }}</span>
              <span style="float: right; color: #8492a6; font-size: 13px">{{ product.productCode }}</span>
            </el-option>
          </el-select>
        </el-form-item>
        
        <el-form-item label="库存数量" prop="quantity" required>
          <el-input-number 
            v-model="form.quantity" 
            :min="0" 
            :precision="0"
            style="width: 200px;"
            placeholder="请输入库存数量">
          </el-input-number>
          <span style="margin-left: 10px; color: #999;" v-if="selectedProduct">
            {{ selectedProduct.unit }}
          </span>
        </el-form-item>
        
        <el-form-item label="备注">
          <el-input 
            v-model="form.remarks" 
            type="textarea" 
            :rows="3"
            placeholder="请输入备注信息">
          </el-input>
        </el-form-item>
        
        <el-form-item>
          <el-button type="primary" @click="handleSubmit" :loading="submitLoading">
            {{ isEdit ? '更新' : '创建' }}
          </el-button>
          <el-button @click="handleCancel">取消</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script>
export default {
  name: 'InventoryForm',
  data() {
    return {
      isEdit: false,
      inventoryId: null,
      submitLoading: false,
      productLoading: false,
      productList: [],
      selectedProduct: null,
      form: {
        productId: null,
        quantity: 0,
        remarks: ''
      },
      rules: {
        productId: [
          { required: true, message: '请选择产品', trigger: 'change' }
        ],
        quantity: [
          { required: true, message: '请输入库存数量', trigger: 'blur' },
          { type: 'number', min: 0, message: '库存数量不能小于0', trigger: 'blur' }
        ]
      }
    }
  },
  created() {
    this.checkMode()
    this.loadProducts()
    if (this.isEdit) {
      this.loadInventory()
    }
  },
  methods: {
    checkMode() {
      // 检查是否为编辑模式
      const path = this.$route.path
      if (path.includes('/edit/')) {
        this.isEdit = true
        this.inventoryId = this.$route.params.id
      }
    },
    
    async loadProducts() {
      this.productLoading = true
      try {
        const response = await this.$http.get('/api/products', {
          params: {
            pageSize: 1000, // 获取所有产品
            status: 1 // 只获取启用状态的产品
          }
        })
        
        if (response.code === 200) {
          this.productList = response.data.records || response.data
        }
      } catch (error) {
        console.error('加载产品列表失败:', error)
        this.$message.error('加载产品列表失败')
      } finally {
        this.productLoading = false
      }
    },
    
    async loadInventory() {
      try {
        const response = await this.$http.get(`/api/inventory/${this.inventoryId}`)
        
        if (response.code === 200) {
          const inventory = response.data
          this.form = {
            productId: inventory.productId,
            quantity: inventory.quantity,
            remarks: inventory.remarks || ''
          }
          this.handleProductChange(inventory.productId)
        }
      } catch (error) {
        console.error('加载库存信息失败:', error)
        this.$message.error('加载库存信息失败')
      }
    },
    
    handleProductChange(productId) {
      this.selectedProduct = this.productList.find(p => p.id === productId)
    },
    
    async handleSubmit() {
      try {
        await this.$refs.inventoryForm.validate()
        
        this.submitLoading = true
        
        let response
        if (this.isEdit) {
          // 编辑模式
          response = await this.$http.put(`/api/inventory/${this.inventoryId}`, this.form)
        } else {
          // 新增模式
          response = await this.$http.post('/api/inventory', this.form)
        }
        
        if (response.code === 200) {
          this.$message.success(this.isEdit ? '更新成功' : '创建成功')
          this.$router.push('/inventory')
        } else {
          this.$message.error(response.message || '操作失败')
        }
      } catch (error) {
        if (error !== false) { // 表单验证失败不显示错误
          console.error('提交失败:', error)
          this.$message.error('操作失败')
        }
      } finally {
        this.submitLoading = false
      }
    },
    
    handleCancel() {
      this.$router.push('/inventory')
    }
  }
}
</script>

<style scoped>
.inventory-form {
  padding: 20px;
}

.page-header {
  margin-bottom: 20px;
}

.page-header h2 {
  margin: 0;
  color: #303133;
}
</style> 