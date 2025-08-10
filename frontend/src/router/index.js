import Vue from 'vue'
import VueRouter from 'vue-router'
import Layout from '@/components/Layout.vue'
import Login from '@/views/Login.vue'

// 页面组件
import Dashboard from '@/views/dashboard/Dashboard.vue'
import CustomerList from '@/views/customer/CustomerList.vue'
import CustomerForm from '@/views/customer/CustomerForm.vue'
import ProductList from '@/views/product/ProductList.vue'
import ProductForm from '@/views/product/ProductForm.vue'
import InquiryList from '@/views/inquiry/InquiryList.vue'
import InquiryForm from '@/views/inquiry/InquiryForm.vue'
import InquiryView from '@/views/inquiry/InquiryView.vue'
import InventoryList from '@/views/inventory/InventoryList.vue'
import InventoryForm from '@/views/inventory/InventoryForm.vue'
import QuotationList from '@/views/quotation/QuotationList.vue'
import QuotationForm from '@/views/quotation/QuotationForm.vue'
import QuotationView from '@/views/quotation/QuotationView.vue'
import AuditLogList from '@/views/audit/AuditLogList.vue'
import OrderList from '@/views/order/OrderList.vue'
import OrderView from '@/views/order/OrderView.vue'
import DeliveryList from '@/views/delivery/DeliveryList.vue'
import InvoiceList from '@/views/invoice/InvoiceList.vue'
import PaymentList from '@/views/payment/PaymentList.vue'


Vue.use(VueRouter)

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: Login,
    meta: { title: '登录' }
  },
  {
    path: '/',
    redirect: '/login'
  },
  {
    path: '/dashboard',
    component: Layout,
    children: [
      {
        path: '/dashboard',
        name: 'Dashboard',
        component: Dashboard,
        meta: { title: '仪表板' }
      },
      {
        path: '/customers',
        name: 'CustomerList',
        component: CustomerList,
        meta: { title: '客户管理' }
      },
      {
        path: '/customers/create',
        name: 'CustomerCreate',
        component: CustomerForm,
        meta: { title: '创建客户' }
      },
      {
        path: '/customers/edit/:id',
        name: 'CustomerEdit',
        component: CustomerForm,
        meta: { title: '编辑客户' }
      },
      {
        path: '/products',
        name: 'ProductList',
        component: ProductList,
        meta: { title: '产品管理' }
      },
      {
        path: '/products/create',
        name: 'ProductCreate',
        component: ProductForm,
        meta: { title: '创建产品' }
      },
      {
        path: '/products/edit/:id',
        name: 'ProductEdit',
        component: ProductForm,
        meta: { title: '编辑产品' }
      },
      {
        path: '/inquiries',
        name: 'InquiryList',
        component: InquiryList,
        meta: { title: '询价管理' }
      },
      {
        path: '/inquiries/create',
        name: 'InquiryCreate',
        component: InquiryForm,
        meta: { title: '新增询价' }
      },
      {
        path: '/inquiries/edit/:id',
        name: 'InquiryEdit',
        component: InquiryForm,
        meta: { title: '编辑询价' }
      },
      {
        path: '/inquiries/view/:id',
        name: 'InquiryView',
        component: InquiryView,
        meta: { title: '询价详情' }
      },
      {
        path: '/inventory',
        name: 'InventoryList',
        component: InventoryList,
        meta: { title: '库存管理' }
      },
      {
        path: '/inventory/create',
        name: 'InventoryCreate',
        component: InventoryForm,
        meta: { title: '新增库存' }
      },
      {
        path: '/inventory/edit/:id',
        name: 'InventoryEdit',
        component: InventoryForm,
        meta: { title: '编辑库存' }
      },
      {
        path: '/quotations',
        name: 'QuotationList',
        component: QuotationList,
        meta: { title: '报价管理' }
      },
      {
        path: '/quotations/create',
        name: 'QuotationCreate',
        component: QuotationForm,
        meta: { title: '新增报价' }
      },
      {
        path: '/quotations/edit/:id',
        name: 'QuotationEdit',
        component: QuotationForm,
        meta: { title: '编辑报价' }
      },
      {
        path: '/quotations/view/:id',
        name: 'QuotationView',
        component: QuotationView,
        meta: { title: '报价详情' }
      },
      {
        path: '/audit-logs',
        name: 'AuditLogList',
        component: AuditLogList,
        meta: { title: '审计日志' }
      },
      {
        path: '/orders',
        name: 'OrderList',
        component: OrderList,
        meta: { title: '订单管理' }
      },
      {
        path: '/orders/view/:id',
        name: 'OrderView',
        component: OrderView,
        meta: { title: '订单详情' }
      },
      {
        path: '/deliveries',
        name: 'DeliveryList',
        component: DeliveryList,
        meta: { title: '发货管理' }
      },
      {
        path: '/invoices',
        name: 'InvoiceList',
        component: InvoiceList,
        meta: { title: '发票管理' }
      },
      {
        path: '/payments',
        name: 'PaymentList',
        component: PaymentList,
        meta: { title: '付款管理' }
      },

    ]
  }
]

const router = new VueRouter({
  mode: 'hash',
  base: process.env.BASE_URL,
  routes
})

// 路由守卫
router.beforeEach((to, from, next) => {
  console.log('路由守卫触发:', to.path) // 添加调试日志
  const token = localStorage.getItem('token')
  console.log('当前token:', token) // 添加调试日志
  
  // 白名单路由，不需要登录
  const whiteList = ['/login']
  
  if (whiteList.includes(to.path)) {
    // 访问登录页
    if (token) {
      // 已登录，重定向到首页
      console.log('已登录，重定向到dashboard')
      next('/dashboard')
    } else {
      // 未登录，允许访问登录页
      console.log('未登录，允许访问登录页')
      next()
    }
  } else {
    // 访问其他页面
    if (token) {
      // 已登录，允许访问
      console.log('已登录，允许访问:', to.path)
      next()
    } else {
      // 未登录，重定向到登录页
      console.log('未登录，重定向到登录页')
      next('/login')
    }
  }
})

export default router