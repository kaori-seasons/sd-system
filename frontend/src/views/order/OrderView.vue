<template>
    <div class="order-view">
      <div class="page-header">
        <el-button @click="goBack" icon="el-icon-arrow-left">返回</el-button>
        <h2>订单详情</h2>
      </div>
  
      <div v-loading="loading" class="order-content">
        <!-- 订单基本信息 -->
        <el-card class="order-info" shadow="never">
          <div slot="header" class="card-header">
            <span>订单基本信息</span>
            <el-tag :type="getStatusType(order.status)" size="medium">
              {{ getStatusText(order.status) }}
            </el-tag>
          </div>
          
          <el-row :gutter="20">
            <el-col :span="12">
              <div class="info-item">
                <label>订单编号：</label>
                <span>{{ order.orderCode }}</span>
              </div>
              <div class="info-item">
                <label>客户名称：</label>
                <span>{{ order.customer ? order.customer.customerName : '-' }}</span>
              </div>
              <div class="info-item">
                <label>联系人：</label>
                <span>{{ order.contact ? order.contact.contactName : '-' }}</span>
              </div>
              <div class="info-item">
                <label>订单日期：</label>
                <span>{{ order.orderDate }}</span>
              </div>
            </el-col>
            <el-col :span="12">
              <div class="info-item">
                <label>交货日期：</label>
                <span>{{ order.deliveryDate }}</span>
              </div>
              <div class="info-item">
                <label>订单金额：</label>
                <span class="amount">¥{{ order.totalAmount || '0.00' }}</span>
              </div>
              <div class="info-item">
                <label>付款条件：</label>
                <span>{{ order.paymentTerms || '-' }}</span>
              </div>
              <div class="info-item">
                <label>交货条件：</label>
                <span>{{ order.deliveryTerms || '-' }}</span>
              </div>
            </el-col>
          </el-row>
          
          <div class="info-item full-width">
            <label>备注：</label>
            <span>{{ order.remarks || '无' }}</span>
          </div>
        </el-card>
  
        <!-- 订单明细 -->
        <el-card class="order-items" shadow="never">
          <div slot="header" class="card-header">
            <span>订单明细</span>
          </div>
          
          <el-table :data="orderItems" border v-if="orderItems.length > 0">
            <el-table-column prop="product.productCode" label="产品编码" width="120"></el-table-column>
            <el-table-column prop="product.productName" label="产品名称" min-width="200"></el-table-column>
            <el-table-column prop="quantity" label="数量" width="100"></el-table-column>
            <el-table-column prop="unit" label="单位" width="80"></el-table-column>
            <el-table-column prop="unitPrice" label="单价" width="120">
              <template slot-scope="scope">
                ¥{{ scope.row.unitPrice || '0.00' }}
              </template>
            </el-table-column>
            <el-table-column prop="totalPrice" label="小计" width="120">
              <template slot-scope="scope">
                ¥{{ scope.row.totalPrice || '0.00' }}
              </template>
            </el-table-column>
            <el-table-column prop="remarks" label="备注" show-overflow-tooltip></el-table-column>
          </el-table>
          
          <div v-else class="empty-data">
            <el-empty description="暂无订单明细"></el-empty>
          </div>
        </el-card>
  
        <!-- 关联报价单信息 -->
        <el-card class="quotation-info" shadow="never" v-if="order.quotationId">
          <div slot="header" class="card-header">
            <span>关联报价单信息</span>
          </div>
          
          <div class="info-item">
            <label>报价单ID：</label>
            <span>{{ order.quotationId }}</span>
          </div>
          <div class="info-item">
            <label>创建时间：</label>
            <span>{{ order.createdTime }}</span>
          </div>
          <div class="info-item">
            <label>更新时间：</label>
            <span>{{ order.updatedTime }}</span>
          </div>
        </el-card>
      </div>
    </div>
  </template>
  
  <script>
  export default {
    name: 'OrderView',
    data() {
      return {
        orderId: null,
        order: {},
        orderItems: [],
        loading: false
      }
    },
    
    created() {
      this.orderId = this.$route.params.id
      this.loadOrderDetails()
    },
    
    methods: {
      // 加载订单详情
      async loadOrderDetails() {
        if (!this.orderId) {
          this.$message.error('订单ID不能为空')
          return
        }
        
        this.loading = true
        try {
          // 获取订单基本信息
          const orderResponse = await this.$http.get(`/api/orders/${this.orderId}`)
          if (orderResponse.code === 200) {
            this.order = orderResponse.data
            
            // 获取订单明细
            const itemsResponse = await this.$http.get(`/api/orders/${this.orderId}/items`)
            if (itemsResponse.code === 200) {
              this.orderItems = itemsResponse.data || []
            }
          } else {
            this.$message.error(orderResponse.message || '获取订单详情失败')
          }
        } catch (error) {
          console.error('获取订单详情失败:', error)
          this.$message.error('获取订单详情失败，请检查网络连接')
        } finally {
          this.loading = false
        }
      },
      
      // 获取状态类型
      getStatusType(status) {
        const statusMap = {
          0: 'info',    // 草稿
          1: 'success', // 已确认
          2: 'warning', // 生产中
          3: 'primary', // 已完成
          4: 'success', // 已发货
          5: 'success'  // 已完成
        }
        return statusMap[status] || 'info'
      },
      
      // 获取状态文本
      getStatusText(status) {
        const statusMap = {
          0: '草稿',
          1: '已确认',
          2: '生产中',
          3: '已完成',
          4: '已发货',
          5: '已完成'
        }
        return statusMap[status] || '未知'
      },
      
      // 返回上一页
      goBack() {
        this.$router.go(-1)
      }
    }
  }
  </script>
  
  <style scoped>
  .order-view {
    padding: 20px;
  }
  
  .page-header {
    display: flex;
    align-items: center;
    margin-bottom: 20px;
  }
  
  .page-header h2 {
    margin: 0 0 0 15px;
    color: #303133;
  }
  
  .order-content {
    max-width: 1200px;
  }
  
  .order-info,
  .order-items,
  .quotation-info {
    margin-bottom: 20px;
  }
  
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
  
  .info-item {
    margin-bottom: 15px;
    display: flex;
    align-items: center;
  }
  
  .info-item label {
    font-weight: bold;
    color: #606266;
    min-width: 100px;
    margin-right: 10px;
  }
  
  .info-item span {
    color: #303133;
  }
  
  .info-item.full-width {
    flex-direction: column;
    align-items: flex-start;
  }
  
  .info-item.full-width label {
    margin-bottom: 5px;
  }
  
  .amount {
    color: #f56c6c;
    font-weight: bold;
    font-size: 16px;
  }
  
  .empty-data {
    padding: 40px 0;
    text-align: center;
  }
  
  .el-table {
    margin-top: 10px;
  }
  </style> 