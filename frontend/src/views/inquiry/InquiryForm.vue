<template>
  <div class="inquiry-form">
    <div class="page-header">
      <h2>{{ isEdit ? '编辑询价' : '新增询价' }}</h2>
    </div>
    
    <el-card>
      <el-form 
        :model="form" 
        :rules="rules" 
        ref="inquiryForm" 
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
            <el-form-item label="询价日期" prop="inquiryDate" required>
              <el-date-picker
                v-model="form.inquiryDate"
                type="date"
                placeholder="选择询价日期"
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
        
        <el-form-item label="询价内容" prop="remarks">
          <el-input 
            v-model="form.remarks" 
            type="textarea" 
            :rows="4"
            placeholder="请详细描述询价内容，包括产品规格、数量、技术要求等">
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
  name: 'InquiryForm',
  data() {
    return {
      isEdit: false,
      inquiryId: null,
      submitLoading: false,
      customerLoading: false,
      contactLoading: false,
      customerList: [],
      contactList: [],
      form: {
        customerId: null,
        contactId: null,
        inquiryDate: null,
        validUntil: null,
        remarks: ''
      },
      rules: {
        customerId: [
          { required: true, message: '请选择客户', trigger: 'change' }
        ],
        inquiryDate: [
          { required: true, message: '请选择询价日期', trigger: 'change' }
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
      this.loadInquiry()
    }
  },
  methods: {
    checkMode() {
      // 检查是否为编辑模式
      const path = this.$route.path
      if (path.includes('/edit/')) {
        this.isEdit = true
        this.inquiryId = this.$route.params.id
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
    
    async loadInquiry() {
      try {
        const response = await this.$http.get(`/api/inquiries/${this.inquiryId}`)
        
        if (response.code === 200) {
          const inquiry = response.data
          this.form = {
            customerId: inquiry.customerId,
            contactId: inquiry.contactId,
            inquiryDate: inquiry.inquiryDate,
            validUntil: inquiry.validUntil,
            remarks: inquiry.remarks || ''
          }
          
          // 加载联系人列表
          if (inquiry.customerId) {
            await this.loadContacts(inquiry.customerId)
          }
        }
      } catch (error) {
        console.error('加载询价信息失败:', error)
        this.$message.error('加载询价信息失败')
      }
    },
    
    handleCustomerChange(customerId) {
      this.form.contactId = null
      this.loadContacts(customerId)
    },
    
    async handleSubmit() {
      try {
        await this.$refs.inquiryForm.validate()
        
        this.submitLoading = true
        
        let response
        if (this.isEdit) {
          // 编辑模式
          response = await this.$http.put(`/api/inquiries/${this.inquiryId}`, this.form)
        } else {
          // 新增模式
          response = await this.$http.post('/api/inquiries', this.form)
        }
        
        if (response.code === 200) {
          this.$message.success(this.isEdit ? '更新成功' : '创建成功')
          this.$router.push('/inquiries')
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
      this.$router.push('/inquiries')
    }
  }
}
</script>

<style scoped>
.inquiry-form {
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