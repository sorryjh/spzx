# 粘土风格电商 H5 技术架构文档

## 1. 架构设计

```mermaid
graph TB
    subgraph "前端 (Vue 3 SPA)"
        A["Vue 3 + Vite"] --> B["Vue Router 4"]
        A --> C["Pinia 状态管理"]
        A --> D["Axios HTTP 客户端"]
        A --> E["Vant 4 组件库"]
        A --> F["自定义粘土样式系统"]
    end
    subgraph "后端 API (已有)"
        G["API Gateway :8500"]
        H["service-product :8511"]
        I["service-user :8512"]
        J["service-order"]
        K["service-cart"]
    end
    D -->|"Axios 拦截器 + Token"| G
    G --> H
    G --> I
    G --> J
    G --> K
```

## 2. 技术描述
- **前端框架**：Vue 3.4 + Composition API + TypeScript
- **构建工具**：Vite 5
- **UI 组件库**：Vant 4（二次封装为粘土风格）
- **状态管理**：Pinia
- **路由**：Vue Router 4
- **HTTP 客户端**：Axios（请求/响应拦截器封装）
- **CSS 方案**：原生 CSS 变量 + 粘土风格自定义样式系统
- **动画**：CSS3 transition/animation
- **初始化工具**：`npm create vite@latest`
- **后端 API**：复用 SPZX 已有微服务接口（通过网关 :8500 访问）

## 3. 路由定义

| 路由 | 页面 | 认证要求 |
|------|------|---------|
| `/` | 首页 | 无需登录 |
| `/category` | 分类页 | 无需登录 |
| `/product/list` | 商品列表 | 无需登录 |
| `/product/:skuId` | 商品详情 | 无需登录 |
| `/cart` | 购物车 | 需登录 |
| `/order/confirm` | 确认订单 | 需登录 |
| `/order/list` | 订单列表 | 需登录 |
| `/order/:orderId` | 订单详情 | 需登录 |
| `/login` | 登录页 | 无需登录 |
| `/register` | 注册页 | 无需登录 |
| `/user` | 个人中心 | 需登录 |
| `/user/address` | 地址管理 | 需登录 |

## 4. API 定义

### 4.1 公共接口
| 接口 | 方法 | 路径 | 说明 |
|------|------|------|------|
| 首页数据 | GET | `/api/product/index` | 返回分类列表 + 热销 SKU |
| 商品列表 | GET | `/api/product/{page}/{limit}` | 分页查询，支持分类/品牌/关键词筛选 |
| 商品详情 | GET | `/api/product/sku/{skuId}` | 返回 ProductItemVo |
| 分类树 | GET | `/api/product/category/findCategoryTree` | 返回三级分类 |
| 品牌列表 | GET | `/api/product/brand/findAll` | 返回全部品牌 |

### 4.2 用户接口
| 接口 | 方法 | 路径 | 说明 |
|------|------|------|------|
| 登录 | POST | `/api/user/userInfo/login` | 返回 token |
| 注册 | POST | `/api/user/userInfo/register` | 新用户注册 |
| 短信验证码 | GET | `/api/user/sms/sendCode/{phone}` | 发送验证码 |
| 当前用户 | GET | `/api/user/userInfo/auth/getCurrentUserInfo` | 获取登录用户信息 |

### 4.3 购物车接口（需认证）
| 接口 | 方法 | 路径 | 说明 |
|------|------|------|------|
| 加入购物车 | GET | `/api/order/cart/auth/addToCart/{skuId}/{skuNum}` | 添加商品 |
| 购物车列表 | GET | `/api/order/cart/auth/cartList` | 获取购物车 |
| 删除商品 | DELETE | `/api/order/cart/auth/deleteCart/{skuId}` | 删除单个 |
| 单选切换 | GET | `/api/order/cart/auth/checkCart/{skuId}/{isChecked}` | 选中/取消 |
| 全选切换 | GET | `/api/order/cart/auth/allCheckCart/{isChecked}` | 全选/取消 |
| 清空购物车 | GET | `/api/order/cart/auth/clearCart` | 清空 |
| 获取选中 | GET | `/api/order/cart/auth/getAllCkecked` | 获取已选中商品 |
| 删除已选 | DELETE | `/api/order/cart/auth/deleteChecked` | 删除已选中 |

### 4.4 订单接口（需认证）
| 接口 | 方法 | 路径 | 说明 |
|------|------|------|------|
| 确认下单 | GET | `/api/order/orderInfo/auth/trade` | 获取待确认商品 |
| 提交订单 | POST | `/api/order/orderInfo/auth/submitOrder` | 提交订单 |
| 订单详情 | GET | `/api/order/orderInfo/auth/{orderId}` | 获取订单信息 |
| 立即购买 | GET | `/api/order/orderInfo/auth/buy/{skuId}` | 立即购买 |
| 订单列表 | GET | `/api/order/orderInfo/auth/{page}/{limit}` | 分页，支持状态筛选 |

