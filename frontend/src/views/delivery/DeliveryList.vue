<template>
  <div class="delivery-list">
    <div class="page-header">
      <h2>发货管理</h2>
      <el-button type="primary" @click="showCreateDialog">新增发货单</el-button>
    </div>

    <!-- 搜索栏 -->
    <div class="search-bar">
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="关键词">
          <el-input v-model="searchForm.keyword" placeholder="发货单编号/客户名称" clearable></el-input>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="选择状态" clearable>
            <el-option label="草稿" :value="0"></el-option>
            <el-option label="已确认" :value="1"></el-option>
            <el-option label="已发货" :value="2"></el-option>
            <el-option label="已签收" :value="3"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="search">搜索</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <!-- 发货单列表 -->
    <el-table :data="deliveryList" v-loading="loading" border>
      <el-table-column prop="deliveryCode" label="发货单编号" width="150"></el-table-column>
      <el-table-column prop="order.orderCode" label="订单编号" width="150"></el-table-column>
      <el-table-column prop="customer.name" label="客户名称" width="150"></el-table-column>
      <el-table-column prop="deliveryDate" label="发货日期" width="120"></el-table-column>
      <el-table-column prop="expectedDate" label="预计到达" width="120"></el-table-column>
      <el-table-column prop="totalAmount" label="发货金额" width="120">
        <template slot-scope="scope">
          ¥{{ scope.row.totalAmount }}
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="100">
        <template slot-scope="scope">
          <el-tag :type="getStatusType(scope.row.status)">
            {{ getStatusText(scope.row.status) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="logisticsCompany" label="物流公司" width="120"></el-table-column>
      <el-table-column prop="trackingNumber" label="运单号" width="150" show-overflow-tooltip></el-table-column>
      <el-table-column prop="remarks" label="备注" show-overflow-tooltip></el-table-column>
      <el-table-column prop="createdTime" label="创建时间" width="160"></el-table-column>
      <el-table-column label="操作" width="200" fixed="right">
        <template slot-scope="scope">
          <el-button size="mini" @click="showEditDialog(scope.row)">编辑</el-button>
          <el-button size="mini" type="success" @click="confirmDelivery(scope.row)" v-if="scope.row.status === 0">确认</el-button>
          <el-button size="mini" type="warning" @click="shipDelivery(scope.row)" v-if="scope.row.status === 1">发货</el-button>
          <el-button size="mini" type="info" @click="completeDelivery(scope.row)" v-if="scope.row.status === 2">签收</el-button>
          <el-button size="mini" type="danger" @click="deleteDelivery(scope.row)">删除</el-button>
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
      <el-form :model="deliveryForm" :rules="rules" ref="deliveryForm" label-width="100px">
        <el-form-item label="发货单编号" prop="deliveryCode">
          <el-input v-model="deliveryForm.deliveryCode" placeholder="请输入发货单编号"></el-input>
        </el-form-item>
        <el-form-item label="订单" prop="orderId">
          <el-select v-model="deliveryForm.orderId" placeholder="选择订单" filterable @change="loadOrderDetails">
            <el-option
              v-for="order in orderList"
              :key="order.id"
              :label="`${order.orderCode} - ${order.customer?.name}`"
              :value="order.id">
            </el-option>
          </el-select>
          <!-- 调试信息 -->
          <div v-if="orderList.length === 0" style="color: red; font-size: 12px; margin-top: 5px;">
            正在加载订单数据...
          </div>
          <div v-else style="color: green; font-size: 12px; margin-top: 5px;">
            已加载 {{ orderList.length }} 个订单
          </div>
        </el-form-item>
        <el-form-item label="客户" prop="customerId">
          <el-input v-model="deliveryForm.customerName" placeholder="客户名称" disabled></el-input>
        </el-form-item>
        <el-form-item label="发货日期" prop="deliveryDate">
          <el-date-picker
            v-model="deliveryForm.deliveryDate"
            type="date"
            placeholder="选择发货日期"
            value-format="yyyy-MM-dd">
          </el-date-picker>
        </el-form-item>
        <el-form-item label="预计到达" prop="expectedDate">
          <el-date-picker
            v-model="deliveryForm.expectedDate"
            type="date"
            placeholder="选择预计到达日期"
            value-format="yyyy-MM-dd">
          </el-date-picker>
        </el-form-item>
        <el-form-item label="物流公司" prop="logisticsCompany">
          <el-input v-model="deliveryForm.logisticsCompany" placeholder="请输入物流公司"></el-input>
        </el-form-item>
        <el-form-item label="运单号" prop="trackingNumber">
          <el-input v-model="deliveryForm.trackingNumber" placeholder="请输入运单号"></el-input>
        </el-form-item>
        <el-form-item label="备注" prop="remarks">
          <el-input type="textarea" v-model="deliveryForm.remarks" placeholder="请输入备注"></el-input>
        </el-form-item>
        
        <!-- 发货明细 -->
        <el-form-item label="发货明细">
          <div v-if="deliveryForm.deliveryItems.length === 0" style="text-align: center; padding: 20px; color: #909399;">
            <i class="el-icon-warning" style="font-size: 24px; margin-bottom: 10px;"></i>
            <p>请先选择包含产品明细的订单</p>
          </div>
          <el-table v-else :data="deliveryForm.deliveryItems" border style="margin-top: 10px;">
            <el-table-column label="产品" width="200">
              <template slot-scope="scope">
                <span>{{ scope.row.product?.productName || '未知产品' }}</span>
              </template>
            </el-table-column>
            <el-table-column label="订单数量" width="120">
              <template slot-scope="scope">
                <span>{{ scope.row.orderQuantity }}</span>
              </template>
            </el-table-column>
            <el-table-column label="发货数量" width="120">
              <template slot-scope="scope">
                <el-input-number v-model="scope.row.deliveryQuantity" :min="0" :max="scope.row.orderQuantity" @change="calculateTotal"></el-input-number>
              </template>
            </el-table-column>
            <el-table-column label="单价" width="120">
              <template slot-scope="scope">
                <span>¥{{ scope.row.unitPrice }}</span>
              </template>
            </el-table-column>
            <el-table-column label="小计" width="120">
              <template slot-scope="scope">
                ¥{{ scope.row.amount }}
              </template>
            </el-table-column>
          </el-table>
          
          <!-- 调试信息 -->
          <div v-if="deliveryForm.deliveryItems.length > 0" style="margin-top: 10px; padding: 10px; background: #f0f9ff; border-radius: 4px; font-size: 12px; color: #666;">
            <strong>调试信息：</strong> 已加载 {{ deliveryForm.deliveryItems.length }} 个产品明细
          </div>
        </el-form-item>
        
        <el-form-item label="总金额">
          <span style="font-size: 18px; font-weight: bold; color: #409EFF;">¥{{ deliveryForm.totalAmount }}</span>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="closeDialog">取消</el-button>
        <el-button type="primary" @click="saveDelivery" :loading="saveLoading">保存</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
export default {
  name: 'DeliveryList',
  data() {
    return {
      loading: false,
      saveLoading: false,
      dialogVisible: false,
      isEdit: false,
      currentPage: 1,
      pageSize: 10,
      total: 0,
      deliveryList: [],
      orderList: [],
      searchForm: {
        keyword: '',
        status: null
      },
      deliveryForm: {
        deliveryCode: '',
        orderId: null,
        customerId: null,
        customerName: '',
        deliveryDate: '',
        expectedDate: '',
        logisticsCompany: '',
        trackingNumber: '',
        totalAmount: 0,
        remarks: '',
        deliveryItems: []
      },
      rules: {
        deliveryCode: [
          { required: true, message: '请输入发货单编号', trigger: 'blur' }
        ],
        orderId: [
          { required: true, message: '请选择订单', trigger: 'change' }
        ],
        deliveryDate: [
          { required: true, message: '请选择发货日期', trigger: 'change' }
        ]
      }
    }
  },
  computed: {
    dialogTitle() {
      return this.isEdit ? '编辑发货单' : '新增发货单'
    }
  },
  mounted() {
    this.loadDeliveryList()
    this.loadOrderList()
  },
  methods: {
    async loadDeliveryList() {
      this.loading = true
      try {
        const response = await this.$http.get('/api/deliveries', {
          params: {
            pageNum: this.currentPage,
            pageSize: this.pageSize,
            keyword: this.searchForm.keyword,
            status: this.searchForm.status
          }
        })
        if (response.code === 200) {
          this.deliveryList = response.data.records
          this.total = response.data.total
        }
      } catch (error) {
        this.$message.error('加载发货单列表失败')
      } finally {
        this.loading = false
      }
    },
    async loadOrderList() {
      try {
        console.log('开始加载订单列表...')
        const response = await this.$http.get('/api/orders', {
          params: { pageSize: 1000 } // 加载所有订单，不限制状态
        })
        console.log('订单列表响应:', response)
        if (response.code === 200) {
          this.orderList = response.data.records
          console.log('订单列表加载成功，共', this.orderList.length, '个订单')
        } else {
          console.error('订单列表返回错误:', response)
        }
      } catch (error) {
        console.error('加载订单列表失败:', error)
        this.$message.error('加载订单列表失败')
      }
    },
    async loadOrderDetails(orderId) {
      if (!orderId) return
      
      try {
        const response = await this.$http.get(`/api/orders/${orderId}`)
        if (response.code === 200) {
          const order = response.data
          this.deliveryForm.customerId = order.customerId
          this.deliveryForm.customerName = order.customer?.name
          
          // 检查订单是否有明细
          if (!order.orderItems || order.orderItems.length === 0) {
            this.$message.warning('该订单没有产品明细，无法创建发货单')
            this.deliveryForm.orderId = null // 清空订单选择
            this.deliveryForm.deliveryItems = []
            this.deliveryForm.totalAmount = 0
            return
          }
          
          // 转换订单明细为发货明细
          this.deliveryForm.deliveryItems = order.orderItems.map(item => ({
            productId: item.productId,
            product: item.product,
            orderQuantity: item.quantity,
            deliveryQuantity: item.quantity, // 默认发货数量等于订单数量
            unitPrice: item.unitPrice,
            amount: item.quantity * item.unitPrice
          }))
          
          this.calculateTotal()
          
          // 显示成功提示
          this.$message.success(`已加载订单明细，共 ${order.orderItems.length} 个产品`)
        }
      } catch (error) {
        this.$message.error('加载订单详情失败')
        console.error('加载订单详情失败:', error)
      }
    },
    search() {
      this.currentPage = 1
      this.loadDeliveryList()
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
      this.loadDeliveryList()
    },
    handleSizeChange(size) {
      this.pageSize = size
      this.currentPage = 1
      this.loadDeliveryList()
    },
    async showCreateDialog() {
      this.isEdit = false
      this.deliveryForm = {
        deliveryCode: '',
        orderId: null,
        customerId: null,
        customerName: '',
        deliveryDate: '',
        expectedDate: '',
        logisticsCompany: '',
        trackingNumber: '',
        totalAmount: 0,
        remarks: '',
        deliveryItems: []
      }
      this.dialogVisible = true
      // 确保订单数据已加载
      if (this.orderList.length === 0) {
        await this.loadOrderList()
      }
    },
    showEditDialog(row) {
      this.isEdit = true
      this.deliveryForm = { ...row }
      this.dialogVisible = true
    },
    closeDialog() {
      this.dialogVisible = false
      this.$refs.deliveryForm.resetFields()
    },
    calculateTotal() {
      this.deliveryForm.totalAmount = this.deliveryForm.deliveryItems.reduce((sum, item) => {
        item.amount = item.deliveryQuantity * item.unitPrice
        return sum + item.amount
      }, 0)
    },
    async saveDelivery() {
      this.$refs.deliveryForm.validate(async (valid) => {
        if (valid) {
          // 验证发货明细
          if (!this.deliveryForm.deliveryItems || this.deliveryForm.deliveryItems.length === 0) {
            this.$message.error('发货明细不能为空，请先选择包含产品明细的订单')
            return
          }
          
          this.saveLoading = true
          try {
            // 转换发货明细字段名，确保与后端实体类匹配
            const deliveryData = {
              ...this.deliveryForm,
              deliveryItems: this.deliveryForm.deliveryItems.map(item => ({
                productId: item.productId,
                quantity: item.deliveryQuantity, // 将deliveryQuantity映射为quantity
                remarks: item.remarks
              }))
            }
            
            const url = this.isEdit ? `/api/deliveries/${this.deliveryForm.id}` : '/api/deliveries'
            const method = this.isEdit ? 'put' : 'post'
            const response = await this.$http[method](url, deliveryData)
            console.log('保存发货单响应:', response)
            if (response.code === 200) {
              this.$message.success(this.isEdit ? '更新成功' : '创建成功')
              // 关闭对话框
              this.closeDialog()
              // 重新加载发货单列表
              await this.loadDeliveryList()
            } else {
              this.$message.error(response.message || '保存失败')
            }
          } catch (error) {
            console.error('保存发货单错误:', error)
            this.$message.error('保存失败')
          } finally {
            this.saveLoading = false
          }
        }
      })
    },
    async deleteDelivery(row) {
      this.$confirm('确定要删除这个发货单吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(async () => {
        try {
          const response = await this.$http.delete(`/api/deliveries/${row.id}`)
          if (response.code === 200) {
            this.$message.success('删除成功')
            this.loadDeliveryList()
          }
        } catch (error) {
          this.$message.error('删除失败')
        }
      })
    },
    async confirmDelivery(row) {
      try {
        const response = await this.$http.post(`/api/deliveries/${row.id}/confirm`)
        if (response.code === 200) {
          this.$message.success('发货单确认成功')
          this.loadDeliveryList()
        }
      } catch (error) {
        this.$message.error('发货单确认失败')
      }
    },
    async shipDelivery(row) {
      try {
        const response = await this.$http.post(`/api/deliveries/${row.id}/ship`)
        if (response.code === 200) {
          this.$message.success('发货成功')
          this.loadDeliveryList()
        }
      } catch (error) {
        this.$message.error('发货失败')
      }
    },
    async completeDelivery(row) {
      try {
        const response = await this.$http.post(`/api/deliveries/${row.id}/complete`)
        if (response.code === 200) {
          this.$message.success('签收成功')
          this.loadDeliveryList()
        }
      } catch (error) {
        this.$message.error('签收失败')
      }
    },
    getStatusType(status) {
      const types = {
        0: 'info',
        1: 'warning',
        2: 'primary',
        3: 'success'
      }
      return types[status] || 'info'
    },
    getStatusText(status) {
      const texts = {
        0: '草稿',
        1: '已确认',
        2: '已发货',
        3: '已签收'
      }
      return texts[status] || '未知'
    }
  }
}
</script>

<style scoped>
.delivery-list {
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