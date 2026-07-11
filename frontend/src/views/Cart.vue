<template>
  <div class="cart-container">
    <h2>购物车</h2>
    
    <!-- 购物车商品列表 -->
    <div class="cart-items" v-if="cartItems.length > 0">
      <div class="cart-item" v-for="item in cartItems" :key="item.id">
          <div class="item-checkbox">
            <input type="checkbox" v-model="item.selected">
          </div>
          <div class="item-image">
            <img :src="imgSrc(item.image)" :alt="item.productName">
          </div>
          <div class="item-info">
            <h3>{{ item.productName }}</h3>
            <p class="item-price">¥{{ item.price }}</p>
          </div>
        <div class="item-quantity">
          <button @click="decreaseQuantity(item)" :disabled="item.quantity <= 1">-</button>
          <span>{{ item.quantity }}</span>
          <button @click="increaseQuantity(item)" :disabled="item.quantity >= item.stock">+</button>
          <span class="stock-tip">仅剩{{ item.stock }}件</span>
        </div>
        <div class="item-subtotal">
          ¥{{ (item.price * item.quantity).toFixed(2) }}
        </div>
        <div class="item-action">
          <button class="btn delete-btn" @click="deleteCartItem(item.id)">删除</button>
        </div>
      </div>
    </div>
    
    <!-- 空购物车提示 -->
    <div class="empty-cart" v-else>
      <img src="https://picsum.photos/200/200?text=Empty" alt="空购物车">
      <p>购物车空空如也，去挑选心仪的商品吧！</p>
      <router-link to="/" class="btn">去首页</router-link>
    </div>
    
    <!-- 结算区域 -->
    <div class="cart-footer" v-if="cartItems.length > 0">
      <div class="select-all">
        <input type="checkbox" v-model="selectAll" @change="toggleSelectAll">
        <span>全选</span>
      </div>
      <div class="coupon-select">
        <span class="coupon-label">优惠券：</span>
        <div class="coupon-selectors">
          <select v-model="selectedProductCouponId" @change="handleCouponChange">
            <option value="">不使用商品券</option>
            <option v-for="c in usableProductCoupons" :key="c.id" :value="String(c.couponId)">
              {{ formatUserCouponOption(c) }}
            </option>
          </select>
          <select v-model="selectedGlobalCouponId" @change="handleCouponChange">
            <option value="">不使用全场券</option>
            <option v-for="c in usableGlobalCoupons" :key="c.id" :value="String(c.couponId)">
              {{ formatUserCouponOption(c) }}
            </option>
          </select>
        </div>
        <div class="coupon-hint" v-if="couponHint">{{ couponHint }}</div>
      </div>
      <div class="total-info">
        <div class="price-lines">
          <div class="price-line">
            <span class="total-label">原价：</span>
            <span class="total-price">¥{{ totalPrice.toFixed(2) }}</span>
          </div>
          <div class="price-line" v-if="couponDiscount > 0">
            <span class="discount-label">优惠：</span>
            <span class="discount-price">-¥{{ couponDiscount.toFixed(2) }}</span>
          </div>
          <div class="price-line">
            <span class="pay-label">应付：</span>
            <span class="pay-price">¥{{ finalPay.toFixed(2) }}</span>
          </div>
        </div>
        <button class="btn checkout-btn" @click="handleCheckout" :disabled="selectedItems.length === 0">
          结算 ({{ selectedItems.length }})
        </button>
      </div>
    </div>
  </div>
</template>

<script>
import { getCartList, updateCartItem, deleteCartItem as deleteItem, clearCart } from '../api/cart';
import { createOrder } from '../api/order';
import { getAddressList, getDefaultAddress } from '../api/address';
import { getUserCoupons } from '../api/coupon'
import { toSafeImgSrc } from '../utils/image'

