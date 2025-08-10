<template>
  <div class="quotation-view">
    <div class="page-header">
      <h2>报价详情</h2>
      <el-button @click="handleBack">返回</el-button>
    </div>
    
    <el-card v-loading="loading">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="报价单号">{{ quotation.quotationCode }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusType(quotation.status)">
            {{ getStatusText(quotation.status) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="客户名称">{{ quotation.customer?.customerName }}</el-descriptions-item>
        <el-descriptions-item label="公司名称">{{ quotation.customer?.companyName }}</el-descriptions-item>
        <el-descriptions-item label="联系人">{{ quotation.contact?.contactName }}</el-descriptions-item>
        <el-descriptions-item label="联系电话">{{ quotation.contact?.phone }}</el-descriptions-item>
        <el-descriptions-item label="报价日期">{{ formatDate(quotation.quotationDate) }}</el-descriptions-item>
        <el-descriptions-item label="有效期">{{ formatDate(quotation.validUntil) }}</el-descriptions-item>
        <el-descriptions-item label="总金额">¥{{ formatMoney(quotation.totalAmount) }}</el-descriptions-item>
        <el-descriptions-item label="折扣率">{{ quotation.discountRate }}%</el-descriptions-item>
        <el-descriptions-item label="最终金额">¥{{ formatMoney(quotation.finalAmount) }}</el-descriptions-item>
        <el-descriptions-item label="付款条件">{{ quotation.paymentTerms }}</el-descriptions-item>
        <el-descriptions-item label="交货条件">{{ quotation.deliveryTerms }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ formatDateTime(quotation.createdTime) }}</el-descriptions-item>
        <el-descriptions-item label="更新时间">{{ formatDateTime(quotation.updatedTime) }}</el-descriptions-item>
        <el-descriptions-item label="备注" :span="2">{{ quotation.remarks }}</el-descriptions-item>
      </el-descriptions>
      
      <div style="margin-top: 20px;">
        <h3>报价明细</h3>
        <el-table :data="quotationItems" style="width: 100%">
          <el-table-column label="产品信息" width="250">
            <template slot-scope="scope">
              <div>{{ scope.row.product?.productName }}</div>
              <div style="font-size: 12px; color: #999;">{{ scope.row.product?.productCode }}</div>
            </template>
          </el-table-column>
          <el-table-column prop="quantity" label="数量" width="100">
            <template slot-scope="scope">
              {{ scope.row.quantity }} {{ scope.row.product?.unit }}
            </template>
          </el-table-column>
          <el-table-column label="单价" width="120">
            <template slot-scope="scope">
              ¥{{ scope.row.unitPrice }}
            </template>
          </el-table-column>
          <el-table-column label="总价" width="120">
            <template slot-scope="scope">
              ¥{{ scope.row.totalPrice }}
            </template>
          </el-table-column>
          <el-table-column prop="remarks" label="备注" show-overflow-tooltip></el-table-column>
        </el-table>
      </div>
    </el-card>
  </div>
</template>

<script>
export default {
  name: 'QuotationView',
  data() {
    return {
      loading: false,
      quotation: {},
      quotationItems: []
    }
  },
  created() {
    this.loadQuotation()
  },
  methods: {
    async loadQuotation() {
      this.loading = true
      try {
        const quotationId = this.$route.params.id
        const response = await this.$http.get(`/api/quotations/${quotationId}`)
        
        if (response.code === 200) {
          this.quotation = response.data
          this.quotationItems = response.data.quotationItems || []
        }
      } catch (error) {
        console.error('加载报价详情失败:', error)
        this.$message.error('加载报价详情失败')
      } finally {
        this.loading = false
      }
    },
    
    handleBack() {
      this.$router.push('/quotations')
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
    }
  }
}
</script>

<style scoped>
.quotation-view {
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