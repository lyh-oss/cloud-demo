<template>
  <div class="profile">
    <el-row :gutter="24">
      <el-col :span="6">
        <el-card shadow="never">
          <el-menu :default-active="activeMenu" @select="handleMenuSelect">
            <el-menu-item index="info">
              <el-icon><User /></el-icon>
              <span>个人信息</span>
            </el-menu-item>
            <el-menu-item index="address">
              <el-icon><Location /></el-icon>
              <span>收货地址</span>
            </el-menu-item>
          </el-menu>
        </el-card>
      </el-col>
      <el-col :span="18">
        <el-card shadow="never">
          <template #header>
            <span>{{ currentTitle }}</span>
          </template>

          <!-- 个人信息 -->
          <div v-if="activeMenu === 'info'" class="profile-info">
            <el-form :model="userForm" label-width="100px">
              <el-form-item label="昵称">
                <el-input v-model="userForm.nickname" style="width: 300px" />
              </el-form-item>
              <el-form-item label="头像">
                <el-input v-model="userForm.avatar" style="width: 300px" />
              </el-form-item>
              <el-form-item label="邮箱">
                <el-input v-model="userForm.email" style="width: 300px" />
              </el-form-item>
              <el-form-item>
                <el-button type="primary" @click="saveProfile">保存</el-button>
              </el-form-item>
            </el-form>
          </div>

          <!-- 收货地址 -->
          <div v-else-if="activeMenu === 'address'" class="address-list">
            <div class="address-header">
              <el-button type="primary" @click="showAddressDialog">
                <el-icon><Plus /></el-icon>
                添加地址
              </el-button>
            </div>
            <el-empty v-if="addresses.length === 0" description="暂无收货地址" />
            <div v-else class="address-cards">
              <el-card v-for="addr in addresses" :key="addr.id" class="address-card">
                <div class="address-content">
                  <div class="address-info">
                    <span class="name">{{ addr.receiverName }}</span>
                    <span class="phone">{{ addr.phone }}</span>
                    <span class="address">{{ addr.province }}{{ addr.city }}{{ addr.district }}{{ addr.detail }}</span>
                    <el-tag v-if="addr.isDefault" size="small" type="success">默认</el-tag>
                  </div>
                  <div class="address-actions">
                    <el-button type="primary" link @click="editAddress(addr)">编辑</el-button>
                    <el-button type="primary" link @click="setDefault(addr.id)" v-if="!addr.isDefault">设为默认</el-button>
                    <el-button type="danger" link @click="deleteAddressItem(addr.id)">删除</el-button>
                  </div>
                </div>
              </el-card>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 地址编辑对话框 -->
    <el-dialog
      v-model="addressDialogVisible"
      :title="isEditAddress ? '编辑地址' : '添加地址'"
      width="500px"
    >
      <el-form :model="addressForm" label-width="80px">
        <el-form-item label="收货人">
          <el-input v-model="addressForm.receiverName" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="addressForm.phone" />
        </el-form-item>
        <el-form-item label="省份">
          <el-input v-model="addressForm.province" />
        </el-form-item>
        <el-form-item label="城市">
          <el-input v-model="addressForm.city" />
        </el-form-item>
        <el-form-item label="区县">
          <el-input v-model="addressForm.district" />
        </el-form-item>
        <el-form-item label="详细地址">
          <el-input v-model="addressForm.detail" type="textarea" :rows="2" />
        </el-form-item>
        <el-form-item label="设为默认">
          <el-switch v-model="addressForm.isDefault" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="addressDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveAddress">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { getUserInfo, updateUserInfo } from '@/api/user'
import { getAddresses, addAddress, updateAddress, deleteAddress, setDefaultAddress } from '@/api/address'
import { useUserStore } from '@/stores/user'
import { User, Location, Plus } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'

const userStore = useUserStore()

const activeMenu = ref('info')
const currentTitle = computed(() => activeMenu.value === 'info' ? '个人信息' : '收货地址')

const userForm = ref({
  nickname: '',
  avatar: '',
  email: ''
})

const addresses = ref([])
const addressDialogVisible = ref(false)
const isEditAddress = ref(false)
const addressForm = ref({
  id: null,
  receiverName: '',
  phone: '',
  province: '',
  city: '',
  district: '',
  detail: '',
  isDefault: false
})

const handleMenuSelect = (index) => {
  activeMenu.value = index
  if (index === 'address') {
    fetchAddresses()
  }
}

const fetchUserInfo = async () => {
  if (userStore.userInfo) {
    userForm.value = {
      nickname: userStore.userInfo.username || userStore.userInfo.nickname || '',
      avatar: userStore.userInfo.avatar || '',
      email: userStore.userInfo.email || ''
    }
  }
  
  try {
    const res = await getUserInfo(userStore.userId)
    if (res.data) {
      userForm.value = {
        nickname: res.data.nickname || userStore.userInfo?.username || '',
        avatar: res.data.avatar || '',
        email: res.data.email || userStore.userInfo?.email || ''
      }
    }
  } catch (error) {
    console.log('获取用户信息失败，使用本地存储的用户信息:', error.message)
  }
}

const saveProfile = async () => {
  try {
    await updateUserInfo(userStore.userId, userForm.value)
    ElMessage.success('保存成功')
  } catch (error) {
    ElMessage.error('保存失败')
  }
}

const fetchAddresses = async () => {
  try {
    const res = await getAddresses(userStore.userId)
    addresses.value = res.data || []
  } catch (error) {
    ElMessage.error('获取地址失败')
  }
}

const showAddressDialog = () => {
  isEditAddress.value = false
  addressForm.value = {
    id: null,
    receiverName: '',
    phone: '',
    province: '',
    city: '',
    district: '',
    detail: '',
    isDefault: false
  }
  addressDialogVisible.value = true
}

const editAddress = (addr) => {
  isEditAddress.value = true
  addressForm.value = { ...addr }
  addressDialogVisible.value = true
}

const saveAddress = async () => {
  try {
    const addressData = {
      ...addressForm.value,
      isDefault: addressForm.value.isDefault ? 1 : 0
    }
    if (isEditAddress.value) {
      await updateAddress(userStore.userId, addressForm.value.id, addressData)
      ElMessage.success('更新成功')
    } else {
      await addAddress(userStore.userId, addressData)
      ElMessage.success('添加成功')
    }
    addressDialogVisible.value = false
    fetchAddresses()
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

const setDefault = async (id) => {
  try {
    await setDefaultAddress(userStore.userId, id)
    ElMessage.success('设置成功')
    fetchAddresses()
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

const deleteAddressItem = async (id) => {
  try {
    await ElMessageBox.confirm('确定删除该地址？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deleteAddress(userStore.userId, id)
    ElMessage.success('删除成功')
    fetchAddresses()
  } catch {
    // 取消
  }
}

onMounted(() => {
  fetchUserInfo()
})
</script>

<style scoped>
.profile {
  padding: 20px 0;
}

.profile-info {
  padding: 20px 0;
}

.address-list {
  padding: 20px 0;
}

.address-header {
  margin-bottom: 20px;
}

.address-cards {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.address-card {
  cursor: default;
}

.address-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.address-info {
  flex: 1;
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  align-items: center;
}

.address-info .name {
  font-weight: bold;
  font-size: 16px;
}

.address-info .phone {
  color: #666;
}

.address-info .address {
  flex: 1;
  min-width: 200px;
  color: #333;
}
</style>