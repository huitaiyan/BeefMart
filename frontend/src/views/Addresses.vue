<template>
  <div class="addresses-container">
    <h2>地址管理</h2>
    
    <!-- 添加地址按钮 -->
    <div class="add-address-section">
      <button class="btn add-address-btn" @click="openAddAddressModal">
        <i class="el-icon-plus"></i> 添加新地址
      </button>
    </div>
    
    <!-- 地址列表 -->
    <div class="address-list">
      <div 
        class="address-item" 
        v-for="address in addresses" 
        :key="address.id"
        :class="{ 'default': address.isDefault }"
      >
        <div class="address-header">
          <div class="address-title">
            <span class="recipient-name">{{ address.consignee }}</span>
            <span class="recipient-phone">{{ address.phone }}</span>
            <span class="default-tag" v-if="address.isDefault">默认</span>
          </div>
          <div class="address-actions">
            <button class="action-btn edit-btn" @click="openEditAddressModal(address)">
              编辑
            </button>
            <button class="action-btn delete-btn" @click="handleDeleteAddress(address.id)">
              删除
            </button>
            <button 
              class="action-btn default-btn" 
              v-if="!address.isDefault"
              @click="handleSetDefault(address.id)"
            >
              设置默认
            </button>
          </div>
        </div>
        <div class="address-content">
          {{ address.province }}{{ address.city }}{{ address.district }}{{ address.detailAddress }}
        </div>
      </div>
    </div>
    
    <!-- 空地址提示 -->
    <div v-if="addresses.length === 0" class="empty-addresses">
      <p>暂无地址，请添加新地址</p>
    </div>
    
    <!-- 添加/编辑地址弹窗 -->
    <div v-if="showAddressModal" class="address-modal">
      <div class="modal-content">
        <div class="modal-header">
          <h3>{{ isEditMode ? '编辑地址' : '添加新地址' }}</h3>
          <button class="close-btn" @click="closeAddressModal">&times;</button>
        </div>
        <div class="modal-body">
          <form @submit.prevent="handleSaveAddress">
            <div class="form-group">
              <label for="name">收货人</label>
              <input 
                type="text" 
                id="name" 
                v-model="formData.name" 
                placeholder="请输入收货人姓名" 
                required
              >
            </div>
            <div class="form-group">
              <label for="phone">手机号</label>
              <input 
                type="tel" 
                id="phone" 
                v-model="formData.phone" 
                placeholder="请输入手机号" 
                required
              >
            </div>
            <div class="form-group">
              <label for="province">省份</label>
              <input 
                type="text" 
                id="province" 
                v-model="formData.province" 
                placeholder="请输入省份" 
                required
              >
            </div>
            <div class="form-group">
              <label for="city">城市</label>
              <input 
                type="text" 
                id="city" 
                v-model="formData.city" 
                placeholder="请输入城市" 
                required
              >
            </div>
            <div class="form-group">
              <label for="district">区县</label>
              <input 
                type="text" 
                id="district" 
                v-model="formData.district" 
                placeholder="请输入区县" 
                required
              >
            </div>
            <div class="form-group">
              <label for="detail">详细地址</label>
              <textarea 
                id="detail" 
                v-model="formData.detail" 
                placeholder="请输入详细地址" 
                rows="3" 
                required
              ></textarea>
            </div>
            <div class="form-group">
              <label class="default-checkbox">
                <input type="checkbox" v-model="formData.isDefault">
                设置为默认地址
              </label>
            </div>
            <div class="modal-footer">
              <button type="button" class="btn cancel-btn" @click="closeAddressModal">
                取消
              </button>
              <button type="submit" class="btn save-btn">
                保存
              </button>
            </div>
          </form>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { getAddressList, addAddress, updateAddress, deleteAddress, setDefaultAddress } from '../api/address'

export default {
  name: 'Addresses',
  data() {
    return {
      addresses: [],
      showAddressModal: false,
      isEditMode: false,
      formData: {
        id: '',
        name: '',
        phone: '',
        province: '',
        city: '',
        district: '',
        detail: '',
        isDefault: false
      }
    }
  },
  mounted() {
    this.fetchAddresses()
  },
  methods: {
    async fetchAddresses() {
      try {
        const result = await getAddressList()
        this.addresses = result || []
      } catch (error) {
        console.error('获取地址列表失败:', error)
        this.$message.error('获取地址列表失败，请稍后重试')
      }
    },
    openAddAddressModal() {
      this.isEditMode = false;
      this.formData = {
        id: '',
        name: '',
        phone: '',
        province: '',
        city: '',
        district: '',
        detail: '',
        isDefault: false
      };
      this.showAddressModal = true;
    },
    openEditAddressModal(address) {
      this.isEditMode = true;
      // 映射地址字段到表单字段
      this.formData = {
        id: address.id,
        name: address.consignee,
        phone: address.phone,
        province: address.province,
        city: address.city,
        district: address.district,
        detail: address.detailAddress,
        isDefault: address.isDefault === 1
      };
      this.showAddressModal = true;
    },
    closeAddressModal() {
      this.showAddressModal = false;
    },
    async handleSaveAddress() {
      try {
        // 处理isDefault字段，转换为整数
        const addressData = {
          ...this.formData,
          isDefault: this.formData.isDefault ? 1 : 0
        };
        
        if (this.isEditMode) {
          // 编辑地址
          await updateAddress(addressData.id, addressData)
          this.$message.success('地址更新成功')
        } else {
          // 添加新地址
          await addAddress(addressData)
          this.$message.success('地址添加成功')
        }
        this.fetchAddresses()
        this.closeAddressModal();
      } catch (error) {
        console.error('保存地址失败:', error)
        this.$message.error('保存地址失败，请稍后重试')
      }
    },
    async handleDeleteAddress(addressId) {
      if (confirm('确定要删除该地址吗？')) {
        try {
          await deleteAddress(addressId)
          this.$message.success('地址删除成功')
          this.fetchAddresses()
        } catch (error) {
          console.error('删除地址失败:', error)
          this.$message.error('删除地址失败，请稍后重试')
        }
      }
    },
    async handleSetDefault(addressId) {
      try {
        await setDefaultAddress(addressId)
        this.$message.success('默认地址设置成功')
        this.fetchAddresses()
      } catch (error) {
        console.error('设置默认地址失败:', error)
        this.$message.error('设置默认地址失败，请稍后重试')
      }
    }
  }
}
</script>

