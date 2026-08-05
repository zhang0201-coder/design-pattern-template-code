<template>
  <div class="login-page">
    <el-card class="login-card" shadow="hover">
      <h2>用户登录</h2>
      <el-tabs v-model="activeTab" stretch>
        <el-tab-pane label="账号登录" name="account">
          <p class="tip">loginType=1</p>
          <el-form :model="accountForm" @keyup.enter="onAccountSubmit">
            <el-form-item label="账号">
              <el-input v-model="accountForm.username" placeholder="例如 234567" clearable />
            </el-form-item>
            <el-form-item label="密码">
              <el-input
                v-model="accountForm.content"
                type="password"
                show-password
                placeholder="例如 123456"
              />
            </el-form-item>
            <el-button type="primary" style="width: 100%" :loading="loading" @click="onAccountSubmit">
              登录
            </el-button>
          </el-form>
        </el-tab-pane>

        <el-tab-pane label="手机号登录" name="sms">
          <p class="tip">loginType=2，本地环境验证码会在发送后提示</p>
          <el-form :model="smsForm" @keyup.enter="onSmsSubmit">
            <el-form-item label="手机号">
              <el-input v-model="smsForm.username" placeholder="请输入手机号" clearable />
            </el-form-item>
            <el-form-item label="验证码">
              <div class="code-row">
                <el-input v-model="smsForm.content" placeholder="6 位验证码" maxlength="6" />
                <el-button
                  type="primary"
                  plain
                  :disabled="countdown > 0 || sendingCode"
                  :loading="sendingCode"
                  @click="onSendCode"
                >
                  {{ countdown > 0 ? `${countdown}s 后重发` : '获取验证码' }}
                </el-button>
              </div>
            </el-form-item>
            <el-button type="primary" style="width: 100%" :loading="loading" @click="onSmsSubmit">
              登录
            </el-button>
          </el-form>
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<script setup>
import { onUnmounted, reactive, ref } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { login, sendSmsCode } from '../api/user'
import { useUserStore } from '../stores/user'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()
const loading = ref(false)
const sendingCode = ref(false)
const countdown = ref(0)
const activeTab = ref('account')
let countdownTimer = null

const accountForm = reactive({
  username: '234567',
  content: '123456',
  loginType: 1,
})

const smsForm = reactive({
  username: '13800138001',
  content: '',
  loginType: 2,
})

function startCountdown(seconds = 60) {
  countdown.value = seconds
  if (countdownTimer) {
    clearInterval(countdownTimer)
  }
  countdownTimer = setInterval(() => {
    countdown.value -= 1
    if (countdown.value <= 0) {
      clearInterval(countdownTimer)
      countdownTimer = null
    }
  }, 1000)
}

async function doLogin(form) {
  loading.value = true
  try {
    const res = await login(form)
    userStore.setAuth(res.data.token, res.data.user)
    ElMessage.success(res.msg || '登录成功')
    router.replace(route.query.redirect || '/users')
  } finally {
    loading.value = false
  }
}

async function onAccountSubmit() {
  if (!accountForm.username || !accountForm.content) {
    ElMessage.warning('请输入账号和密码')
    return
  }
  await doLogin(accountForm)
}

async function onSmsSubmit() {
  if (!smsForm.username || !smsForm.content) {
    ElMessage.warning('请输入手机号和验证码')
    return
  }
  await doLogin(smsForm)
}

async function onSendCode() {
  if (!smsForm.username) {
    ElMessage.warning('请输入手机号')
    return
  }
  sendingCode.value = true
  try {
    const res = await sendSmsCode({ phone: smsForm.username })
    startCountdown(60)
    if (res.data?.code) {
      ElMessage.success(`验证码已发送：${res.data.code}`)
      smsForm.content = res.data.code
    } else {
      ElMessage.success(res.msg || '验证码已发送')
    }
  } finally {
    sendingCode.value = false
  }
}

onUnmounted(() => {
  if (countdownTimer) {
    clearInterval(countdownTimer)
  }
})
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(145deg, #e8eef7 0%, #f7f3ea 100%);
}

.login-card {
  width: 420px;
}

h2 {
  margin: 0 0 8px;
  text-align: center;
}

.tip {
  margin: 0 0 16px;
  text-align: center;
  color: #888;
  font-size: 13px;
}

.code-row {
  display: flex;
  gap: 8px;
  width: 100%;
}

.code-row .el-input {
  flex: 1;
}
</style>
