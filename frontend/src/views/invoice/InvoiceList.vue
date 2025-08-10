<template>
  <div class="invoice-list">
    <div class="page-header">
      <h2>发票管理</h2>
      <el-button type="primary" @click="showCreateDialog">新增发票</el-button>
    </div>

    <!-- 搜索栏 -->
    <div class="search-bar">
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="关键词">
          <el-input v-model="searchForm.keyword" placeholder="发票编号/客户名称/备注" clearable></el-input>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="选择状态" clearable>
            <el-option label="草稿" :value="0"></el-option>
            <el-option label="已开具" :value="1"></el-option>
            <el-option label="已发送" :value="2"></el-option>
            <el-option label="已付款" :value="3"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="search">搜索</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <!-- 发票列表 -->
    <el-table :data="invoiceList" v-loading="loading" border>
      <el-table-column prop="invoiceCode" label="发票编号" width="150"></el-table-column>
      <el-table-column label="客户名称" width="150">
        <template slot-scope="scope">
          {{ scope.row.customer?.customerName || scope.row.customerName }}
        </template>
      </el-table-column>
      <el-table-column label="发货单号" width="150">
        <template slot-scope="scope">
          {{ scope.row.delivery?.deliveryCode || '无' }}
        </template>
      </el-table-column>
      <el-table-column prop="invoiceDate" label="发票日期" width="120"></el-table-column>
      <el-table-column prop="totalAmount" label="金额" width="100">
        <template slot-scope="scope">
          ¥{{ scope.row.totalAmount }}
        </template>
      </el-table-column>
      <el-table-column prop="taxAmount" label="税额" width="100">
        <template slot-scope="scope">
          ¥{{ scope.row.taxAmount }}
        </template>
      </el-table-column>
      <el-table-column prop="totalWithTax" label="含税金额" width="120">
        <template slot-scope="scope">
          ¥{{ scope.row.totalWithTax }}
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="100">
        <template slot-scope="scope">
          <el-tag :type="getStatusType(scope.row.status)">
            {{ getStatusText(scope.row.status) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="imageUrl" label="发票图片" width="120">
        <template slot-scope="scope">
          <el-image 
            v-if="scope.row.imageUrl" 
            :src="getImageUrl(scope.row.imageUrl)" 
            style="width: 50px; height: 50px"
            :preview-src-list="[getImageUrl(scope.row.imageUrl)]">
          </el-image>
          <span v-else>无图片</span>
        </template>
      </el-table-column>
      <el-table-column prop="remarks" label="备注" show-overflow-tooltip></el-table-column>
      <el-table-column prop="createdTime" label="创建时间" width="160"></el-table-column>
      <el-table-column label="操作" width="250" fixed="right">
        <template slot-scope="scope">
          <el-button size="mini" @click="showEditDialog(scope.row)">编辑</el-button>
          <el-button size="mini" type="success" @click="uploadImage(scope.row)" v-if="!scope.row.imageUrl">上传图片</el-button>
          <el-button size="mini" type="warning" @click="issueInvoice(scope.row)" v-if="scope.row.status === 0">开具</el-button>
          <el-button size="mini" type="info" @click="sendInvoice(scope.row)" v-if="scope.row.status === 1">发送</el-button>
          <el-button size="mini" type="primary" @click="createPayment(scope.row)" v-if="scope.row.status === 2">创建付款</el-button>
          <el-button size="mini" type="danger" @click="deleteInvoice(scope.row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 分页 -->
    <div class="pagination">
      <el-pagination
        @current-change="handleCurrentChange"
        @size-change="handleSizeChange"
        :current-page="currentPage"
        :page-sizes="[10, 20, 50, 100]"
        :page-size="pageSize"
        layout="total, sizes, prev, pager, next, jumper"
        :total="total">
      </el-pagination>
    </div>

    <!-- 新增/编辑对话框 -->
    <el-dialog :title="dialogTitle" :visible.sync="dialogVisible" width="800px">
      <el-form :model="invoiceForm" :rules="rules" ref="invoiceForm" label-width="100px">
        <el-form-item label="发票编号" prop="invoiceCode">
          <el-input v-model="invoiceForm.invoiceCode" placeholder="请输入发票编号"></el-input>
        </el-form-item>
        <el-form-item label="发货单" prop="deliveryId">
          <el-select v-model="invoiceForm.deliveryId" placeholder="选择发货单" filterable @change="loadDeliveryDetails">
            <el-option
              v-for="delivery in deliveryList"
              :key="delivery.id"
              :label="`${delivery.deliveryCode} - ${delivery.customer?.name}`"
              :value="delivery.id">
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="客户" prop="customerId">
          <el-select v-model="invoiceForm.customerId" placeholder="选择客户" filterable @change="handleCustomerChange">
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
        <el-form-item label="发票日期" prop="invoiceDate">
          <el-date-picker
            v-model="invoiceForm.invoiceDate"
            type="date"
            placeholder="选择发票日期"
            value-format="yyyy-MM-dd">
          </el-date-picker>
        </el-form-item>
        <el-form-item label="到期日期" prop="dueDate">
          <el-date-picker
            v-model="invoiceForm.dueDate"
            type="date"
            placeholder="选择到期日期"
            value-format="yyyy-MM-dd">
          </el-date-picker>
        </el-form-item>
        <el-form-item label="总金额" prop="totalAmount">
          <el-input-number v-model="invoiceForm.totalAmount" :precision="2" :step="0.01" :min="0" @change="calculateTax"></el-input-number>
        </el-form-item>
        <el-form-item label="税率" prop="taxRate">
          <el-input-number v-model="invoiceForm.taxRate" :precision="2" :step="0.01" :min="0" :max="1" @change="calculateTax"></el-input-number>
        </el-form-item>
        <el-form-item label="税额">
          <span style="font-size: 16px; color: #409EFF;">¥{{ invoiceForm.taxAmount }}</span>
        </el-form-item>
        <el-form-item label="含税金额">
          <span style="font-size: 18px; font-weight: bold; color: #409EFF;">¥{{ invoiceForm.totalWithTax }}</span>
        </el-form-item>
        <el-form-item label="备注" prop="remarks">
          <el-input type="textarea" v-model="invoiceForm.remarks" placeholder="请输入备注"></el-input>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="closeDialog">取消</el-button>
        <el-button type="primary" @click="saveInvoice" :loading="saveLoading">保存</el-button>
      </div>
    </el-dialog>

    <!-- 图片上传对话框 -->
    <el-dialog title="上传发票图片" :visible.sync="uploadDialogVisible" width="500px">
      <ImageUpload 
        v-if="currentInvoice"
        :invoice-id="currentInvoice.id"
        v-model="currentInvoice.imageUrl"
        @upload-success="handleUploadSuccess"
        @upload-error="handleUploadError"
        @image-deleted="handleImageDeleted">
      </ImageUpload>
      <div slot="footer" class="dialog-footer">
        <el-button @click="uploadDialogVisible = false">关闭</el-button>
      </div>
    </el-dialog>

    <!-- 创建付款对话框 -->
    <el-dialog title="创建付款" :visible.sync="paymentDialogVisible" width="600px">
      <el-form :model="paymentForm" :rules="paymentRules" ref="paymentForm" label-width="100px">
        <el-form-item label="付款编号" prop="paymentCode">
          <el-input v-model="paymentForm.paymentCode" placeholder="请输入付款编号"></el-input>
        </el-form-item>
        <el-form-item label="发票" prop="invoiceId">
          <el-input v-model="paymentForm.invoiceCode" placeholder="发票编号" disabled></el-input>
        </el-form-item>
        <el-form-item label="客户" prop="customerId">
          <el-input v-model="paymentForm.customerName" placeholder="客户名称" disabled></el-input>
        </el-form-item>
        <el-form-item label="付款金额" prop="amount">
          <el-input-number v-model="paymentForm.amount" :precision="2" :step="0.01" :min="0"></el-input-number>
        </el-form-item>
        <el-form-item label="支付方式" prop="paymentMethod">
          <el-select v-model="paymentForm.paymentMethod" placeholder="选择支付方式">
            <el-option label="微信支付" value="WECHAT"></el-option>
            <el-option label="支付宝" value="ALIPAY"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="备注" prop="remarks">
          <el-input type="textarea" v-model="paymentForm.remarks" placeholder="请输入备注"></el-input>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="paymentDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="savePayment" :loading="paymentLoading">创建付款</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import ImageUpload from '@/components/ImageUpload.vue'

export default {
  name: 'InvoiceList',
  components: {
    ImageUpload
  },
  data() {
    return {
      loading: false,
      saveLoading: false,
      paymentLoading: false,
      dialogVisible: false,
      uploadDialogVisible: false,
      paymentDialogVisible: false,
      isEdit: false,
      currentPage: 1,
      pageSize: 10,
      total: 0,
      invoiceList: [],
      customerList: [],
      deliveryList: [],
      currentInvoice: null,
      searchForm: {
        keyword: '',
        status: null
      },
      invoiceForm: {
        invoiceCode: '',
        deliveryId: null,
        customerId: null,
        customerName: '',
        invoiceDate: '',
        dueDate: '',
        totalAmount: 0,
        taxRate: 0.13,
        taxAmount: 0,
        totalWithTax: 0,
        remarks: ''
      },
      paymentForm: {
        paymentCode: '',
        invoiceId: null,
        invoiceCode: '',
        customerId: null,
        customerName: '',
        amount: 0,
        paymentMethod: '',
        remarks: ''
      },
      rules: {
        invoiceCode: [
          { required: true, message: '请输入发票编号', trigger: 'blur' }
        ],
        customerId: [
          { required: true, message: '请选择客户', trigger: 'change' }
        ],
        invoiceDate: [
          { required: true, message: '请选择发票日期', trigger: 'change' }
        ],
        totalAmount: [
          { required: true, message: '请输入总金额', trigger: 'blur' }
        ]
      },
      paymentRules: {
        paymentCode: [
          { required: true, message: '请输入付款编号', trigger: 'blur' }
        ],
        amount: [
          { required: true, message: '请输入付款金额', trigger: 'blur' }
        ],
        paymentMethod: [
          { required: true, message: '请选择支付方式', trigger: 'change' }
        ]
      }
    }
  },
  computed: {
    dialogTitle() {
      return this.isEdit ? '编辑发票' : '新增发票'
    }
  },
  mounted() {
    this.loadInvoiceList()
    this.loadCustomerList()
    this.loadDeliveryList()
  },
  methods: {
    async loadInvoiceList() {
      this.loading = true
      try {
        const response = await this.$http.get('/api/invoices', {
          params: {
            pageNum: this.currentPage,
            pageSize: this.pageSize,
            keyword: this.searchForm.keyword,
            status: this.searchForm.status
          }
        })
        if (response.code === 200) {
          this.invoiceList = response.data.records
          this.total = response.data.total
        }
      } catch (error) {
        this.$message.error('加载发票列表失败')
      } finally {
        this.loading = false
      }
    },
    async loadCustomerList() {
      try {
        const response = await this.$http.get('/api/customers', {
          params: { pageSize: 1000 }
        })
        if (response.code === 200) {
          this.customerList = response.data.records
        }
      } catch (error) {
        this.$message.error('加载客户列表失败')
      }
    },
    async loadDeliveryList() {
      try {
        const response = await this.$http.get('/api/deliveries', {
          params: { pageSize: 1000, status: 2 } // 只加载已发货的发货单
        })
        if (response.code === 200) {
          this.deliveryList = response.data.records
        }
      } catch (error) {
        this.$message.error('加载发货单列表失败')
      }
    },
    async loadDeliveryDetails(deliveryId) {
      if (!deliveryId) return
      
      try {
        const response = await this.$http.get(`/api/deliveries/${deliveryId}`)
        if (response.code === 200) {
          const delivery = response.data
          this.invoiceForm.customerId = delivery.customerId
          this.invoiceForm.customerName = delivery.customer?.customerName
          this.invoiceForm.totalAmount = delivery.totalAmount || 0
          this.calculateTax()
        }
      } catch (error) {
        this.$message.error('加载发货单详情失败')
      }
    },
    calculateTax() {
      if (this.invoiceForm.totalAmount && this.invoiceForm.taxRate) {
        this.invoiceForm.taxAmount = this.invoiceForm.totalAmount * this.invoiceForm.taxRate
        this.invoiceForm.totalWithTax = this.invoiceForm.totalAmount + this.invoiceForm.taxAmount
      }
    },
    handleCustomerChange(customerId) {
      const customer = this.customerList.find(c => c.id === customerId)
      if (customer) {
        this.invoiceForm.customerName = customer.customerName
      }
    },
    search() {
      this.currentPage = 1
      this.loadInvoiceList()
    },
    resetSearch() {
      this.searchForm = {
        keyword: '',
        status: null
      }
      this.search()
    },
    handleCurrentChange(page) {
      this.currentPage = page
      this.loadInvoiceList()
    },
    handleSizeChange(size) {
      this.pageSize = size
      this.currentPage = 1
      this.loadInvoiceList()
    },
    showCreateDialog() {
      this.isEdit = false
      this.invoiceForm = {
        invoiceCode: '',
        deliveryId: null,
        customerId: null,
        customerName: '',
        invoiceDate: '',
        dueDate: '',
        totalAmount: 0,
        taxRate: 0.13,
        taxAmount: 0,
        totalWithTax: 0,
        remarks: ''
      }
      this.dialogVisible = true
    },
    showEditDialog(row) {
      this.isEdit = true
      this.invoiceForm = { 
        id: row.id,
        invoiceCode: row.invoiceCode,
        deliveryId: row.deliveryId,
        customerId: row.customerId,
        customerName: row.customerName,
        invoiceDate: row.invoiceDate,
        dueDate: row.dueDate,
        totalAmount: row.totalAmount,
        taxRate: row.taxRate,
        taxAmount: row.taxAmount,
        totalWithTax: row.totalWithTax,
        finalAmount: row.finalAmount,
        status: row.status,
        remarks: row.remarks,
        imageUrl: row.imageUrl
      }
      this.dialogVisible = true
    },
    closeDialog() {
      this.dialogVisible = false
      this.$refs.invoiceForm.resetFields()
    },
    async saveInvoice() {
      this.$refs.invoiceForm.validate(async (valid) => {
        if (valid) {
          this.saveLoading = true
          try {
            const url = this.isEdit ? `/api/invoices/${this.invoiceForm.id}` : '/api/invoices'
            const method = this.isEdit ? 'put' : 'post'
            const response = await this.$http[method](url, this.invoiceForm)
            console.log('保存发票响应:', response)
            if (response.code === 200) {
              this.$message.success(this.isEdit ? '更新成功' : '创建成功')
              // 关闭对话框
              this.closeDialog()
              // 重新加载发票列表
              await this.loadInvoiceList()
            } else {
              this.$message.error(response.message || '保存失败')
            }
          } catch (error) {
            console.error('保存发票错误:', error)
            this.$message.error('保存失败')
          } finally {
            this.saveLoading = false
          }
        }
      })
    },
    async deleteInvoice(row) {
      this.$confirm('确定要删除这个发票吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(async () => {
        try {
          const response = await this.$http.delete(`/api/invoices/${row.id}`)
          if (response.code === 200) {
            this.$message.success('删除成功')
            this.loadInvoiceList()
          }
        } catch (error) {
          this.$message.error('删除失败')
        }
      })
    },
    uploadImage(row) {
      this.currentInvoice = { ...row }
      this.uploadDialogVisible = true
    },
    handleUploadSuccess(imageUrl) {
      // 图片上传成功后更新列表
      this.$message.success('图片上传成功')
      this.loadInvoiceList()
    },
    handleUploadError(error) {
      console.error('图片上传失败:', error)
    },
    handleImageDeleted() {
      // 图片删除后更新列表
      this.loadInvoiceList()
    },
    getImageUrl(imageUrl) {
      if (!imageUrl) return ''
      // 如果是完整URL，直接返回
      if (imageUrl.startsWith('http')) {
        return imageUrl
      }
      // 如果是相对路径，添加服务器地址
      return `http://localhost:8080${imageUrl}`
    },
    async issueInvoice(row) {
      try {
        const response = await this.$http.post(`/api/invoices/${row.id}/issue`)
        if (response.code === 200) {
          this.$message.success('发票开具成功')
          this.loadInvoiceList()
        }
      } catch (error) {
        this.$message.error('发票开具失败')
      }
    },
    async sendInvoice(row) {
      try {
        const response = await this.$http.post(`/api/invoices/${row.id}/send`)
        if (response.code === 200) {
          this.$message.success('发票发送成功')
          this.loadInvoiceList()
        }
      } catch (error) {
        this.$message.error('发票发送失败')
      }
    },
    createPayment(row) {
      this.paymentForm = {
        paymentCode: 'PAY-' + Date.now(),
        invoiceId: row.id,
        invoiceCode: row.invoiceCode,
        customerId: row.customerId,
        customerName: row.customer?.name,
        amount: row.totalWithTax,
        paymentMethod: '',
        remarks: ''
      }
      this.paymentDialogVisible = true
    },
    async savePayment() {
      this.$refs.paymentForm.validate(async (valid) => {
        if (valid) {
          this.paymentLoading = true
          try {
            const response = await this.$http.post('/api/payments', this.paymentForm)
            if (response.code === 200) {
              this.$message.success('付款创建成功')
              this.paymentDialogVisible = false
              this.loadInvoiceList()
            }
          } catch (error) {
            this.$message.error('付款创建失败')
          } finally {
            this.paymentLoading = false
          }
        }
      })
    },
    getStatusType(status) {
      const types = {
        0: 'info',
        1: 'warning',
        2: 'success',
        3: 'primary'
      }
      return types[status] || 'info'
    },
    getStatusText(status) {
      const texts = {
        0: '草稿',
        1: '已开具',
        2: '已发送',
        3: '已付款'
      }
      return texts[status] || '未知'
    }
  }
}
</script>

<style scoped>
.invoice-list {
  padding: 20px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.search-bar {
  margin-bottom: 20px;
  padding: 20px;
  background: #f5f5f5;
  border-radius: 4px;
}

.pagination {
  margin-top: 20px;
  text-align: right;
}

.upload-demo {
  text-align: center;
}
</style> 