### 4.5 地址接口（需认证）
| 接口 | 方法 | 路径 | 说明 |
|------|------|------|------|
| 地址列表 | GET | `/api/user/userAddress/auth/findUserAddressList` | 获取用户地址 |
| 添加地址 | POST | `/api/user/userAddress/auth/save` | 新增地址 |
| 修改地址 | PUT | `/api/user/userAddress/auth/update` | 修改地址 |
| 删除地址 | DELETE | `/api/user/userAddress/auth/delete/{id}` | 删除地址 |

## 5. 数据模型

### 5.1 ProductItemVo（商品详情）
```typescript
interface ProductItemVo {
  productSku: ProductSku
  product: Product
  sliderUrlList: string[]
  detailsImageUrlList: string[]
  specValueList: SpecValue[]
  skuSpecValueMap: Record<string, number>
}

interface ProductSku {
  id: number
  skuCode: string
  skuName: string
  productId: number
  thumbImg: string
  salePrice: number
  marketPrice: number
  saleNum: number
  stock: number
  skuSpec: string
}

interface Product {
  id: number
  name: number
  brandId: number
  category1Id: number
  category2Id: number
  category3Id: number
  unitName: string
  sliderUrls: string
  specValue: string
  status: number
  auditStatus: number
}
```

### 5.2 CartInfo（购物车）
```typescript
interface CartInfo {
  id: number
  userId: number
  skuId: number
  cartPrice: number
  skuNum: number
  imgUrl: string
  skuName: string
  isChecked: number
}
```

### 5.3 OrderInfoDto（提交订单）
```typescript
interface OrderInfoDto {
  userAddressId: number
  feightFee: number
  remark: string
  orderItemList: OrderItem[]
}

interface OrderItem {
  skuId: number
  skuName: string
  thumbImg: string
  skuPrice: number
  skuNum: number
}
```

## 6. 项目目录结构

```
spzx-h5/
├── index.html
├── vite.config.ts
├── tsconfig.json
├── package.json
├── public/
│   └── favicon.ico
└── src/
    ├── main.ts
    ├── App.vue
    ├── api/                     # API 请求封装
    │   ├── index.ts             # Axios 实例配置
    │   ├── product.ts           # 商品相关 API
    │   ├── user.ts              # 用户相关 API
    │   ├── cart.ts              # 购物车相关 API
    │   ├── order.ts             # 订单相关 API
    │   └── address.ts           # 地址相关 API
    ├── router/
    │   └── index.ts             # 路由配置
    ├── store/
    │   ├── user.ts              # 用户状态
    │   ├── cart.ts              # 购物车状态
    │   └── index.ts             # Store 入口
    ├── composables/
    │   ├── useAuth.ts           # 认证相关逻辑
    │   └── useClayAnimation.ts  # 粘土动画逻辑
    ├── utils/
    │   └── index.ts             # 工具函数
    ├── styles/
    │   ├── variables.css        # CSS 变量（粘土色彩系统）
    │   ├── clay.css             # 粘土风格基础样式
    │   ├── animation.css        # 粘土动画样式
    │   └── global.css           # 全局样式
    ├── components/
    │   ├── ClayButton.vue       # 粘土按钮
    │   ├── ClayCard.vue         # 粘土卡片
    │   ├── ClayInput.vue        # 粘土输入框
    │   ├── ClayTag.vue          # 粘土标签
    │   ├── ClayToast.vue        # 粘土弹窗
    │   ├── NavBar.vue           # 顶部导航
    │   ├── TabBar.vue           # 底部标签栏
    │   ├── ProductCard.vue      # 商品卡片
    │   ├── SkuSelector.vue      # SKU 规格选择器
    │   ├── CartItem.vue         # 购物车商品项
    │   ├── OrderCard.vue        # 订单卡片
    │   ├── AddressCard.vue      # 地址卡片
    │   └── EmptyState.vue       # 空状态插画
    └── views/
        ├── Home.vue             # 首页
        ├── Category.vue         # 分类页
        ├── ProductList.vue      # 商品列表
        ├── ProductDetail.vue    # 商品详情
        ├── Cart.vue             # 购物车
        ├── OrderConfirm.vue     # 确认订单
        ├── OrderList.vue        # 订单列表
        ├── OrderDetail.vue      # 订单详情
        ├── Login.vue            # 登录
        ├── Register.vue         # 注册
        ├── Profile.vue          # 个人中心
        └── Address.vue          # 地址管理
```
