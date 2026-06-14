<template>
  <div class="login-page">
    <div class="login-container">
      <div class="login-box">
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
          <button 
            :class="['tab-btn', { active: activeTab === 'forget' }]"
            @click="activeTab = 'forget'"
          >
            忘记密码
          </button>
        </div>

        <form v-if="activeTab === 'login'" @submit.prevent="handleLogin">
          <el-form :model="loginForm" ref="loginFormRef" label-width="80px">
            <el-form-item label="邮箱" prop="email">
              <el-input 
                v-model="loginForm.email" 
                type="email" 
                placeholder="请输入邮箱"
              />
            </el-form-item>
            <el-form-item label="密码" prop="password">
              <el-input 
                v-model="loginForm.password" 
                type="password" 
                placeholder="请输入密码"
              />
            </el-form-item>
            <el-form-item>
              <el-button 
                type="primary" 
                class="login-btn" 
                :loading="loading"
                @click="handleLogin"
              >
                登录
              </el-button>
            </el-form-item>
          </el-form>
        </form>

        <div v-else-if="activeTab === 'register'">
          <el-form :model="registerForm" ref="registerFormRef" label-width="80px">
            <el-form-item label="邮箱" prop="email">
              <el-input 
                v-model="registerForm.email" 
                type="email" 
                placeholder="请输入邮箱"
              />
            </el-form-item>
            <el-form-item label="密码" prop="password">
              <el-input 
                v-model="registerForm.password" 
                type="password" 
                placeholder="请输入密码"
              />
            </el-form-item>
            <el-form-item label="验证码" prop="verifyCode">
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
              <el-button 
                type="primary" 
                class="login-btn" 
                :loading="loading"
                @click="handleRegister"
              >
                注册
              </el-button>
            </el-form-item>
          </el-form>
        </div>

        <div v-else>
          <el-form :model="resetForm" ref="resetFormRef" label-width="80px">
            <el-form-item label="邮箱" prop="email">
              <el-input 
                v-model="resetForm.email" 
                type="email" 
                placeholder="请输入邮箱"
              />
            </el-form-item>
            <el-form-item label="验证码" prop="verifyCode">
              <el-row>
                <el-col :span="16">
                  <el-input 
                    v-model="resetForm.verifyCode" 
                    placeholder="请输入验证码"
                  />
                </el-col>
                <el-col :span="8">
                  <el-button 
                    type="info" 
                    @click="sendResetCode"
                    :disabled="resetCodeDisabled"
                    class="code-btn"
                  >
                    {{ resetCodeText }}
                  </el-button>
                </el-col>
              </el-row>
            </el-form-item>
            <el-form-item label="新密码" prop="newPassword">
              <el-input 
                v-model="resetForm.newPassword" 
                type="password" 
                placeholder="请输入新密码"
              />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" class="login-btn" :loading="loading" @click="handleResetPassword">
                重置密码
              </el-button>
            </el-form-item>
          </el-form>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'

const router = useRouter()
const userStore = useUserStore()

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

const resetForm = reactive({
  email: '',
  verifyCode: '',
  newPassword: ''
})

const codeDisabled = ref(false)
const codeText = ref('获取验证码')
const resetCodeDisabled = ref(false)
const resetCodeText = ref('获取验证码')

const handleLogin = async () => {
  loading.value = true
  try {
    console.log('开始登录，邮箱:', loginForm.email)
    const result = await userStore.loginAction(loginForm.email, loginForm.password)
    console.log('登录成功，返回数据:', result)
    console.log('Token已保存:', localStorage.getItem('token'))
    ElMessage.success('登录成功')
    router.push('/').then(() => {
      console.log('路由跳转成功')
    }).catch((err) => {
      console.error('路由跳转失败:', err)
    })
  } catch (error) {
    console.error('登录失败:', error)
    ElMessage.error(error.message || '登录失败')
  } finally {
    loading.value = false
  }
}

const sendRegisterCode = async () => {
  console.log('========== 前端发送验证码请求开始 ==========')
  if (!registerForm.email) {
    ElMessage.warning('请先输入邮箱')
    return
  }
  
  console.log('发送验证码到邮箱:', registerForm.email)
  
  codeDisabled.value = true
  codeText.value = '发送中...'
  
  try {
    await userStore.sendVerifyCodeAction(registerForm.email, 'register')
    console.log('发送验证码成功!')
    
    ElMessage.success('验证码已发送，请查看后端控制台获取验证码')
    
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
    console.error('发送验证码失败!', error)
    ElMessage.error(error.message || '发送失败')
    codeDisabled.value = false
    codeText.value = '获取验证码'
  }
}

const handleRegister = async () => {
  console.log('========== 前端注册请求开始 ==========')
  console.log('注册信息:', { 
    email: registerForm.email, 
    password: registerForm.password ? '***已输入***' : '空', 
    verifyCode: registerForm.verifyCode 
  })
  
  loading.value = true
  try {
    console.log('开始调用注册接口...')
    await userStore.registerAction(registerForm.email, registerForm.password, registerForm.verifyCode)
    console.log('注册接口调用成功!')
    
    ElMessage.success('注册成功，请登录')
    activeTab.value = 'login'
    registerForm.email = ''
    registerForm.password = ''
    registerForm.verifyCode = ''
  } catch (error) {
    console.error('注册失败!', error)
    ElMessage.error(error.message || '注册失败')
  } finally {
    loading.value = false
  }
}

const sendResetCode = async () => {
  if (!resetForm.email) {
    ElMessage.warning('请先输入邮箱')
    return
  }
  
  resetCodeDisabled.value = true
  resetCodeText.value = '发送中...'
  
  try {
    await userStore.sendVerifyCodeAction(resetForm.email, 'reset')
    ElMessage.success('验证码已发送')
    
    let count = 60
    const timer = setInterval(() => {
      count--
      resetCodeText.value = `${count}秒后重发`
      if (count <= 0) {
        clearInterval(timer)
        resetCodeDisabled.value = false
        resetCodeText.value = '获取验证码'
      }
    }, 1000)
  } catch (error) {
    ElMessage.error(error.message || '发送失败')
    resetCodeDisabled.value = false
    resetCodeText.value = '获取验证码'
  }
}

const handleResetPassword = async () => {
  loading.value = true
  try {
    await userStore.resetPasswordAction(resetForm.email, resetForm.verifyCode, resetForm.newPassword)
    ElMessage.success('密码重置成功，请登录')
    activeTab.value = 'login'
    resetForm.email = ''
    resetForm.verifyCode = ''
    resetForm.newPassword = ''
  } catch (error) {
    ElMessage.error(error.message || '重置失败')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 20px;
}

.login-container {
  width: 100%;
  max-width: 450px;
}

.login-box {
  background: white;
  border-radius: 12px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.15);
  padding: 30px;
}

.tabs {
  display: flex;
  margin-bottom: 25px;
  border-bottom: 1px solid #eee;
}

.tab-btn {
  flex: 1;
  background: none;
  border: none;
  padding: 12px;
  font-size: 16px;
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
  margin-bottom: 20px;
}
</style>