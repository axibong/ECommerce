/**
 * 表配置信息
 * 包含表字段、依赖关系等信息
 */

// 表依赖关系映射
export const TABLE_DEPENDENCIES = {
  users: [],
  categories: [],
  products: ['categories'],
  addresses: ['users'],
  cart: ['users', 'products'],
  orders: ['users', 'addresses'],
  order_items: ['orders', 'products'],
  payments: ['orders']
}

// 表字段配置
export const TABLE_FIELDS = {
  users: [
    { name: 'username', label: '用户名', type: 'string' },
    { name: 'password', label: '密码', type: 'string' },
    { name: 'nickname', label: '昵称', type: 'string' },
    { name: 'email', label: '邮箱', type: 'string' },
    { name: 'phone', label: '手机号', type: 'string' },
    { name: 'avatar', label: '头像URL', type: 'string' },
    { name: 'gender', label: '性别', type: 'enum' },
    { name: 'birthday', label: '生日', type: 'date' },
    { name: 'status', label: '状态', type: 'enum' },
    { name: 'registerTime', label: '注册时间', type: 'datetime' },
    { name: 'lastLoginTime', label: '最后登录时间', type: 'datetime' }
  ],
  categories: [
    { name: 'name', label: '分类名称', type: 'string' },
    { name: 'parentId', label: '父分类ID', type: 'number' },
    { name: 'level', label: '分类级别', type: 'number' },
    { name: 'sortOrder', label: '排序', type: 'number' },
    { name: 'icon', label: '图标', type: 'string' },
    { name: 'description', label: '描述', type: 'string' },
    { name: 'status', label: '状态', type: 'enum' }
  ],
  products: [
    { name: 'name', label: '商品名称', type: 'string' },
    { name: 'categoryId', label: '分类ID', type: 'number' },
    { name: 'brand', label: '品牌', type: 'string' },
    { name: 'price', label: '价格', type: 'number' },
    { name: 'originalPrice', label: '原价', type: 'number' },
    { name: 'stock', label: '库存', type: 'number' },
    { name: 'sales', label: '销量', type: 'number' },
    { name: 'image', label: '主图', type: 'string' },
    { name: 'images', label: '图片列表', type: 'string' },
    { name: 'description', label: '描述', type: 'string' },
    { name: 'detail', label: '详情', type: 'string' },
    { name: 'status', label: '状态', type: 'enum' }
  ],
  addresses: [
    { name: 'userId', label: '用户ID', type: 'number' },
    { name: 'receiverName', label: '收货人姓名', type: 'string' },
    { name: 'receiverPhone', label: '收货人电话', type: 'string' },
    { name: 'province', label: '省份', type: 'string' },
    { name: 'city', label: '城市', type: 'string' },
    { name: 'district', label: '区县', type: 'string' },
    { name: 'detailAddress', label: '详细地址', type: 'string' },
    { name: 'postalCode', label: '邮编', type: 'string' },
    { name: 'isDefault', label: '是否默认', type: 'enum' }
  ],
  cart: [
    { name: 'userId', label: '用户ID', type: 'number' },
    { name: 'productId', label: '商品ID', type: 'number' },
    { name: 'quantity', label: '数量', type: 'number' }
  ],
  orders: [
    { name: 'orderNo', label: '订单号', type: 'string' },
    { name: 'userId', label: '用户ID', type: 'number' },
    { name: 'addressId', label: '地址ID', type: 'number' },
    { name: 'totalAmount', label: '总金额', type: 'number' },
    { name: 'discountAmount', label: '折扣金额', type: 'number' },
    { name: 'payAmount', label: '支付金额', type: 'number' },
    { name: 'paymentMethod', label: '支付方式', type: 'enum' },
    { name: 'paymentStatus', label: '支付状态', type: 'enum' },
    { name: 'orderStatus', label: '订单状态', type: 'enum' },
    { name: 'remark', label: '备注', type: 'string' }
  ],
  order_items: [
    { name: 'orderId', label: '订单ID', type: 'number' },
    { name: 'productId', label: '商品ID', type: 'number' },
    { name: 'productName', label: '商品名称', type: 'string' },
    { name: 'productImage', label: '商品图片', type: 'string' },
    { name: 'price', label: '价格', type: 'number' },
    { name: 'quantity', label: '数量', type: 'number' },
    { name: 'subtotal', label: '小计', type: 'number' }
  ],
  payments: [
    { name: 'orderId', label: '订单ID', type: 'number' },
    { name: 'paymentNo', label: '支付单号', type: 'string' },
    { name: 'paymentMethod', label: '支付方式', type: 'enum' },
    { name: 'amount', label: '金额', type: 'number' },
    { name: 'status', label: '支付状态', type: 'enum' },
    { name: 'payTime', label: '支付时间', type: 'datetime' }
  ]
}

// 随机类型选项
export const RANDOM_TYPES = [
  { value: 'chinese_name', label: '中文姓名' },
  { value: 'phone', label: '手机号' },
  { value: 'email', label: '邮箱' },
  { value: 'address', label: '地址' },
  { value: 'date', label: '日期' },
  { value: 'datetime', label: '日期时间' },
  { value: 'number', label: '数字(1-1000)' },
  { value: 'price', label: '价格(10-10000)' }
]

// 获取表的依赖关系描述
export const getDependencyDescription = (tableName) => {
  const deps = TABLE_DEPENDENCIES[tableName] || []
  if (deps.length === 0) {
    return '无依赖关系'
  }
  return `依赖表: ${deps.join(', ')}`
}

// 获取表的字段列表
export const getTableFields = (tableName) => {
  return TABLE_FIELDS[tableName] || []
}

// 获取表的依赖关系列表
export const getDependencies = (tableName) => {
  return TABLE_DEPENDENCIES[tableName] || []
}

// 表中文名称映射
export const TABLE_LABELS = {
  users: '用户表',
  categories: '分类表',
  products: '商品表',
  addresses: '地址表',
  cart: '购物车表',
  orders: '订单表',
  order_items: '订单详情表',
  payments: '支付记录表'
}

