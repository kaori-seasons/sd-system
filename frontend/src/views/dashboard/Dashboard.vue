<template>
  <div class="dashboard">
    <div class="page-header">
      <h2>仪表板</h2>
    </div>
    
    <!-- 统计卡片 -->
    <el-row :gutter="20" class="stats-row">
      <el-col :span="6">
        <el-card class="stats-card">
          <div class="stats-content">
            <div class="stats-icon customer-icon">
              <i class="el-icon-user"></i>
            </div>
            <div class="stats-info">
              <div class="stats-number">{{ dashboardData.customerReport?.totalCustomers || 0 }}</div>
              <div class="stats-label">客户总数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      
      <el-col :span="6">
        <el-card class="stats-card">
          <div class="stats-content">
            <div class="stats-icon inquiry-icon">
              <i class="el-icon-document"></i>
            </div>
            <div class="stats-info">
              <div class="stats-number">{{ dashboardData.inquiryConversionReport?.totalInquiries || 0 }}</div>
              <div class="stats-label">询价总数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      
      <el-col :span="6">
        <el-card class="stats-card">
          <div class="stats-content">
            <div class="stats-icon quotation-icon">
              <i class="el-icon-price-tag"></i>
            </div>
            <div class="stats-info">
              <div class="stats-number">{{ dashboardData.quotationSuccessReport?.totalQuotations || 0 }}</div>
              <div class="stats-label">报价总数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      
      <el-col :span="6">
        <el-card class="stats-card">
          <div class="stats-content">
            <div class="stats-icon inventory-icon">
              <i class="el-icon-box"></i>
            </div>
            <div class="stats-info">
              <div class="stats-number">{{ dashboardData.inventoryReport?.totalProducts || 0 }}</div>
              <div class="stats-label">产品总数</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
    
    <!-- 转化率统计 -->
    <el-row :gutter="20" class="conversion-row">
      <el-col :span="12">
        <el-card>
          <div slot="header">
            <span>询价转化率</span>
          </div>
          <div class="conversion-content">
            <div class="conversion-rate">
              <span class="rate-number">{{ formatRate(dashboardData.inquiryConversionReport?.conversionRate) }}%</span>
              <span class="rate-label">转化率</span>
            </div>
            <div class="conversion-details">
              <div class="detail-item">
                <span class="label">询价总数：</span>
                <span class="value">{{ dashboardData.inquiryConversionReport?.totalInquiries || 0 }}</span>
              </div>
              <div class="detail-item">
                <span class="label">已报价：</span>
                <span class="value">{{ dashboardData.inquiryConversionReport?.quotedInquiries || 0 }}</span>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
      
      <el-col :span="12">
        <el-card>
          <div slot="header">
            <span>报价成功率</span>
          </div>
          <div class="conversion-content">
            <div class="conversion-rate">
              <span class="rate-number">{{ formatRate(dashboardData.quotationSuccessReport?.successRate) }}%</span>
              <span class="rate-label">成功率</span>
            </div>
            <div class="conversion-details">
              <div class="detail-item">
                <span class="label">报价总数：</span>
                <span class="value">{{ dashboardData.quotationSuccessReport?.totalQuotations || 0 }}</span>
              </div>
              <div class="detail-item">
                <span class="label">已接受：</span>
                <span class="value">{{ dashboardData.quotationSuccessReport?.acceptedQuotations || 0 }}</span>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
    
    <!-- 实时数据 -->
    <el-row :gutter="20" class="realtime-row">
      <el-col :span="24">
        <el-card>
          <div slot="header">
            <span>实时数据</span>
          </div>
          <el-row :gutter="20">
            <el-col :span="6">
              <div class="realtime-item">
                <div class="realtime-icon today-inquiry">
                  <i class="el-icon-document"></i>
                </div>
                <div class="realtime-info">
                  <div class="realtime-number">{{ dashboardData.todayInquiries || 0 }}</div>
                  <div class="realtime-label">今日询价</div>
                </div>
              </div>
            </el-col>
            
            <el-col :span="6">
              <div class="realtime-item">
                <div class="realtime-icon today-quotation">
                  <i class="el-icon-price-tag"></i>
                </div>
                <div class="realtime-info">
                  <div class="realtime-number">{{ dashboardData.todayQuotations || 0 }}</div>
                  <div class="realtime-label">今日报价</div>
                </div>
              </div>
            </el-col>
            
            <el-col :span="6">
              <div class="realtime-item">
                <div class="realtime-icon pending-approval">
                  <i class="el-icon-warning"></i>
                </div>
                <div class="realtime-info">
                  <div class="realtime-number">{{ dashboardData.pendingApprovals || 0 }}</div>
                  <div class="realtime-label">待审批</div>
                </div>
              </div>
            </el-col>
            
            <el-col :span="6">
              <div class="realtime-item">
                <div class="realtime-icon low-stock">
                  <i class="el-icon-warning-outline"></i>
                </div>
                <div class="realtime-info">
                  <div class="realtime-number">{{ dashboardData.lowStockProducts || 0 }}</div>
                  <div class="realtime-label">低库存</div>
                </div>
              </div>
            </el-col>
          </el-row>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script>