export default {
  name: 'Cart',
  data() {
    return {
      cartItems: [],
      selectAll: false,
      addresses: [],
      selectedAddressId: null,
      myCoupons: [],
      usableGlobalCoupons: [],
      usableProductCoupons: [],
      selectedGlobalCouponId: '',
      selectedProductCouponId: '',
      couponHint: ''
    };
  },
  computed: {
    selectedItems() {
      return this.cartItems.filter(function(item) {
        return item.selected;
      });
    },
    totalPrice() {
      return this.selectedItems.reduce(function(total, item) {
        return total + item.price * item.quantity;
      }, 0);
    },
    selectedCoupons() {
      const ids = []
      if (this.selectedProductCouponId) ids.push(this.selectedProductCouponId)
      if (this.selectedGlobalCouponId) ids.push(this.selectedGlobalCouponId)
      return ids
    },
    couponDiscount() {
      const d1 = this.usableProductCoupons.find(c => String(c.couponId) === String(this.selectedProductCouponId))?.discountAmount || 0
      const d2 = this.usableGlobalCoupons.find(c => String(c.couponId) === String(this.selectedGlobalCouponId))?.discountAmount || 0
      return Number(d1) + Number(d2)
    },
    finalPay() {
      const pay = this.totalPrice - this.couponDiscount
      return pay < 0 ? 0 : pay
    }
  },
  watch: {
    // 选中商品变化时，实时刷新可用优惠券与折扣
    selectedItems: {
      handler() {
        this.refreshUsableCoupons()
      },
      deep: true
    }
  },
  methods: {
    imgSrc(p) {
      return toSafeImgSrc(p)
    },
    async fetchAddresses() {
      try {
        const addresses = await getAddressList();
        this.addresses = addresses;
        const defaultAddress = await getDefaultAddress();
        if (defaultAddress) {
          this.selectedAddressId = defaultAddress.id;
        } else if (addresses.length > 0) {
          this.selectedAddressId = addresses[0].id;
        }
      } catch (error) {
        console.error('获取地址列表失败:', error);
        this.$message.error('获取地址列表失败，请稍后重试');
      }
    },
    async fetchCartList() {
      try {
        const result = await getCartList();
        console.log('获取到的购物车列表:', result);
        this.cartItems = result.map(function(item) {
          console.log('购物车商品:', item.productName, '实际商品库存:', item.stock, '购物车数量:', item.quantity);
          // 确保购物车数量不超过商品总库存
          const safeQuantity = Math.min(item.quantity, item.stock || 0);
          return {
            ...item,
            quantity: safeQuantity,
            selected: false,
            // 使用后端返回的真实库存数据
            stock: item.stock || 0
          };
        });
      } catch (error) {
        console.error('获取购物车列表失败:', error);
        this.$message.error('获取购物车列表失败，请稍后重试');
      }
    },
    async fetchMyCoupons() {
      try {
        this.myCoupons = await getUserCoupons()
      } catch (e) {
        console.error('获取优惠券失败:', e)
        this.myCoupons = []
      } finally {
        this.refreshUsableCoupons()
      }
    },

    refreshUsableCoupons() {
      const now = new Date()
      const total = Number(this.totalPrice || 0)
      const selected = this.selectedItems || []

      // 计算每个商品的小计（用于“指定商品券”的门槛与折扣计算）
      const productSubtotals = {}
      selected.forEach(it => {
        const pid = it.productId
        const sub = Number(it.price) * Number(it.quantity)
        productSubtotals[pid] = (productSubtotals[pid] || 0) + sub
      })

      const list = (this.myCoupons || [])
        .filter(uc => uc.status === 0)
        .filter(uc => {
          // 过期判定
          const expire = uc.expireTime ? new Date(uc.expireTime) : null
          if (expire && now > expire) return false
          // 时间窗判定（活动有效期）
          const st = uc.startTime ? new Date(uc.startTime) : null
          const et = uc.endTime ? new Date(uc.endTime) : null
          if (st && now < st) return false
          if (et && now > et) return false
          return true
        })
        .map(uc => {
          const scopeType = uc.scopeType ?? 0
          const productId = uc.productId
          const minSpend = Number(uc.minSpend || 0)

          let applicable = total
          if (scopeType === 1 && productId) {
            applicable = Number(productSubtotals[productId] || 0)
          }

          const meets = applicable >= minSpend && applicable > 0
          let discountAmount = 0
          if (meets) {
            if (uc.type === 1) {
              discountAmount = Math.min(Number(uc.amount || 0), applicable)
            } else if (uc.type === 2) {
              const rate = Math.max(0, Math.min(1, Number(uc.discount || 1)))
              discountAmount = applicable * (1 - rate)
              discountAmount = Math.round(discountAmount * 100) / 100
            }
            discountAmount = Math.min(discountAmount, total)
          }

          return {
            ...uc,
            meets,
            discountAmount
          }
        })
        .filter(uc => uc.meets && uc.discountAmount > 0)

      // 规则：折扣券(type=2)不与其他券叠加；最小风险叠加仅允许：商品券 + 全场券
      const productCoupons = list.filter(c => c.scopeType === 1)
      const globalCoupons = list.filter(c => c.scopeType === 0 || c.scopeType === null)

      // 提示：当前选择不符合规则时自动纠正
      this.couponHint = ''

      // 检查是否选择了折扣券
      const selectedProd = this.selectedProductCouponId
      const selectedGlob = this.selectedGlobalCouponId
      const selectedAny = [selectedProd, selectedGlob].filter(Boolean)
      
      // 检查选择的全场券是否为折扣券
      const selectedGlobalCoupon = this.usableGlobalCoupons.find(c => String(c.couponId) === String(this.selectedGlobalCouponId))
      const selectedProductCoupon = this.usableProductCoupons.find(c => String(c.couponId) === String(this.selectedProductCouponId))
      
      // 重置提示信息
      this.couponHint = ''
      
      // 显示选择的优惠券名称
      if (selectedProductCoupon && selectedGlobalCoupon) {
        const productCouponName = selectedProductCoupon.couponName || '商品券'
        const globalCouponName = selectedGlobalCoupon.couponName || '全场券'
        this.couponHint = `已选择：${productCouponName} + ${globalCouponName}`
      } else if (selectedProductCoupon) {
        const productCouponName = selectedProductCoupon.couponName || '商品券'
        this.couponHint = `已选择：${productCouponName}`
      } else if (selectedGlobalCoupon) {
        const globalCouponName = selectedGlobalCoupon.couponName || '全场券'
        this.couponHint = `已选择：${globalCouponName}`
      } else {
        this.couponHint = ''
      }
      
      // 检查是否选择了折扣券
      if (selectedGlobalCoupon && selectedGlobalCoupon.type === 2 && selectedAny.length > 1) {
        // 选择了折扣券，清空其他优惠券
        this.selectedProductCouponId = ''
        this.couponHint = `已选择：${selectedGlobalCoupon.couponName}（折扣券不能与其他优惠券叠加使用）`
      }

      this.usableProductCoupons = productCoupons.sort((a, b) => (b.discountAmount || 0) - (a.discountAmount || 0))
      this.usableGlobalCoupons = globalCoupons.sort((a, b) => (b.discountAmount || 0) - (a.discountAmount || 0))

      // 若当前选择不在列表中，清空
      if (this.selectedProductCouponId && !this.usableProductCoupons.some(c => String(c.couponId) === String(this.selectedProductCouponId))) {
        this.selectedProductCouponId = ''
      }
      if (this.selectedGlobalCouponId && !this.usableGlobalCoupons.some(c => String(c.couponId) === String(this.selectedGlobalCouponId))) {
        this.selectedGlobalCouponId = ''
      }
    },

    handleCouponChange() {
      // 触发重新计算，更新提示信息
      this.refreshUsableCoupons()
    },

    formatUserCouponOption(uc) {
      const minSpend = Number(uc.minSpend || 0).toFixed(0)
      const off = Number(uc.discountAmount || 0).toFixed(2)
      const name = uc.couponName || '优惠券'
      return `${name}（满${minSpend}减¥${off}）`
    },
    async updateQuantity(cartItemId, quantity) {
      try {
        await updateCartItem(cartItemId, quantity);
        this.$message.success('更新成功');
        await this.fetchCartList();
      } catch (error) {
        console.error('更新数量失败:', error);
        this.$message.error('更新数量失败，请稍后重试');
        this.fetchCartList();
      }
    },
    async deleteCartItem(cartItemId) {
      if (confirm('确定要删除这个商品吗？')) {
        try {
          await deleteItem(cartItemId);
          this.$message.success('删除成功');
          this.fetchCartList();
        } catch (error) {
          console.error('删除失败:', error);
          this.$message.error('删除失败，请稍后重试');
        }
      }
    },
    decreaseQuantity(item) {
      if (item.quantity > 1) {
        item.quantity--;
        this.updateQuantity(item.id, item.quantity);
      }
    },
    increaseQuantity(item) {
      if (item.quantity < item.stock) {
        item.quantity++;
        this.updateQuantity(item.id, item.quantity);
      } else {
        this.$message.warning(`该商品库存不足，最多只能购买${item.stock}件`);
      }
    },
    toggleSelectAll() {
      this.cartItems.forEach(function(item) {
        item.selected = this.selectAll;
      }, this);
    },
    async handleCheckout() {
      if (this.selectedItems.length === 0) {
        this.$message.warning('请选择要结算的商品');
        return;
      }
      
      // 检查是否有收货地址
      if (!this.selectedAddressId) {
        this.$message.warning('请添加或选择收货地址');
        this.$router.push('/addresses');
        return;
      }
      
      try {
        const orderData = {
          addressId: this.selectedAddressId,
          items: this.selectedItems.map(function(item) {
            return {
              productId: item.productId,
              skuId: item.skuId || item.productSkuId,
              quantity: item.quantity
            };
          }),
          paymentMethod: 'alipay',
          couponId: null,
          couponIds: this.selectedCoupons.map(x => Number(x)).filter(id => !Number.isNaN(id) && id > 0),
          // 传递购物车商品ID列表，以便后端在订单创建成功后删除对应的购物车商品
          cartItemIds: this.selectedItems.map(function(item) {
            return item.id;
          })
        };
        console.log('订单请求数据:', orderData);
        const order = await createOrder(orderData);
        this.$message.success('订单创建成功');
        this.$router.push(`/order/${order.id}`);
      } catch (error) {
        console.error('结算失败:', error);
        console.error('错误响应:', error.response);
        // 解析错误信息，给出更具体的提示
        let errorMsg = '结算失败，请稍后重试';
        if (error.response) {
          if (error.response.data) {
            if (typeof error.response.data === 'string') {
              errorMsg = error.response.data;
            } else if (error.response.data.message) {
              errorMsg = error.response.data.message;
            } else if (error.response.data.errors) {
              // 处理Spring Boot @Valid验证失败的错误信息
              const errors = error.response.data.errors;
              const errorMessages = [];
              for (const field in errors) {
                errorMessages.push(errors[field].join(','));
              }
              errorMsg = errorMessages.join('; ');
            } else {
              errorMsg = JSON.stringify(error.response.data);
            }
          } else if (error.response.statusText) {
            errorMsg = `${error.response.status}: ${error.response.statusText}`;
          }
        } else if (error.message) {
          errorMsg = error.message;
        }
        this.$message.error(errorMsg);
      }
    }
  },
  mounted() {
    this.fetchCartList();
    this.fetchAddresses();
    this.fetchMyCoupons();
  }
};
</script>

