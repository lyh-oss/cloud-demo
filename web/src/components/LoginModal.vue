<template>
  <el-dialog
    v-model="dialogVisible"
    :title="title"
    width="450px"
    :close-on-click-modal="false"
    :close-on-press-escape="false"
  >
    <div class="login-modal">
      <div class="tabs">
        <button 
          :class="['tab-btn', { active: activeTab === 'login' }]"
          @click="activeTab = 'login'"
        >
          登录
        </button>
        <button 
          :class="['tab-btn', { active: activeTab === 'register' }]"
          @click="activeTab = 'register'"
        >
          注册
        </button>
      </div>

      <form v-if="activeTab === 'login'" @submit.prevent="handleLogin">
        <el-form :model="loginForm" label-width="80px">
          <el-form-item label="邮箱">
            <el-input 
              v-model="loginForm.email" 
              type="email" 
              placeholder="请输入邮箱"
            />
          </el-form-item>
          <el-form-item label="密码">
            <el-input 
              v-model="loginForm.password" 
              type="password" 
              placeholder="请输入密码"
            />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" native-type="submit" class="login-btn" :loading="loading">
              登录
            </el-button>
          </el-form-item>
        </el-form>
      </form>

      <form v-else @submit.prevent="handleRegister">
        <el-form :model="registerForm" label-width="80px">
          <el-form-item label="邮箱">
            <el-input 
              v-model="registerForm.email" 
              type="email" 
              placeholder="请输入邮箱"
            />
          </el-form-item>
          <el-form-item label="密码">
            <el-input 
              v-model="registerForm.password" 
              type="password" 
              placeholder="请输入密码"
            />
          </el-form-item>
          <el-form-item label="验证码">
            <el-row>
              <el-col :span="16">
                <el-input 
                  v-model="registerForm.verifyCode" 
                  placeholder="请输入验证码"
                />
              </el-col>
              <el-col :span="8">
                <el-button 
                  type="info" 
                  @click="sendRegisterCode"
                  :disabled="codeDisabled"
                  class="code-btn"
                >
                  {{ codeText }}
                </el-button>
              </el-col>
            </el-row>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" native-type="submit" class="login-btn" :loading="loading">
              注册
            </el-button>
          </el-form-item>
        </el-form>
      </form>
    </div>
  </el-dialog>
</template>

<script setup>
import { ref, reactive, watch, computed } from 'vue'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'

const props = defineProps({
  visible: {
    type: Boolean,
    default: false
  },
  title: {
    type: String,
    default: '请登录'
  }
})

const emit = defineEmits(['update:visible', 'login-success'])

const userStore = useUserStore()

const dialogVisible = computed({
  get: () => props.visible,
  set: (value) => emit('update:visible', value)
})

const activeTab = ref('login')
const loading = ref(false)

const loginForm = reactive({
  email: '',
  password: ''
})

const registerForm = reactive({
  email: '',
  password: '',
  verifyCode: ''
})

const codeDisabled = ref(false)
const codeText = ref('获取验证码')

watch(() => props.visible, (newVal) => {
  if (newVal) {
    activeTab.value = 'login'
  }
})

const handleLogin = async () => {
  loading.value = true
  try {
    await userStore.loginAction(loginForm.email, loginForm.password)
    ElMessage.success('登录成功')
    emit('login-success')
    emit('update:visible', false)
    loginForm.email = ''
    loginForm.password = ''
  } catch (error) {
    ElMessage.error(error.message || '登录失败')
  } finally {
    loading.value = false
  }
}

const sendRegisterCode = async () => {
  if (!registerForm.email) {
    ElMessage.warning('请先输入邮箱')
    return
  }
  
  codeDisabled.value = true
  codeText.value = '发送中...'
  
  try {
    await userStore.sendVerifyCodeAction(registerForm.email, 'register')
    ElMessage.success('验证码已发送')
    
    let count = 60
    const timer = setInterval(() => {
      count--
      codeText.value = `${count}秒后重发`
      if (count <= 0) {
        clearInterval(timer)
        codeDisabled.value = false
        codeText.value = '获取验证码'
      }
    }, 1000)
  } catch (error) {
    ElMessage.error(error.message || '发送失败')
    codeDisabled.value = false
    codeText.value = '获取验证码'
  }
}

const handleRegister = async () => {
  loading.value = true
  try {
    await userStore.registerAction(registerForm.email, registerForm.password, registerForm.verifyCode)
    ElMessage.success('注册成功，请登录')
    activeTab.value = 'login'
    registerForm.email = ''
    registerForm.password = ''
    registerForm.verifyCode = ''
  } catch (error) {
    ElMessage.error(error.message || '注册失败')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-modal {
  padding: 10px 0;
}

.tabs {
  display: flex;
  margin-bottom: 20px;
  border-bottom: 1px solid #eee;
}

.tab-btn {
  flex: 1;
  background: none;
  border: none;
  padding: 10px;
  font-size: 14px;
  color: #666;
  cursor: pointer;
  transition: all 0.3s;
  border-bottom: 2px solid transparent;
}

.tab-btn:hover {
  color: #409eff;
}

.tab-btn.active {
  color: #409eff;
  border-bottom-color: #409eff;
}

.login-btn {
  width: 100%;
  height: 40px;
  font-size: 16px;
}

.code-btn {
  width: 100%;
}

.el-form-item {
  margin-bottom: 16px;
}
</style>