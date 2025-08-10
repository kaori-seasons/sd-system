<template>
  <div class="inquiry-view">
    <div class="page-header">
      <h2>询价详情</h2>
      <el-button @click="handleBack">返回</el-button>
    </div>
    
    <el-card v-loading="loading">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="询价单号">{{ inquiry.inquiryCode }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusType(inquiry.status)">
            {{ getStatusText(inquiry.status) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="客户名称">{{ inquiry.customer?.customerName }}</el-descriptions-item>
        <el-descriptions-item label="公司名称">{{ inquiry.customer?.companyName }}</el-descriptions-item>
        <el-descriptions-item label="联系人">{{ inquiry.contact?.contactName }}</el-descriptions-item>
        <el-descriptions-item label="联系电话">{{ inquiry.contact?.phone }}</el-descriptions-item>
        <el-descriptions-item label="询价日期">{{ formatDate(inquiry.inquiryDate) }}</el-descriptions-item>
        <el-descriptions-item label="有效期">{{ formatDate(inquiry.validUntil) }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ formatDateTime(inquiry.createdTime) }}</el-descriptions-item>
        <el-descriptions-item label="更新时间">{{ formatDateTime(inquiry.updatedTime) }}</el-descriptions-item>
        <el-descriptions-item label="备注" :span="2">{{ inquiry.remarks }}</el-descriptions-item>
      </el-descriptions>
      
      <div style="margin-top: 20px;">
        <h3>询价明细</h3>
        <el-table :data="inquiryItems" style="width: 100%">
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
  name: 'InquiryView',
  data() {
    return {
      loading: false,
      inquiry: {},
      inquiryItems: []
    }
  },
  created() {
    this.loadInquiry()
  },
  methods: {
    async loadInquiry() {
      this.loading = true
      try {
        const inquiryId = this.$route.params.id
        const response = await this.$http.get(`/api/inquiries/${inquiryId}`)
        
        if (response.code === 200) {
          this.inquiry = response.data
          this.inquiryItems = response.data.inquiryItems || []
        }
      } catch (error) {
        console.error('加载询价详情失败:', error)
        this.$message.error('加载询价详情失败')
      } finally {
        this.loading = false
      }
    },
    
    handleBack() {
      this.$router.push('/inquiries')
    },
    
    getStatusType(status) {
      const statusMap = {
        1: 'warning',
        2: 'success',
        3: 'info'
      }
      return statusMap[status] || 'info'
    },
    
    getStatusText(status) {
      const statusMap = {
        1: '待处理',
        2: '已报价',
        3: '已关闭'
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
    }
  }
}
</script>

<style scoped>
.inquiry-view {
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