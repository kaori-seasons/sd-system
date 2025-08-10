<template>
  <div class="order-list">
    <div class="page-header">
      <h2>订单管理</h2>
      <el-button type="primary" @click="showCreateDialog">新增订单</el-button>
    </div>

    <!-- 搜索栏 -->
    <div class="search-bar">
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="关键词">
          <el-input v-model="searchForm.keyword" placeholder="订单编号/客户名称" clearable></el-input>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="选择状态" clearable>
            <el-option label="草稿" :value="0"></el-option>
            <el-option label="已确认" :value="1"></el-option>
            <el-option label="生产中" :value="2"></el-option>
            <el-option label="已完成" :value="3"></el-option>
            <el-option label="已发货" :value="4"></el-option>
            <el-option label="已完成" :value="5"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="search">搜索</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <!-- 订单列表 -->
    <el-table :data="orderList" v-loading="loading" border>
      <el-table-column prop="orderCode" label="订单编号" width="150"></el-table-column>
      <el-table-column prop="customer.name" label="客户名称" width="150"></el-table-column>
      <el-table-column prop="orderDate" label="订单日期" width="120"></el-table-column>
      <el-table-column prop="deliveryDate" label="交货日期" width="120"></el-table-column>
      <el-table-column prop="totalAmount" label="订单金额" width="120">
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
      <el-table-column prop="remarks" label="备注" show-overflow-tooltip></el-table-column>
      <el-table-column prop="createdTime" label="创建时间" width="160"></el-table-column>
      <el-table-column label="操作" width="200" fixed="right">
        <template slot-scope="scope">
          <el-button size="mini" @click="showEditDialog(scope.row)">编辑</el-button>
          <el-button size="mini" type="success" @click="confirmOrder(scope.row)" v-if="scope.row.status === 0">确认</el-button>
          <el-button size="mini" type="warning" @click="startProduction(scope.row)" v-if="scope.row.status === 1">开始生产</el-button>
          <el-button size="mini" type="info" @click="completeOrder(scope.row)" v-if="scope.row.status === 2">完成</el-button>
          <el-button size="mini" type="danger" @click="deleteOrder(scope.row)">删除</el-button>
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
    <el-dialog :title="dialogTitle" :visible.sync="dialogVisible" width="800px" :close-on-click-modal="false">
      <el-form :model="orderForm" :rules="rules" ref="orderForm" label-width="100px">
        <el-form-item label="订单编号" prop="orderCode">
          <el-input v-model="orderForm.orderCode" placeholder="请输入订单编号"></el-input>
        </el-form-item>
        <el-form-item label="客户" prop="customerId">
          <el-select v-model="orderForm.customerId" placeholder="选择客户" filterable>
            <el-option
              v-for="customer in customerList"
              :key="customer.id"
              :label="customer.name"
              :value="customer.id">
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="订单日期" prop="orderDate">
          <el-date-picker
            v-model="orderForm.orderDate"
            type="date"
            placeholder="选择订单日期"
            value-format="yyyy-MM-dd">
          </el-date-picker>
        </el-form-item>
        <el-form-item label="交货日期" prop="deliveryDate">
          <el-date-picker
            v-model="orderForm.deliveryDate"
            type="date"
            placeholder="选择交货日期"
            value-format="yyyy-MM-dd">
          </el-date-picker>
        </el-form-item>
        <el-form-item label="备注" prop="remarks">
          <el-input type="textarea" v-model="orderForm.remarks" placeholder="请输入备注"></el-input>
        </el-form-item>
        
        <!-- 订单明细 -->
        <el-form-item label="订单明细">
          <el-button type="primary" size="mini" @click="addOrderItem">添加产品</el-button>
          <el-table :data="orderForm.orderItems" border style="margin-top: 10px;">
            <el-table-column label="产品" width="200">
              <template slot-scope="scope">
                <el-select v-model="scope.row.productId" placeholder="选择产品" @change="updateItemAmount(scope.$index)">
                  <el-option
                    v-for="product in productList"
                    :key="product.id"
                    :label="product.name"
                    :value="product.id">
                  </el-option>
                </el-select>
              </template>
            </el-table-column>
            <el-table-column label="数量" width="120">
              <template slot-scope="scope">
                <el-input-number v-model="scope.row.quantity" :min="1" @change="updateItemAmount(scope.$index)"></el-input-number>
              </template>
            </el-table-column>
            <el-table-column label="单价" width="120">
              <template slot-scope="scope">
                <el-input-number v-model="scope.row.unitPrice" :precision="2" :step="0.01" :min="0" @change="updateItemAmount(scope.$index)"></el-input-number>
              </template>
            </el-table-column>
            <el-table-column label="小计" width="120">
              <template slot-scope="scope">
                ¥{{ scope.row.amount }}
              </template>
            </el-table-column>
            <el-table-column label="操作" width="80">
              <template slot-scope="scope">
                <el-button type="danger" size="mini" @click="removeOrderItem(scope.$index)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-form-item>
        
        <el-form-item label="总金额">
          <span style="font-size: 18px; font-weight: bold; color: #409EFF;">¥{{ orderForm.totalAmount }}</span>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="closeDialog">取消</el-button>
        <el-button type="primary" @click="saveOrder" :loading="saveLoading">保存</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