<style scoped>
.addresses-container {
  padding: 20px 0;
}

.addresses-container h2 {
  font-size: 24px;
  margin-bottom: 20px;
  color: #333;
}

/* 添加地址按钮 */
.add-address-section {
  margin-bottom: 20px;
}

.add-address-btn {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 20px;
  background-color: #e74c3c;
  color: #fff;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  transition: background-color 0.3s;
}

.add-address-btn:hover {
  background-color: #c0392b;
}

/* 地址列表 */
.address-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(350px, 1fr));
  gap: 20px;
}

.address-item {
  background-color: #fff;
  border: 1px solid #e0e0e0;
  border-radius: 8px;
  padding: 20px;
  transition: all 0.3s;
}

.address-item:hover {
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.1);
}

.address-item.default {
  border-color: #e74c3c;
  position: relative;
}

.address-item.default::before {
  content: '';
  position: absolute;
  left: 0;
  top: 0;
  bottom: 0;
  width: 4px;
  background-color: #e74c3c;
  border-radius: 8px 0 0 8px;
}

.address-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 10px;
}

.address-title {
  display: flex;
  align-items: center;
  gap: 10px;
}

.recipient-name {
  font-weight: bold;
  color: #333;
}

.recipient-phone {
  color: #666;
}

.default-tag {
  background-color: #e74c3c;
  color: #fff;
  font-size: 12px;
  padding: 2px 8px;
  border-radius: 10px;
}

.address-actions {
  display: flex;
  gap: 8px;
}

.action-btn {
  padding: 4px 12px;
  font-size: 12px;
  border: 1px solid #ddd;
  border-radius: 4px;
  background-color: #fff;
  cursor: pointer;
  transition: all 0.3s;
}

.edit-btn:hover {
  border-color: #3498db;
  color: #3498db;
}

.delete-btn:hover {
  border-color: #e74c3c;
  color: #e74c3c;
}

.default-btn:hover {
  border-color: #27ae60;
  color: #27ae60;
}

.address-content {
  font-size: 14px;
  color: #666;
  line-height: 1.5;
}

/* 空地址提示 */
.empty-addresses {
  text-align: center;
  padding: 60px 20px;
  background-color: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  color: #95a5a6;
}

/* 弹窗样式 */
.address-modal {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
}

.modal-content {
  background-color: #fff;
  border-radius: 8px;
  width: 100%;
  max-width: 500px;
  max-height: 80vh;
  overflow-y: auto;
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px;
  border-bottom: 1px solid #f0f0f0;
}

.modal-header h3 {
  font-size: 18px;
  color: #333;
  margin: 0;
}

.close-btn {
  background: none;
  border: none;
  font-size: 24px;
  cursor: pointer;
  color: #95a5a6;
}

.modal-body {
  padding: 20px;
}

.form-group {
  margin-bottom: 15px;
}

.form-group label {
  display: block;
  margin-bottom: 5px;
  font-size: 14px;
  color: #666;
}

.form-group input,
.form-group textarea {
  width: 100%;
  padding: 10px;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-size: 14px;
  transition: border-color 0.3s;
}

.form-group input:focus,
.form-group textarea:focus {
  outline: none;
  border-color: #e74c3c;
  box-shadow: 0 0 0 2px rgba(231, 76, 60, 0.1);
}

.default-checkbox {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
}

.modal-footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  margin-top: 20px;
  padding-top: 20px;
  border-top: 1px solid #f0f0f0;
}

.cancel-btn {
  padding: 10px 20px;
  border: 1px solid #ddd;
  border-radius: 4px;
  background-color: #fff;
  cursor: pointer;
  transition: all 0.3s;
}

.cancel-btn:hover {
  border-color: #95a5a6;
  color: #95a5a6;
}

.save-btn {
  padding: 10px 20px;
  border: 1px solid #e74c3c;
  border-radius: 4px;
  background-color: #e74c3c;
  color: #fff;
  cursor: pointer;
  transition: background-color 0.3s;
}

.save-btn:hover {
  background-color: #c0392b;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .address-list {
    grid-template-columns: 1fr;
  }

  .address-item {
    margin-bottom: 15px;
  }

  .address-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }

  .address-actions {
    width: 100%;
    justify-content: flex-start;
  }

  .modal-content {
    margin: 20px;
  }
}
</style>