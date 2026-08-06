<template>
  <div class="page">
    <header class="header">
      <div>
        <h2>用户管理</h2>
        <span class="sub">当前用户：{{ userStore.user?.nickname || userStore.user?.userId }}</span>
      </div>
      <el-button @click="onLogout">退出登录</el-button>
    </header>

    <el-card shadow="never">
      <div class="toolbar">
        <el-input v-model="query.nickname" placeholder="昵称" clearable style="width: 180px" />
        <el-input v-model="query.phone" placeholder="手机号" clearable style="width: 180px" />
        <el-button type="primary" @click="loadData">查询</el-button>
        <el-button @click="resetQuery">重置</el-button>
        <el-button type="success" @click="openCreate">新增用户</el-button>
      </div>

      <el-table :data="tableData" v-loading="loading" border stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="userId" label="账号" min-width="120" />
        <el-table-column prop="nickname" label="昵称" min-width="120" />
        <el-table-column prop="sex" label="性别" width="80" />
        <el-table-column prop="phone" label="手机号" min-width="120" />
        <el-table-column label="操作" width="220" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openDetail(row)">详情</el-button>
            <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button link type="danger" @click="onDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pager">
        <el-pagination
          v-model:current-page="query.page"
          v-model:page-size="query.size"
          :total="total"
          :page-sizes="[5, 10, 20, 50]"
          layout="total, sizes, prev, pager, next"
          @current-change="loadData"
          @size-change="loadData"
        />
      </div>
    </el-card>

    <el-dialog v-model="detailVisible" title="用户详情" width="520px">
      <el-descriptions v-loading="detailLoading" :column="1" border>
        <el-descriptions-item label="ID">{{ detailData.id ?? '-' }}</el-descriptions-item>
        <el-descriptions-item label="账号">{{ detailData.userId ?? '-' }}</el-descriptions-item>
        <el-descriptions-item label="昵称">{{ detailData.nickname ?? '-' }}</el-descriptions-item>
        <el-descriptions-item label="性别">{{ detailData.sex ?? '-' }}</el-descriptions-item>
        <el-descriptions-item label="手机号">{{ detailData.phone ?? '-' }}</el-descriptions-item>
        <el-descriptions-item label="创建人">{{ detailData.createUser ?? '-' }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ detailData.createTime ?? '-' }}</el-descriptions-item>
        <el-descriptions-item label="更新人">{{ detailData.updateUser ?? '-' }}</el-descriptions-item>
        <el-descriptions-item label="更新时间">{{ detailData.updateTime ?? '-' }}</el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <el-button @click="detailVisible = false">关闭</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑用户' : '新增用户'" width="480px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="账号" v-if="!isEdit">
          <el-input v-model="form.userId" />
        </el-form-item>
        <el-form-item label="密码">
          <el-input v-model="form.password" :placeholder="isEdit ? '不填则不修改' : '请输入密码'" show-password />
        </el-form-item>
        <el-form-item label="昵称">
          <el-input v-model="form.nickname" />
        </el-form-item>
        <el-form-item label="性别">
          <el-select v-model="form.sex" style="width: 100%">
            <el-option label="男" value="男" />
            <el-option label="女" value="女" />
          </el-select>
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="form.phone" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="onSave">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { createUser, deleteUser, fetchUserDetail, fetchUsers, updateUser } from '../api/user'
import { useUserStore } from '../stores/user'

const router = useRouter()
const userStore = useUserStore()

const loading = ref(false)
const saving = ref(false)
const tableData = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const detailVisible = ref(false)
const detailLoading = ref(false)
const detailData = ref({})
const isEdit = ref(false)
const editingId = ref(null)

const query = reactive({
  page: 1,
  size: 10,
  nickname: '',
  phone: '',
})

const form = reactive({
  userId: '',
  password: '',
  nickname: '',
  sex: '男',
  phone: '',
})

async function loadData() {
  loading.value = true
  try {
    const res = await fetchUsers({
      page: query.page,
      size: query.size,
      nickname: query.nickname || undefined,
      phone: query.phone || undefined,
    })
    tableData.value = res.data?.records || []
    total.value = Number(res.data?.total || 0)
  } finally {
    loading.value = false
  }
}

function resetQuery() {
  query.nickname = ''
  query.phone = ''
  query.page = 1
  loadData()
}

function resetForm() {
  form.userId = ''
  form.password = ''
  form.nickname = ''
  form.sex = '男'
  form.phone = ''
}

async function openDetail(row) {
  detailVisible.value = true
  detailLoading.value = true
  detailData.value = {}
  try {
    const res = await fetchUserDetail(row.id)
    detailData.value = res.data || {}
  } finally {
    detailLoading.value = false
  }
}

function openCreate() {
  isEdit.value = false
  editingId.value = null
  resetForm()
  dialogVisible.value = true
}

function openEdit(row) {
  isEdit.value = true
  editingId.value = row.id
  form.userId = row.userId
  form.password = ''
  form.nickname = row.nickname
  form.sex = row.sex
  form.phone = row.phone
  dialogVisible.value = true
}

async function onSave() {
  saving.value = true
  try {
    if (isEdit.value) {
      await updateUser(editingId.value, {
        password: form.password || undefined,
        nickname: form.nickname,
        sex: form.sex,
        phone: form.phone,
      })
      ElMessage.success('更新成功')
    } else {
      await createUser({ ...form })
      ElMessage.success('创建成功')
    }
    dialogVisible.value = false
    loadData()
  } finally {
    saving.value = false
  }
}

async function onDelete(row) {
  await ElMessageBox.confirm(`确认删除用户 ${row.userId} 吗？`, '提示', { type: 'warning' })
  await deleteUser(row.id)
  ElMessage.success('删除成功')
  loadData()
}

function onLogout() {
  userStore.logout()
  router.push('/login')
}

onMounted(loadData)
</script>

<style scoped>
.page {
  max-width: 1200px;
  margin: 0 auto;
  padding: 24px;
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

h2 {
  margin: 0;
}

.sub {
  color: #888;
  font-size: 13px;
}

.toolbar {
  display: flex;
  gap: 10px;
  margin-bottom: 16px;
  flex-wrap: wrap;
}

.pager {
  margin-top: 16px;
  display: flex;
  justify-content: flex-end;
}
</style>
