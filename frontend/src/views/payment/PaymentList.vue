<template>
  <div class="payment-list">
    <div class="page-header">
      <h2>付款管理</h2>
      <el-button type="primary" @click="showCreateDialog">创建支付订单</el-button>
    </div>

    <!-- 搜索栏 -->
    <div class="search-bar">
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="关键词">
          <el-input v-model="searchForm.keyword" placeholder="付款编号/客户名称/备注" clearable></el-input>
        </el-form-item>
        <el-form-item label="支付状态">
          <el-select v-model="searchForm.paymentStatus" placeholder="选择状态" clearable>
            <el-option label="待支付" value="PENDING"></el-option>
            <el-option label="支付成功" value="SUCCESS"></el-option>
            <el-option label="支付失败" value="FAILED"></el-option>
            <el-option label="已退款" value="REFUNDED"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="支付方式">
          <el-select v-model="searchForm.paymentMethod" placeholder="选择方式" clearable>
            <el-option label="微信支付" value="WECHAT"></el-option>
            <el-option label="支付宝" value="ALIPAY"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="search">搜索</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <!-- 付款列表 -->
    <el-table :data="paymentList" v-loading="loading" border>
      <el-table-column prop="paymentCode" label="付款编号" width="150"></el-table-column>
      <el-table-column label="发票编号" width="150">
        <template slot-scope="scope">
          {{ scope.row.invoice?.invoiceCode || '无' }}
        </template>
      </el-table-column>
      <el-table-column label="客户名称" width="150">
        <template slot-scope="scope">
          {{ scope.row.customer?.customerName || scope.row.customerName }}
        </template>
      </el-table-column>
      <el-table-column prop="amount" label="付款金额" width="120">
        <template slot-scope="scope">
          ¥{{ scope.row.amount }}
        </template>
      </el-table-column>
      <el-table-column prop="paymentMethod" label="支付方式" width="100">
        <template slot-scope="scope">
          <el-tag :type="scope.row.paymentMethod === 'WECHAT' ? 'success' : 'primary'">
            {{ scope.row.paymentMethod === 'WECHAT' ? '微信支付' : '支付宝' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="paymentStatus" label="支付状态" width="100">
        <template slot-scope="scope">
          <el-tag :type="getStatusType(scope.row.paymentStatus)">
            {{ getStatusText(scope.row.paymentStatus) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="transactionId" label="交易号" width="200" show-overflow-tooltip></el-table-column>
      <el-table-column prop="paymentTime" label="支付时间" width="160"></el-table-column>
      <el-table-column prop="remarks" label="备注" show-overflow-tooltip></el-table-column>
      <el-table-column prop="createdTime" label="创建时间" width="160"></el-table-column>
      <el-table-column label="操作" width="250" fixed="right">
        <template slot-scope="scope">
          <el-button size="mini" @click="showEditDialog(scope.row)">编辑</el-button>
                      <el-button size="mini" type="success" @click="createPaymentOrder(scope.row)" v-if="scope.row.paymentStatus === 'PENDING' && !scope.row.transactionId">创建订单</el-button>
            <el-button size="mini" type="info" @click="createPaymentOrder(scope.row)" v-if="scope.row.paymentStatus === 'PENDING' && scope.row.transactionId">订单详情</el-button>
          <el-button size="mini" type="info" @click="queryPaymentStatus(scope.row)">查询状态</el-button>
          <el-button size="mini" type="warning" @click="showUpdateStatusDialog(scope.row)">更改状态</el-button>
          <el-button size="mini" type="danger" @click="deletePayment(scope.row)">删除</el-button>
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
    <el-dialog :title="dialogTitle" :visible.sync="dialogVisible" width="600px">
      <el-form :model="paymentForm" :rules="rules" ref="paymentForm" label-width="100px">
        <el-form-item label="付款编号" prop="paymentCode">
          <el-input v-model="paymentForm.paymentCode" placeholder="请输入付款编号"></el-input>
        </el-form-item>
        <el-form-item label="发票" prop="invoiceId">
          <el-select v-model="paymentForm.invoiceId" placeholder="选择发票" filterable @change="loadInvoiceDetails">
            <el-option
              v-for="invoice in invoiceList"
              :key="invoice.id"
              :label="`${invoice.invoiceCode} - ¥${invoice.totalWithTax}`"
              :value="invoice.id">
            </el-option>
          </el-select>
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
        <el-button @click="closeDialog">取消</el-button>
        <el-button type="primary" @click="savePayment" :loading="saveLoading">保存</el-button>
      </div>
    </el-dialog>

    <!-- 支付订单详情对话框 -->
    <el-dialog title="支付订单详情" :visible.sync="orderResultVisible" width="700px">
      <div v-if="orderResult && orderResult.success">
        <el-alert
          title="订单创建成功"
          type="success"
          description="支付订单已成功创建，请查看订单详情"
          show-icon>
        </el-alert>
        
        <el-divider content-position="left">订单基本信息</el-divider>
        <el-descriptions :column="2" border>
          <el-descriptions-item label="付款编号">{{ orderResult.payment?.paymentCode }}</el-descriptions-item>
          <el-descriptions-item label="交易号">{{ orderResult.transactionId }}</el-descriptions-item>
          <el-descriptions-item label="客户名称">{{ orderResult.payment?.customerName }}</el-descriptions-item>
          <el-descriptions-item label="付款金额">¥{{ orderResult.payment?.amount }}</el-descriptions-item>
          <el-descriptions-item label="支付方式">{{ getPaymentMethodText(orderResult.payment?.paymentMethod) }}</el-descriptions-item>
          <el-descriptions-item label="支付状态">{{ getStatusText(orderResult.payment?.paymentStatus) }}</el-descriptions-item>
          <el-descriptions-item label="发票编号">{{ orderResult.payment?.invoice?.invoiceCode }}</el-descriptions-item>
          <el-descriptions-item label="创建时间">{{ formatDateTime(orderResult.payment?.createdTime) }}</el-descriptions-item>
        </el-descriptions>
        
        <el-divider content-position="left">支付信息</el-divider>
        <div style="margin-bottom: 20px;">
          <p><strong>支付链接：</strong></p>
          <el-input 
            :value="orderResult.paymentUrl" 
            readonly 
            style="margin-bottom: 10px;">
            <el-button 
              slot="append" 
              type="primary" 
              size="small" 
              @click="copyToClipboard(orderResult.paymentUrl)">
              复制链接
            </el-button>
          </el-input>
          <el-button 
            type="primary" 
            @click="openPaymentUrl(orderResult.paymentUrl)" 
            style="margin-right: 10px;">
            打开支付页面
          </el-button>
        </div>
        
        <div v-if="orderResult.qrCode" style="text-align: center; margin: 20px 0;">
          <p><strong>支付二维码：</strong></p>
          <div style="background: #f5f5f5; padding: 20px; border-radius: 8px; display: inline-block;">
            <img :src="orderResult.qrCode" style="width: 200px; height: 200px;" />
          </div>
          <p style="margin-top: 10px; color: #666; font-size: 12px;">
            请使用微信或支付宝扫描二维码完成支付
          </p>
        </div>
        
        <el-divider content-position="left">操作提示</el-divider>
        <el-alert
          title="支付完成后，系统将自动更新支付状态"
          type="info"
          :closable="false"
          show-icon>
        </el-alert>
      </div>
      
      <div v-else-if="orderResult && !orderResult.success">
        <el-alert
          title="订单创建失败"
          type="error"
          :description="orderResult.message || '创建支付订单时发生错误'"
          show-icon>
        </el-alert>
      </div>
      
      <div slot="footer" class="dialog-footer">
        <el-button @click="orderResultVisible = false">关闭</el-button>
        <el-button 
          v-if="orderResult && orderResult.success" 
          type="primary" 
          @click="refreshPaymentList">
          刷新列表
        </el-button>
      </div>
    </el-dialog>

    <!-- 支付状态查询结果对话框 -->
    <el-dialog title="支付状态查询结果" :visible.sync="statusResultVisible" width="600px">
      <div v-if="statusResult">
        <el-alert
          :title="statusResult.success ? '查询成功' : '查询失败'"
          :type="statusResult.success ? 'success' : 'error'"
          :description="statusResult.message || ''"
          show-icon>
        </el-alert>
        <div v-if="statusResult.success" style="margin-top: 20px;">
          <el-descriptions :column="2" border>
            <el-descriptions-item label="付款编号">{{ statusResult.paymentCode || '无' }}</el-descriptions-item>
            <el-descriptions-item label="交易号">{{ statusResult.transactionId || '无' }}</el-descriptions-item>
            <el-descriptions-item label="支付状态">
              <el-tag :type="getStatusType(statusResult.status)">
                {{ getStatusText(statusResult.status) }}
              </el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="支付方式">{{ getPaymentMethodText(statusResult.paymentMethod) }}</el-descriptions-item>
            <el-descriptions-item label="支付金额">¥{{ statusResult.amount || '0.00' }}</el-descriptions-item>
            <el-descriptions-item label="支付时间">{{ statusResult.paymentTime ? formatDateTime(statusResult.paymentTime) : '未支付' }}</el-descriptions-item>
          </el-descriptions>
        </div>
      </div>
      <div slot="footer" class="dialog-footer">
        <el-button @click="statusResultVisible = false">关闭</el-button>
      </div>
    </el-dialog>

    <!-- 更改支付状态对话框 -->
    <el-dialog title="更改支付状态" :visible.sync="updateStatusVisible" width="400px">
      <el-form :model="updateStatusForm" label-width="100px">
        <el-form-item label="付款编号">
          <el-input v-model="updateStatusForm.paymentCode" disabled></el-input>
        </el-form-item>
        <el-form-item label="当前状态">
          <el-tag :type="getStatusType(updateStatusForm.currentStatus)">
            {{ getStatusText(updateStatusForm.currentStatus) }}
          </el-tag>
        </el-form-item>
        <el-form-item label="新状态">
          <el-select v-model="updateStatusForm.newStatus" placeholder="选择新状态">
            <el-option label="待支付" value="PENDING"></el-option>
            <el-option label="支付成功" value="SUCCESS"></el-option>
            <el-option label="支付失败" value="FAILED"></el-option>
            <el-option label="已退款" value="REFUNDED"></el-option>
          </el-select>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="updateStatusVisible = false">取消</el-button>
        <el-button type="primary" @click="updatePaymentStatus" :loading="updateStatusLoading">确认</el-button>
      </div>
    </el-dialog>

    <!-- 创建支付订单对话框 -->
    <el-dialog title="创建支付订单" :visible.sync="createOrderVisible" width="600px">
      <el-form :model="createOrderForm" :rules="rules" ref="createOrderForm" label-width="100px">
        <el-form-item label="付款编号" prop="paymentCode">
          <el-input v-model="createOrderForm.paymentCode" placeholder="请输入付款编号"></el-input>
        </el-form-item>
        <el-form-item label="发票" prop="invoiceId">
          <el-select v-model="createOrderForm.invoiceId" placeholder="选择发票" filterable @change="loadInvoiceDetailsForCreateOrder">
            <el-option
              v-for="invoice in invoiceList"
              :key="invoice.id"
              :label="`${invoice.invoiceCode} - ¥${invoice.totalWithTax}`"
              :value="invoice.id">
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="客户" prop="customerId">
          <el-input v-model="createOrderForm.customerName" placeholder="客户名称" disabled></el-input>
        </el-form-item>
        <el-form-item label="付款金额" prop="amount">
          <el-input-number v-model="createOrderForm.amount" :precision="2" :step="0.01" :min="0"></el-input-number>
        </el-form-item>
        <el-form-item label="支付方式" prop="paymentMethod">
          <el-select v-model="createOrderForm.paymentMethod" placeholder="选择支付方式">
            <el-option label="微信支付" value="WECHAT"></el-option>
            <el-option label="支付宝" value="ALIPAY"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="备注" prop="remarks">
          <el-input type="textarea" v-model="createOrderForm.remarks" placeholder="请输入备注"></el-input>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="createOrderVisible = false">取消</el-button>
        <el-button type="primary" @click="saveCreateOrder" :loading="createOrderLoading">创建订单</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
export default {
  name: 'PaymentList',
  data() {
    return {
      loading: false,
      saveLoading: false,
      dialogVisible: false,
      orderResultVisible: false,
      statusResultVisible: false,
      isEdit: false,
      currentPage: 1,
      pageSize: 10,
      total: 0,
      paymentList: [],
      invoiceList: [],
      searchForm: {
        keyword: '',
        paymentStatus: '',
        paymentMethod: ''
      },
      paymentForm: {
        paymentCode: '',
        invoiceId: null,
        customerId: null,
        customerName: '',
        amount: 0,
        paymentMethod: '',
        remarks: ''
      },
      orderResult: null,
      statusResult: null,
      updateStatusVisible: false,
      updateStatusLoading: false,
      updateStatusForm: {
        id: null,
        paymentCode: '',
        currentStatus: '',
        newStatus: ''
      },
      // 创建订单相关
      createOrderVisible: false,
      createOrderLoading: false,
      createOrderForm: {
        paymentCode: '',
        invoiceId: null,
        customerId: null,
        customerName: '',
        amount: 0,
        paymentMethod: '',
        remarks: ''
      },
      rules: {
        paymentCode: [
          { required: true, message: '请输入付款编号', trigger: 'blur' }
        ],
        invoiceId: [
          { required: true, message: '请选择发票', trigger: 'change' }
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
      return this.isEdit ? '编辑付款' : '新增付款'
    }
  },
  mounted() {
    this.loadPaymentList()
    this.loadInvoiceList()
  },
  methods: {
    async loadPaymentList() {
      this.loading = true
      try {
        const response = await this.$http.get('/api/payments', {
          params: {
            pageNum: this.currentPage,
            pageSize: this.pageSize,
            keyword: this.searchForm.keyword,
            paymentStatus: this.searchForm.paymentStatus,
            paymentMethod: this.searchForm.paymentMethod
          }
        })
        if (response.code === 200) {
          this.paymentList = response.data.records
          this.total = response.data.total
        }
      } catch (error) {
        this.$message.error('加载付款列表失败')
      } finally {
        this.loading = false
      }
    },
    async loadInvoiceList() {
      try {
        const response = await this.$http.get('/api/invoices', {
          params: { pageSize: 1000 } // 加载所有发票，让用户选择
        })
        if (response.code === 200) {
          this.invoiceList = response.data.records
          console.log('加载发票列表成功:', this.invoiceList.length, '条记录')
        }
      } catch (error) {
        console.error('加载发票列表失败:', error)
        this.$message.error('加载发票列表失败')
      }
    },
    async loadInvoiceDetails(invoiceId) {
      if (!invoiceId) return
      
      try {
        const response = await this.$http.get(`/api/invoices/${invoiceId}`)
        if (response.code === 200) {
          const invoice = response.data
          this.paymentForm.customerId = invoice.customerId
          this.paymentForm.customerName = invoice.customer?.customerName || invoice.customerName
          this.paymentForm.amount = invoice.totalWithTax || 0
          console.log('加载发票详情成功:', invoice)
        }
      } catch (error) {
        console.error('加载发票详情失败:', error)
        this.$message.error('加载发票详情失败')
      }
    },
    async loadInvoiceDetailsForCreateOrder(invoiceId) {
      if (!invoiceId) return
      
      try {
        const response = await this.$http.get(`/api/invoices/${invoiceId}`)
        if (response.code === 200) {
          const invoice = response.data
          this.createOrderForm.customerId = invoice.customerId
          this.createOrderForm.customerName = invoice.customer?.customerName || invoice.customerName
          this.createOrderForm.amount = invoice.totalWithTax || 0
          console.log('加载发票详情成功:', invoice)
        }
      } catch (error) {
        console.error('加载发票详情失败:', error)
        this.$message.error('加载发票详情失败')
      }
    },
    search() {
      this.currentPage = 1
      this.loadPaymentList()
    },
    resetSearch() {
      this.searchForm = {
        keyword: '',
        paymentStatus: '',
        paymentMethod: ''
      }
      this.search()
    },
    handleCurrentChange(page) {
      this.currentPage = page
      this.loadPaymentList()
    },
    handleSizeChange(size) {
      this.pageSize = size
      this.currentPage = 1
      this.loadPaymentList()
    },
    showCreateDialog() {
      this.isEdit = false
      this.paymentForm = {
        paymentCode: 'PAY-' + Date.now(),
        invoiceId: null,
        customerId: null,
        customerName: '',
        amount: 0,
        paymentMethod: '',
        remarks: ''
      }
      this.dialogVisible = true
    },
    showEditDialog(row) {
      this.isEdit = true
      this.paymentForm = { ...row }
      this.dialogVisible = true
    },
    closeDialog() {
      this.dialogVisible = false
      this.$refs.paymentForm.resetFields()
    },
    async savePayment() {
      this.$refs.paymentForm.validate(async (valid) => {
        if (valid) {
          this.saveLoading = true
          try {
            const url = this.isEdit ? `/api/payments/${this.paymentForm.id}` : '/api/payments'
            const method = this.isEdit ? 'put' : 'post'
            const response = await this.$http[method](url, this.paymentForm)
            console.log('保存付款响应:', response)
            if (response.code === 200) {
              this.$message.success(this.isEdit ? '更新成功' : '创建成功')
              // 关闭对话框
              this.closeDialog()
              // 重新加载付款列表
              await this.loadPaymentList()
            } else {
              this.$message.error(response.message || '保存失败')
            }
          } catch (error) {
            console.error('保存付款错误:', error)
            this.$message.error('保存失败')
          } finally {
            this.saveLoading = false
          }
        }
      })
    },
    async deletePayment(row) {
      this.$confirm('确定要删除这个付款记录吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(async () => {
        try {
          const response = await this.$http.delete(`/api/payments/${row.id}`)
          if (response.code === 200) {
            this.$message.success('删除成功')
            this.loadPaymentList()
          }
        } catch (error) {
          this.$message.error('删除失败')
        }
      })
    },
    async createPaymentOrder(row) {
      // 检查是否已经创建过订单
      if (row.paymentStatus === 'PENDING' && row.transactionId) {
        // 如果已经有交易号，说明订单已创建，直接显示订单详情
        this.showOrderDetails(row)
      } else {
        // 弹出创建订单编辑对话框
        this.showCreateOrderDialog(row)
      }
    },
    showCreateOrderDialog(row) {
      // 设置创建订单表单数据
      this.createOrderForm = {
        paymentCode: row.paymentCode,
        invoiceId: row.invoiceId,
        customerId: row.customerId,
        customerName: row.customerName,
        amount: row.amount,
        paymentMethod: row.paymentMethod,
        remarks: row.remarks
      }
      this.createOrderVisible = true
    },
    async saveCreateOrder() {
      this.$refs.createOrderForm.validate(async (valid) => {
        if (valid) {
          this.createOrderLoading = true
          try {
            // 创建支付订单
            const orderResponse = await this.$http.post('/api/payments/create-order', this.createOrderForm)
            if (orderResponse.code === 200) {
              this.orderResult = orderResponse.data
              this.orderResultVisible = true
              this.createOrderVisible = false
              this.$message.success('支付订单创建成功')
              // 重新加载付款列表以更新按钮状态
              await this.loadPaymentList()
              // 强制刷新当前页面数据
              this.$forceUpdate()
            } else {
              this.$message.error(orderResponse.message || '创建支付订单失败')
            }
          } catch (error) {
            console.error('创建支付订单错误:', error)
            this.$message.error('创建支付订单失败')
          } finally {
            this.createOrderLoading = false
          }
        }
      })
    },
    async queryPaymentStatus(row) {
      try {
        const response = await this.$http.get(`/api/payments/${row.id}/status`)
        if (response.code === 200) {
          this.statusResult = response.data
          this.statusResultVisible = true
          this.loadPaymentList()
        }
      } catch (error) {
        this.$message.error('查询支付状态失败')
      }
    },
    showUpdateStatusDialog(row) {
      this.updateStatusForm = {
        id: row.id,
        paymentCode: row.paymentCode,
        currentStatus: row.paymentStatus,
        newStatus: ''
      }
      this.updateStatusVisible = true
    },
    async updatePaymentStatus() {
      if (!this.updateStatusForm.newStatus) {
        this.$message.warning('请选择新状态')
        return
      }
      
      this.updateStatusLoading = true
      try {
        const response = await this.$http.post(`/api/payments/${this.updateStatusForm.id}/update-status`, null, {
          params: { status: this.updateStatusForm.newStatus }
        })
        if (response.code === 200) {
          this.$message.success('支付状态更新成功')
          this.updateStatusVisible = false
          this.loadPaymentList()
        } else {
          this.$message.error('支付状态更新失败')
        }
      } catch (error) {
        console.error('更新支付状态失败:', error)
        this.$message.error('支付状态更新失败')
      } finally {
        this.updateStatusLoading = false
      }
    },
    getStatusType(status) {
      const types = {
        'PENDING': 'info',
        'SUCCESS': 'success',
        'FAILED': 'danger',
        'REFUNDED': 'warning'
      }
      return types[status] || 'info'
    },
    getStatusText(status) {
      const texts = {
        'PENDING': '待支付',
        'SUCCESS': '支付成功',
        'FAILED': '支付失败',
        'REFUNDED': '已退款'
      }
      return texts[status] || '未知'
    },
    getPaymentMethodText(method) {
      const texts = {
        'WECHAT': '微信支付',
        'ALIPAY': '支付宝'
      }
      return texts[method] || method || '未知'
    },
    formatDateTime(dateTime) {
      if (!dateTime) return ''
      const date = new Date(dateTime)
      return date.toLocaleString('zh-CN', {
        year: 'numeric',
        month: '2-digit',
        day: '2-digit',
        hour: '2-digit',
        minute: '2-digit',
        second: '2-digit'
      })
    },
    copyToClipboard(text) {
      if (navigator.clipboard) {
        navigator.clipboard.writeText(text).then(() => {
          this.$message.success('链接已复制到剪贴板')
        }).catch(() => {
          this.$message.error('复制失败')
        })
      } else {
        // 降级方案
        const textArea = document.createElement('textarea')
        textArea.value = text
        document.body.appendChild(textArea)
        textArea.select()
        try {
          document.execCommand('copy')
          this.$message.success('链接已复制到剪贴板')
        } catch (err) {
          this.$message.error('复制失败')
        }
        document.body.removeChild(textArea)
      }
    },
    openPaymentUrl(url) {
      if (url) {
        window.open(url, '_blank')
      }
    },
    refreshPaymentList() {
      this.loadPaymentList()
      this.orderResultVisible = false
    },
    async showOrderDetails(row) {
      try {
        // 获取最新的付款信息
        const response = await this.$http.get(`/api/payments/${row.id}`)
        if (response.code === 200) {
          const payment = response.data
          
          // 构造订单详情数据
          this.orderResult = {
            success: true,
            payment: payment,
            transactionId: payment.transactionId,
            paymentUrl: payment.paymentUrl || `https://pay.weixin.qq.com/pay/${payment.transactionId}`,
            qrCode: payment.qrCode || 'data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mNkYPhfDwAChwGA60e6kgAAAABJRU5ErkJggg=='
          }
          this.orderResultVisible = true
        } else {
          this.$message.error('获取订单详情失败')
        }
      } catch (error) {
        console.error('获取订单详情失败:', error)
        this.$message.error('获取订单详情失败')
      }
    }
  }
}
</script>

<style scoped>
.payment-list {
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
</style> 