<template>
  <div class="quotation-form">
    <div class="page-header">
      <h2>{{ isEdit ? '编辑报价' : '新增报价' }}</h2>
    </div>
    
    <el-card>
      <el-form 
        :model="form" 
        :rules="rules" 
        ref="quotationForm" 
        label-width="120px"
        style="max-width: 800px;">
        
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="客户" prop="customerId" required>
              <el-select 
                v-model="form.customerId" 
                placeholder="请选择客户"
                style="width: 100%;"
                filterable
                :loading="customerLoading"
                @change="handleCustomerChange">
                <el-option
                  v-for="customer in customerList"
                  :key="customer.id"
                  :label="`${customer.customerName} (${customer.companyName})`"
                  :value="customer.id">
                  <span>{{ customer.customerName }}</span>
                  <span style="float: right; color: #8492a6; font-size: 13px">{{ customer.companyName }}</span>
                </el-option>
              </el-select>
            </el-form-item>
          </el-col>
          
          <el-col :span="12">
            <el-form-item label="联系人" prop="contactId">
              <el-select 
                v-model="form.contactId" 
                placeholder="请选择联系人"
                style="width: 100%;"
                filterable
                :loading="contactLoading"
                :disabled="!form.customerId">
                <el-option
                  v-for="contact in contactList"
                  :key="contact.id"
                  :label="`${contact.contactName} (${contact.phone})`"
                  :value="contact.id">
                  <span>{{ contact.contactName }}</span>
                  <span style="float: right; color: #8492a6; font-size: 13px">{{ contact.phone }}</span>
                </el-option>
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="报价日期" prop="quotationDate" required>
              <el-date-picker
                v-model="form.quotationDate"
                type="date"
                placeholder="选择报价日期"
                style="width: 100%;"
                value-format="yyyy-MM-dd">
              </el-date-picker>
            </el-form-item>
          </el-col>
          
          <el-col :span="12">
            <el-form-item label="有效期" prop="validUntil" required>
              <el-date-picker
                v-model="form.validUntil"
                type="date"
                placeholder="选择有效期"
                style="width: 100%;"
                value-format="yyyy-MM-dd">
              </el-date-picker>
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="折扣率" prop="discountRate">
              <el-input-number 
                v-model="form.discountRate" 
                :min="0" 
                :max="100"
                :precision="2"
                style="width: 200px;"
                placeholder="请输入折扣率">
              </el-input-number>
              <span style="margin-left: 10px; color: #999;">%</span>
            </el-form-item>
          </el-col>
          
          <el-col :span="12">
            <el-form-item label="付款条件" prop="paymentTerms">
              <el-input 
                v-model="form.paymentTerms" 
                placeholder="请输入付款条件"
                style="width: 100%;">
              </el-input>
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-form-item label="交货条件" prop="deliveryTerms">
          <el-input 
            v-model="form.deliveryTerms" 
            placeholder="请输入交货条件"
            style="width: 100%;">
          </el-input>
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
  name: 'QuotationForm',
  data() {
    return {
      isEdit: false,
      quotationId: null,
      submitLoading: false,
      customerLoading: false,
      contactLoading: false,
      customerList: [],
      contactList: [],
      form: {
        customerId: null,
        contactId: null,
        quotationDate: null,
        validUntil: null,
        discountRate: 0,
        paymentTerms: '月结30天',
        deliveryTerms: 'FOB',
        remarks: ''
      },
      rules: {
        customerId: [
          { required: true, message: '请选择客户', trigger: 'change' }
        ],
        quotationDate: [
          { required: true, message: '请选择报价日期', trigger: 'change' }
        ],
        validUntil: [
          { required: true, message: '请选择有效期', trigger: 'change' }
        ]
      }
    }
  },
  created() {
    this.checkMode()
    this.loadCustomers()
    if (this.isEdit) {
      this.loadQuotation()
    }
  },
  methods: {
    checkMode() {
      // 检查是否为编辑模式
      const path = this.$route.path
      if (path.includes('/edit/')) {
        this.isEdit = true
        this.quotationId = this.$route.params.id
      }
    },
    
    async loadCustomers() {
      this.customerLoading = true
      try {
        const response = await this.$http.get('/api/customers', {
          params: {
            pageSize: 1000, // 获取所有客户
            status: 1 // 只获取启用状态的客户
          }
        })
        
        if (response.code === 200) {
          this.customerList = response.data.records || response.data
        }
      } catch (error) {
        console.error('加载客户列表失败:', error)
        this.$message.error('加载客户列表失败')
      } finally {
        this.customerLoading = false
      }
    },
    
    async loadContacts(customerId) {
      if (!customerId) {
        this.contactList = []
        return
      }
      
      this.contactLoading = true
      try {
        const response = await this.$http.get(`/api/contacts/customer/${customerId}`)
        
        if (response.code === 200) {
          this.contactList = response.data
        }
      } catch (error) {
        console.error('加载联系人列表失败:', error)
        this.$message.error('加载联系人列表失败')
      } finally {
        this.contactLoading = false
      }
    },
    
    async loadQuotation() {
      try {
        const response = await this.$http.get(`/api/quotations/${this.quotationId}`)
        
        if (response.code === 200) {
          const quotation = response.data
          this.form = {
            customerId: quotation.customerId,
            contactId: quotation.contactId,
            quotationDate: quotation.quotationDate,
            validUntil: quotation.validUntil,
            discountRate: quotation.discountRate || 0,
            paymentTerms: quotation.paymentTerms || '月结30天',
            deliveryTerms: quotation.deliveryTerms || 'FOB',
            remarks: quotation.remarks || ''
          }
          
          // 加载联系人列表
          if (quotation.customerId) {
            await this.loadContacts(quotation.customerId)
          }
        }
      } catch (error) {
        console.error('加载报价信息失败:', error)
        this.$message.error('加载报价信息失败')
      }
    },
    
    handleCustomerChange(customerId) {
      this.form.contactId = null
      this.loadContacts(customerId)
    },
    
    async handleSubmit() {
      try {
        await this.$refs.quotationForm.validate()
        
        this.submitLoading = true
        
        let response
        if (this.isEdit) {
          // 编辑模式
          response = await this.$http.put(`/api/quotations/${this.quotationId}`, this.form)
        } else {
          // 新增模式
          response = await this.$http.post('/api/quotations', this.form)
        }
        
        if (response.code === 200) {
          this.$message.success(this.isEdit ? '更新成功' : '创建成功')
          this.$router.push('/quotations')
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
      this.$router.push('/quotations')
    }
  }
}
</script>

<style scoped>
.quotation-form {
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