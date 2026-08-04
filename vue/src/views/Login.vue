<template>
  <div class="login-page">
    <el-card class="login-card" shadow="hover">
      <h2>用户登录</h2>
      <p class="tip">账号密码登录（loginType=1）</p>
      <el-form :model="form" @keyup.enter="onSubmit">
        <el-form-item label="账号">
          <el-input v-model="form.username" placeholder="例如 234567" clearable />
        </el-form-item>
        <el-form-item label="密码">
          <el-input v-model="form.content" type="password" show-password placeholder="例如 123456" />
        </el-form-item>
        <el-button type="primary" style="width: 100%" :loading="loading" @click="onSubmit">
          登录
        </el-button>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { login } from '../api/user'
import { useUserStore } from '../stores/user'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()
const loading = ref(false)

const form = reactive({
  username: '234567',
  content: '123456',
  loginType: 1,
})

async function onSubmit() {
  if (!form.username || !form.content) {
    ElMessage.warning('请输入账号和密码')
    return
  }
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
  width: 380px;
}

h2 {
  margin: 0 0 8px;
  text-align: center;
}

.tip {
  margin: 0 0 20px;
  text-align: center;
  color: #888;
  font-size: 13px;
}
</style>