export default {
  name: 'Dashboard',
  data() {
    return {
      dashboardData: {},
      loading: false
    }
  },
  created() {
    this.loadDashboardData()
  },
  methods: {
    async loadDashboardData() {
      this.loading = true
      try {
        const response = await this.$http.get('/api/reports/dashboard')
        if (response.code === 200) {
          this.dashboardData = response.data
        }
      } catch (error) {
        console.error('加载仪表板数据失败:', error)
      } finally {
        this.loading = false
      }
    },
    
    formatRate(rate) {
      if (!rate) return '0.00'
      return parseFloat(rate).toFixed(2)
    }
  }
}
</script>

<style scoped>
.dashboard {
  padding: 20px;
}

.page-header {
  margin-bottom: 20px;
}

.page-header h2 {
  margin: 0;
  color: #303133;
}

.stats-row {
  margin-bottom: 20px;
}

.stats-card {
  height: 120px;
}

.stats-content {
  display: flex;
  align-items: center;
  height: 100%;
}

.stats-icon {
  width: 60px;
  height: 60px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 20px;
  font-size: 24px;
  color: white;
}

.customer-icon {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.inquiry-icon {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
}

.quotation-icon {
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
}

.inventory-icon {
  background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%);
}

.stats-info {
  flex: 1;
}

.stats-number {
  font-size: 28px;
  font-weight: bold;
  color: #303133;
  margin-bottom: 5px;
}

.stats-label {
  font-size: 14px;
  color: #909399;
}

.conversion-row {
  margin-bottom: 20px;
}

.conversion-content {
  display: flex;
  align-items: center;
  height: 120px;
}

.conversion-rate {
  text-align: center;
  margin-right: 40px;
}

.rate-number {
  display: block;
  font-size: 36px;
  font-weight: bold;
  color: #409EFF;
  margin-bottom: 5px;
}

.rate-label {
  font-size: 14px;
  color: #909399;
}

.conversion-details {
  flex: 1;
}

.detail-item {
  display: flex;
  justify-content: space-between;
  margin-bottom: 10px;
}

.detail-item .label {
  color: #606266;
}

.detail-item .value {
  font-weight: bold;
  color: #303133;
}

.realtime-row {
  margin-bottom: 20px;
}

.realtime-item {
  display: flex;
  align-items: center;
  padding: 20px 0;
}

.realtime-icon {
  width: 50px;
  height: 50px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 15px;
  font-size: 20px;
  color: white;
}

.today-inquiry {
  background: linear-gradient(135deg, #ff9a9e 0%, #fecfef 100%);
}

.today-quotation {
  background: linear-gradient(135deg, #a8edea 0%, #fed6e3 100%);
}

.pending-approval {
  background: linear-gradient(135deg, #ffecd2 0%, #fcb69f 100%);
}

.low-stock {
  background: linear-gradient(135deg, #ff9a9e 0%, #fad0c4 100%);
}

.realtime-info {
  flex: 1;
}

.realtime-number {
  font-size: 24px;
  font-weight: bold;
  color: #303133;
  margin-bottom: 5px;
}

.realtime-label {
  font-size: 14px;
  color: #909399;
}
</style> 