<style scoped>
.cart-container {
  padding: 20px 0;
}

.cart-container h2 {
  font-size: 24px;
  margin-bottom: 20px;
  color: #333;
}

/* 购物车商品列表 */
.cart-items {
  background-color: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  overflow: hidden;
}

.cart-item {
  display: flex;
  align-items: center;
  padding: 20px;
  border-bottom: 1px solid #f0f0f0;
}

.cart-item:last-child {
  border-bottom: none;
}

.item-checkbox {
  margin-right: 15px;
}

.item-image {
  margin-right: 20px;
}

.item-image img {
  width: 80px;
  height: 80px;
  object-fit: cover;
  border-radius: 4px;
}

.item-info {
  flex: 1;
  margin-right: 20px;
}

.item-info h3 {
  font-size: 16px;
  margin-bottom: 8px;
  color: #333;
}

.item-price {
  font-size: 16px;
  color: #e74c3c;
  font-weight: bold;
}

.item-quantity {
  display: flex;
  align-items: center;
  margin-right: 30px;
}

.item-quantity button {
  width: 30px;
  height: 30px;
  background-color: #f0f0f0;
  border: 1px solid #ddd;
  border-radius: 4px;
  cursor: pointer;
  font-size: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.item-quantity button:hover:not(:disabled) {
  background-color: #e0e0e0;
}

.item-quantity button:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.item-quantity span {
  margin: 0 15px;
  font-size: 16px;
  min-width: 40px;
  text-align: center;
}

.stock-tip {
  font-size: 12px;
  color: #999;
  margin-left: 10px;
  min-width: auto;
}

.item-subtotal {
  font-size: 16px;
  font-weight: bold;
  color: #e74c3c;
  margin-right: 30px;
}

.item-action {
  margin-left: auto;
}

.delete-btn {
  padding: 8px 16px;
  background-color: #fff;
  border: 1px solid #ddd;
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.3s;
}

.delete-btn:hover {
  border-color: #e74c3c;
  color: #e74c3c;
}

/* 空购物车提示 */
.empty-cart {
  text-align: center;
  padding: 60px 20px;
  background-color: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.empty-cart img {
  width: 120px;
  height: 120px;
  margin-bottom: 20px;
  opacity: 0.5;
}

.empty-cart p {
  font-size: 16px;
  color: #999;
  margin-bottom: 20px;
}

/* 结算区域 */
.cart-footer {
  margin-top: 30px;
  padding: 20px;
  background-color: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.coupon-select {
  display: flex;
  align-items: center;
  gap: 8px;
}

.coupon-selectors {
  display: flex;
  gap: 8px;
}

.coupon-label {
  font-size: 14px;
  color: #333;
}

.coupon-select select {
  padding: 6px 10px;
  border: 1px solid #ddd;
  border-radius: 6px;
  background: #fff;
}

.coupon-hint {
  margin-left: 8px;
  font-size: 12px;
  color: #999;
}

.select-all {
  display: flex;
  align-items: center;
}

.select-all input {
  margin-right: 10px;
}

.total-info {
  display: flex;
  align-items: center;
}

.price-lines {
  display: flex;
  flex-direction: column;
  margin-right: 20px;
  gap: 4px;
}

.price-line {
  display: flex;
  align-items: baseline;
  gap: 6px;
}

.discount-label {
  font-size: 14px;
  color: #666;
}

.discount-price {
  font-size: 14px;
  font-weight: bold;
  color: #27ae60;
}

.pay-label {
  font-size: 14px;
  color: #666;
}

.pay-price {
  font-size: 20px;
  font-weight: bold;
  color: #e74c3c;
}

.total-label {
  font-size: 16px;
  margin-right: 10px;
}

.total-price {
  font-size: 20px;
  font-weight: bold;
  color: #e74c3c;
  margin-right: 30px;
}

.checkout-btn {
  padding: 12px 30px;
  background-color: #e74c3c;
  color: #fff;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 16px;
  transition: background-color 0.3s;
}

.checkout-btn:hover {
  background-color: #c0392b;
}

.checkout-btn:disabled {
  background-color: #ccc;
  cursor: not-allowed;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .cart-item {
    flex-wrap: wrap;
    align-items: flex-start;
  }

  .item-info {
    flex: 100%;
    margin-top: 10px;
    margin-right: 0;
  }

  .item-quantity {
    margin-top: 10px;
    margin-right: 20px;
  }

  .item-subtotal {
    margin-top: 10px;
    margin-right: 20px;
  }

  .item-action {
    margin-top: 10px;
    margin-left: 0;
  }

  .cart-footer {
    flex-direction: column;
    align-items: flex-start;
  }

  .select-all {
    margin-bottom: 20px;
  }

  .coupon-select {
    margin-bottom: 15px;
    width: 100%;
  }

  .total-info {
    width: 100%;
    justify-content: space-between;
  }
}
</style>