export default {
  name: 'OrderList',
  data() {
    return {
      loading: false,
      saveLoading: false,
      dialogVisible: false,
      isEdit: false,
      currentPage: 1,
      pageSize: 10,
      total: 0,
      orderList: [],
      customerList: [],
      productList: [],
      searchForm: {
        keyword: '',
        status: null
      },
      orderForm: {
        orderCode: '',
        customerId: null,
        orderDate: '',
        deliveryDate: '',
        totalAmount: 0,
        remarks: '',
        orderItems: []
      },
      rules: {
        orderCode: [
          { required: true, message: '请输入订单编号', trigger: 'blur' }
        ],
        customerId: [
          { required: true, message: '请选择客户', trigger: 'change' }
        ],
        orderDate: [
          { required: true, message: '请选择订单日期', trigger: 'change' }
        ]
      }
    }
  },
  computed: {
    dialogTitle() {
      return this.isEdit ? '编辑订单' : '新增订单'
    }
  },
  mounted() {
    this.loadOrderList()
    this.loadCustomerList()
    this.loadProductList()
  },
  methods: {
    async loadOrderList() {
      this.loading = true
      try {
        const response = await this.$http.get('/api/orders', {
          params: {
            pageNum: this.currentPage,
            pageSize: this.pageSize,
            keyword: this.searchForm.keyword,
            status: this.searchForm.status
          }
        })
        if (response.code === 200) {
          this.orderList = response.data.records
          this.total = response.data.total
        }
      } catch (error) {
        this.$message.error('加载订单列表失败')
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
    async loadProductList() {
      try {
        const response = await this.$http.get('/api/products', {
          params: { pageSize: 1000 }
        })
        if (response.code === 200) {
          this.productList = response.data.records
        }
      } catch (error) {
        this.$message.error('加载产品列表失败')
      }
    },
    search() {
      this.currentPage = 1
      this.loadOrderList()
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
      this.loadOrderList()
    },
    handleSizeChange(size) {
      this.pageSize = size
      this.currentPage = 1
      this.loadOrderList()
    },
    showCreateDialog() {
      this.isEdit = false
      this.orderForm = {
        orderCode: '',
        customerId: null,
        orderDate: '',
        deliveryDate: '',
        totalAmount: 0,
        remarks: '',
        orderItems: []
      }
      this.dialogVisible = true
    },
    showEditDialog(row) {
      this.isEdit = true
      this.orderForm = { ...row }
      this.dialogVisible = true
    },
    closeDialog() {
      this.dialogVisible = false
      this.$refs.orderForm.resetFields()
    },
    addOrderItem() {
      this.orderForm.orderItems.push({
        productId: null,
        quantity: 1,
        unitPrice: 0,
        amount: 0
      })
    },
    removeOrderItem(index) {
      this.orderForm.orderItems.splice(index, 1)
      this.calculateTotal()
    },
    updateItemAmount(index) {
      const item = this.orderForm.orderItems[index]
      if (item.quantity && item.unitPrice) {
        item.amount = item.quantity * item.unitPrice
        this.calculateTotal()
      }
    },
    calculateTotal() {
      this.orderForm.totalAmount = this.orderForm.orderItems.reduce((sum, item) => {
        return sum + (item.amount || 0)
      }, 0)
    },
    async saveOrder() {
      this.$refs.orderForm.validate(async (valid) => {
        if (valid) {
          if (this.orderForm.orderItems.length === 0) {
            this.$message.warning('请至少添加一个产品')
            return
          }
          
          this.saveLoading = true
          try {
            const url = this.isEdit ? `/api/orders/${this.orderForm.id}` : '/api/orders'
            const method = this.isEdit ? 'put' : 'post'
            const response = await this.$http[method](url, this.orderForm)
            console.log('保存订单响应:', response)
            if (response.code === 200) {
              this.$message.success(this.isEdit ? '更新成功' : '创建成功')
              // 关闭对话框
              this.closeDialog()
              // 重新加载订单列表
              await this.loadOrderList()
            } else {
              this.$message.error(response.message || '保存失败')
            }
          } catch (error) {
            console.error('保存订单错误:', error)
            this.$message.error('保存失败')
          } finally {
            this.saveLoading = false
          }
        }
      })
    },
    async deleteOrder(row) {
      this.$confirm('确定要删除这个订单吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(async () => {
        try {
          const response = await this.$http.delete(`/api/orders/${row.id}`)
          if (response.code === 200) {
            this.$message.success('删除成功')
            this.loadOrderList()
          }
        } catch (error) {
          this.$message.error('删除失败')
        }
      })
    },
    async confirmOrder(row) {
      try {
        const response = await this.$http.post(`/api/orders/${row.id}/confirm`)
        if (response.code === 200) {
          this.$message.success('订单确认成功')
          this.loadOrderList()
        }
      } catch (error) {
        this.$message.error('订单确认失败')
      }
    },
    async startProduction(row) {
      try {
        const response = await this.$http.post(`/api/orders/${row.id}/start-production`)
        if (response.code === 200) {
          this.$message.success('开始生产成功')
          this.loadOrderList()
        }
      } catch (error) {
        this.$message.error('开始生产失败')
      }
    },
    async completeOrder(row) {
      try {
        const response = await this.$http.post(`/api/orders/${row.id}/complete`)
        if (response.code === 200) {
          this.$message.success('订单完成成功')
          this.loadOrderList()
        }
      } catch (error) {
        this.$message.error('订单完成失败')
      }
    },
    getStatusType(status) {
      const types = {
        0: 'info',
        1: 'warning',
        2: 'primary',
        3: 'success',
        4: 'success',
        5: 'success'
      }
      return types[status] || 'info'
    },
    getStatusText(status) {
      const texts = {
        0: '草稿',
        1: '已确认',
        2: '生产中',
        3: '已完成',
        4: '已发货',
        5: '已完成'
      }
      return texts[status] || '未知'
    }
  }
}
</script>

<style scoped>
.order-list {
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