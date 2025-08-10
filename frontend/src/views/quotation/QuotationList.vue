<template>
  <div class="quotation-list">
    <div class="page-header">
      <h2>报价管理</h2>
      <el-button type="primary" @click="handleCreate">新增报价</el-button>
    </div>
    
    <el-card>
      <div class="search-bar">
        <el-input
          v-model="searchKeyword"
          placeholder="请输入报价单号、客户名称"
          style="width: 300px; margin-right: 10px;"
          @keyup.enter.native="handleSearch">
          <el-button slot="append" icon="el-icon-search" @click="handleSearch"></el-button>
        </el-input>
        
        <el-select v-model="searchStatus" placeholder="状态筛选" style="width: 120px; margin-right: 10px;" clearable>
          <el-option label="草稿" :value="1"></el-option>
          <el-option label="待审批" :value="2"></el-option>
          <el-option label="已批准" :value="3"></el-option>
          <el-option label="已拒绝" :value="4"></el-option>
          <el-option label="已过期" :value="5"></el-option>
        </el-select>
        
        <el-button @click="handleSearch">搜索</el-button>
        <el-button @click="handleReset">重置</el-button>
      </div>
      
      <el-table
        :data="quotationList"
        v-loading="loading"
        style="width: 100%">
        <el-table-column prop="quotationCode" label="报价单号" width="150"></el-table-column>
        <el-table-column label="客户信息" width="200">
          <template slot-scope="scope">
            <div>{{ scope.row.customer?.customerName }}</div>
            <div style="font-size: 12px; color: #999;">{{ scope.row.customer?.companyName }}</div>
          </template>
        </el-table-column>
        <el-table-column label="联系人" width="120">
          <template slot-scope="scope">
            {{ scope.row.contact?.contactName }}
          </template>
        </el-table-column>
        <el-table-column prop="quotationDate" label="报价日期" width="120">
          <template slot-scope="scope">
            {{ formatDate(scope.row.quotationDate) }}
          </template>
        </el-table-column>
        <el-table-column prop="validUntil" label="有效期" width="120">
          <template slot-scope="scope">
            {{ formatDate(scope.row.validUntil) }}
          </template>
        </el-table-column>
        <el-table-column prop="finalAmount" label="最终金额" width="120">
          <template slot-scope="scope">
            ¥{{ formatMoney(scope.row.finalAmount) }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template slot-scope="scope">
            <el-tag :type="getStatusType(scope.row.status)">
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="remarks" label="备注" width="200" show-overflow-tooltip></el-table-column>
        <el-table-column prop="createdTime" label="创建时间" width="180">
          <template slot-scope="scope">
            {{ formatDateTime(scope.row.createdTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="350" fixed="right">
          <template slot-scope="scope">
            <el-button size="mini" @click="handleView(scope.row)">查看</el-button>
            <el-button size="mini" @click="handleEdit(scope.row)" :disabled="scope.row.status !== 1">编辑</el-button>
            <el-button 
              size="mini" 
              type="primary" 
              @click="handleSubmitForApproval(scope.row)"
              :disabled="scope.row.status !== 1">
              提交审批
            </el-button>
            <el-button 
              size="mini" 
              type="success" 
              @click="handleApprove(scope.row)"
              :disabled="scope.row.status !== 2">
              审批
            </el-button>
            <el-button 
              size="mini" 
              type="warning" 
              @click="handleConvertToOrder(scope.row)"
              :disabled="scope.row.status !== 3">
              转订单
            </el-button>
            <el-button size="mini" type="danger" @click="handleDelete(scope.row)" :disabled="scope.row.status !== 1">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <div class="pagination">
        <el-pagination
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
          :current-page="currentPage"
          :page-sizes="[10, 20, 50, 100]"
          :page-size="pageSize"
          layout="total, sizes, prev, pager, next, jumper"
          :total="total">
        </el-pagination>
      </div>
    </el-card>

    <!-- 审批对话框 -->
    <el-dialog title="报价单审批" :visible.sync="approveDialogVisible" width="500px">
      <el-form :model="approveForm" label-width="100px">
        <el-form-item label="报价单号">
          <span>{{ currentQuotation?.quotationCode }}</span>
        </el-form-item>
        <el-form-item label="客户名称">
          <span>{{ currentQuotation?.customer?.customerName }}</span>
        </el-form-item>
        <el-form-item label="最终金额">
          <span>¥{{ formatMoney(currentQuotation?.finalAmount) }}</span>
        </el-form-item>
        <el-form-item label="审批意见">
          <el-input v-model="approveForm.approvalComments" type="textarea" rows="3"></el-input>
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button @click="approveDialogVisible = false">取消</el-button>
        <el-button type="success" @click="confirmApprove" :loading="approveLoading">批准</el-button>
        <el-button type="danger" @click="confirmReject" :loading="rejectLoading">拒绝</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
export default {
  name: 'QuotationList',
  data() {
    return {
      quotationList: [],
      loading: false,
      searchKeyword: '',
      searchStatus: null,
      currentPage: 1,
      pageSize: 10,
      total: 0,
      
      // 审批相关
      approveDialogVisible: false,
      approveLoading: false,
      rejectLoading: false,
      approveForm: {
        approvalComments: ''
      },
      currentQuotation: null
    }
  },
  created() {
    this.loadQuotations()
  },
  methods: {
    async loadQuotations() {
      this.loading = true
      try {
        const response = await this.$http.get('/api/quotations', {
          params: {
            pageNum: this.currentPage,
            pageSize: this.pageSize,
            keyword: this.searchKeyword,
            status: this.searchStatus
          }
        })
        
        if (response.code === 200) {
          this.quotationList = response.data.records
          this.total = response.data.total
        }
      } catch (error) {
        console.error('加载报价单列表失败:', error)
      } finally {
        this.loading = false
      }
    },
    
    handleSearch() {
      this.currentPage = 1
      this.loadQuotations()
    },
    
    handleReset() {
      this.searchKeyword = ''
      this.searchStatus = null
      this.currentPage = 1
      this.loadQuotations()
    },
    
    handleSizeChange(val) {
      this.pageSize = val
      this.loadQuotations()
    },
    
    handleCurrentChange(val) {
      this.currentPage = val
      this.loadQuotations()
    },
    
    handleCreate() {
      this.$router.push('/quotations/create')
    },
    
    handleView(row) {
      this.$router.push(`/quotations/view/${row.id}`)
    },
    
    handleEdit(row) {
      this.$router.push(`/quotations/edit/${row.id}`)
    },
    
    async handleSubmitForApproval(row) {
      try {
        await this.$confirm('确定要提交此报价单进行审批吗？提交后将不能编辑。', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        
        // 显示加载状态
        this.$message.info('正在提交审批...')
        
        // 调用后端接口，将状态从1（草稿）改为2（待审批）
        const response = await this.$http.put(`/api/quotations/${row.id}/status`, null, {
          params: {
            status: 2
          }
        })
        
        if (response.code === 200) {
          this.$message.success('提交审批成功！报价单已进入待审批状态')
          // 重新加载报价单列表
          this.loadQuotations()
        } else {
          this.$message.error(response.message || '提交审批失败')
        }
      } catch (error) {
        if (error !== 'cancel') {
          console.error('提交审批失败:', error)
          if (error.response && error.response.data) {
            this.$message.error(`提交审批失败: ${error.response.data.message || error.response.data}`)
          } else {
            this.$message.error('提交审批失败，请检查网络连接或联系管理员')
          }
        }
      }
    },
    
    handleApprove(row) {
      this.currentQuotation = row
      this.approveForm.approvalComments = ''
      this.approveDialogVisible = true
    },
    
    async confirmApprove() {
      this.approveLoading = true
      try {
        const response = await this.$http.post(`/api/quotations/${this.currentQuotation.id}/approve`, null, {
          params: {
            approver: this.getCurrentUser(), // 从用户会话获取
            approvalComments: this.approveForm.approvalComments
          }
        })
        
        if (response.code === 200) {
          this.$message.success('审批成功')
          this.approveDialogVisible = false
          this.loadQuotations()
        }
      } catch (error) {
        console.error('审批失败:', error)
      } finally {
        this.approveLoading = false
      }
    },
    
    async confirmReject() {
      if (!this.approveForm.approvalComments) {
        this.$message.error('请输入拒绝原因')
        return
      }
      
      this.rejectLoading = true
      try {
        const response = await this.$http.post(`/api/quotations/${this.currentQuotation.id}/reject`, null, {
          params: {
            rejector: this.getCurrentUser(), // 从用户会话获取
            rejectReason: this.approveForm.approvalComments
          }
        })
        
        if (response.code === 200) {
          this.$message.success('拒绝成功')
          this.approveDialogVisible = false
          this.loadQuotations()
        }
      } catch (error) {
        console.error('拒绝失败:', error)
      } finally {
        this.rejectLoading = false
      }
    },
    
    async handleConvertToOrder(row) {
      try {
        await this.$confirm('确定要将此报价单转换为订单吗？', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        
        // 显示加载状态
        this.$message.info('正在转换报价单为订单...')
        
        const response = await this.$http.post(`/api/quotations/${row.id}/convert-to-order`)
        if (response.code === 200) {
          const orderId = response.data
          this.$message.success(`转换成功！订单ID: ${orderId}`)
          
          // 显示订单详情对话框
          this.showOrderDetails(orderId, row)
          
          // 重新加载报价单列表
          this.loadQuotations()
        } else {
          this.$message.error(response.message || '转换失败')
        }
      } catch (error) {
        if (error !== 'cancel') {
          console.error('转换失败:', error)
          if (error.response && error.response.data) {
            this.$message.error(`转换失败: ${error.response.data.message || error.response.data}`)
          } else {
            this.$message.error('转换失败，请检查网络连接或联系管理员')
          }
        }
      }
    },
    
    // 显示订单详情
    async showOrderDetails(orderId, quotation) {
      try {
        // 获取订单详情
        const response = await this.$http.get(`/api/orders/${orderId}`)
        if (response.code === 200) {
          const order = response.data
          
          // 显示订单详情对话框
          this.$alert(`
            <div style="text-align: left;">
              <h3>订单创建成功！</h3>
              <p><strong>订单号:</strong> ${order.orderCode}</p>
              <p><strong>客户名称:</strong> ${quotation.customer?.customerName || '未知'}</p>
              <p><strong>订单金额:</strong> ¥${this.formatMoney(order.totalAmount)}</p>
              <p><strong>创建时间:</strong> ${this.formatDateTime(order.createdTime)}</p>
              <p><strong>状态:</strong> ${this.getOrderStatusText(order.status)}</p>
              <hr>
              <p>报价单 ${quotation.quotationCode} 已成功转换为订单，您可以在订单管理中查看详细信息。</p>
            </div>
          `, '订单详情', {
            dangerouslyUseHTMLString: true,
            confirmButtonText: '查看订单',
            cancelButtonText: '关闭',
            type: 'success'
          }).then(() => {
            // 跳转到订单详情页面
            this.$router.push(`/orders/view/${orderId}`)
          }).catch(() => {
            // 用户点击关闭，不做任何操作
          })
        }
      } catch (error) {
        console.error('获取订单详情失败:', error)
        this.$message.warning('转换成功，但获取订单详情失败')
      }
    },
    
    // 获取订单状态文本
    getOrderStatusText(status) {
      const statusMap = {
        1: '已确认',
        2: '生产中',
        3: '待发货',
        4: '已发货',
        5: '已完成',
        6: '已取消'
      }
      return statusMap[status] || '未知'
    },
    
    async handleDelete(row) {
      try {
        await this.$confirm('确定要删除这个报价单吗？', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        
        const response = await this.$http.delete(`/api/quotations/${row.id}`)
        if (response.code === 200) {
          this.$message.success('删除成功')
          this.loadQuotations()
        }
      } catch (error) {
        if (error !== 'cancel') {
          console.error('删除报价单失败:', error)
        }
      }
    },
    
    getStatusType(status) {
      const statusMap = {
        1: 'info',
        2: 'warning',
        3: 'success',
        4: 'danger',
        5: 'info'
      }
      return statusMap[status] || 'info'
    },
    
    getStatusText(status) {
      const statusMap = {
        1: '草稿',
        2: '待审批',
        3: '已批准',
        4: '已拒绝',
        5: '已过期'
      }
      return statusMap[status] || '未知'
    },
    
    formatDate(dateStr) {
      if (!dateStr) return ''
      const date = new Date(dateStr)
      return date.toLocaleDateString('zh-CN')
    },
    
    formatDateTime(dateStr) {
      if (!dateStr) return ''
      const date = new Date(dateStr)
      return date.toLocaleString('zh-CN')
    },
    
    formatMoney(amount) {
      if (!amount) return '0.00'
      return parseFloat(amount).toFixed(2)
    },
    
    getCurrentUser() {
      // 从用户会话获取当前用户
      // 这里暂时返回模拟用户，实际应该从Vuex或localStorage获取
      const user = localStorage.getItem('currentUser')
      if (user) {
        try {
          const userData = JSON.parse(user)
          return userData.username || 'admin'
        } catch (e) {
          return 'admin'
        }
      }
      return 'admin'
    }
  }
}
</script>

<style scoped>
.quotation-list {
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

.search-bar {
  margin-bottom: 20px;
  display: flex;
  align-items: center;
}

.pagination {
  margin-top: 20px;
  text-align: right;
}
</style> 