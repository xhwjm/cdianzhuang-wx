<template>
  <div class="charger-page">
    <el-card class="search-card" shadow="hover">
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="关键词">
          <el-input v-model="searchForm.keyword" placeholder="充电桩名称/编号" clearable />
        </el-form-item>
        <el-form-item label="所属站点">
          <el-select v-model="searchForm.stationId" placeholder="选择站点" clearable style="width: 180px">
            <el-option v-for="item in stationList" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon> 搜索
          </el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card class="table-card" shadow="hover">
      <template #header>
        <div class="card-header">
          <span>充电桩管理</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon> 新增充电桩
          </el-button>
        </div>
      </template>

      <el-table :data="tableData" v-loading="loading" stripe border>
        <el-table-column type="index" width="60" align="center" />
        <el-table-column prop="code" label="编号" width="120" />
        <el-table-column prop="name" label="名称" width="150" />
        <el-table-column prop="stationName" label="所属站点" width="150" />
        <el-table-column prop="type" label="类型" width="100">
          <template #default="{ row }">
            <el-tag :type="row.type === 1 ? 'success' : row.type === 2 ? 'warning' : 'info'">
              {{ row.type === 1 ? '直流快充' : row.type === 2 ? '交流慢充' : '其他' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="power" label="功率" width="100" />
        <el-table-column prop="price" label="价格(元/度)" width="120">
          <template #default="{ row }">
            <span style="color: #f56c6c; font-weight: bold;">{{ row.price }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-switch
              v-model="row.status"
              :active-value="1"
              :inactive-value="0"
              @change="(val) => handleStatusChange(row, val)"
            />
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" width="360" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="handleEdit(row)">
              <el-icon><Edit /></el-icon> 编辑
            </el-button>
            <el-button type="info" size="small" @click="handleManageGun(row)">
              <el-icon><Connection /></el-icon> 充电枪
            </el-button>
            <el-button type="success" size="small" @click="handleQrcode(row)">
              <el-icon><Picture /></el-icon> 二维码
            </el-button>
            <el-button type="danger" size="small" @click="handleDelete(row)">
              <el-icon><Delete /></el-icon> 删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        class="pagination"
        v-model:current-page="page"
        v-model:page-size="size"
        :total="total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="handleSizeChange"
        @current-change="handlePageChange"
      />
    </el-card>

    <!-- 充电桩表单弹窗 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="600px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="所属站点" prop="stationId">
          <el-select v-model="form.stationId" placeholder="选择站点" style="width: 100%">
            <el-option v-for="item in stationList" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="编号" prop="code">
          <el-input v-model="form.code" placeholder="如：CDZ-001" />
        </el-form-item>
        <el-form-item label="名称" prop="name">
          <el-input v-model="form.name" placeholder="如：快充桩A01" />
        </el-form-item>
        <el-form-item label="类型" prop="type">
          <el-radio-group v-model="form.type">
            <el-radio :label="1">直流快充</el-radio>
            <el-radio :label="2">交流慢充</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="功率" prop="power">
          <el-input v-model="form.power" placeholder="如：120kW">
            <template #append>kW</template>
          </el-input>
        </el-form-item>
        <el-form-item label="价格" prop="price">
          <el-input-number v-model="form.price" :min="0" :precision="2" :step="0.1" style="width: 100%" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio :label="1">正常</el-radio>
            <el-radio :label="0">停用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <!-- 充电枪管理弹窗 -->
    <el-dialog v-model="gunDialogVisible" :title="currentCharger?.name + ' - 充电枪管理'" width="700px">
      <div class="gun-header">
        <el-button type="primary" size="small" @click="handleAddGun">
          <el-icon><Plus /></el-icon> 新增充电枪
        </el-button>
      </div>
      <el-table :data="gunList" v-loading="gunLoading" stripe border size="small">
        <el-table-column type="index" width="50" align="center" />
        <el-table-column prop="code" label="编号" width="120" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 0 ? 'success' : row.status === 1 ? 'danger' : 'info'">
              {{ row.status === 0 ? '空闲' : row.status === 1 ? '充电中' : '故障' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" />
        <el-table-column label="操作" width="180">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="handleEditGun(row)">编辑</el-button>
            <el-button type="danger" size="small" @click="handleDeleteGun(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>

    <!-- 充电枪表单弹窗 -->
    <el-dialog v-model="gunFormVisible" :title="gunForm.id ? '编辑充电枪' : '新增充电枪'" width="400px">
      <el-form :model="gunForm" ref="gunFormRef" label-width="80px">
        <el-form-item label="编号" prop="code">
          <el-input v-model="gunForm.code" placeholder="如：GUN-001" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="gunForm.status">
            <el-radio :label="0">空闲</el-radio>
            <el-radio :label="1">充电中</el-radio>
            <el-radio :label="2">故障</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="gunFormVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmitGun">确定</el-button>
      </template>
    </el-dialog>

    <!-- 二维码弹窗 -->
    <el-dialog v-model="qrcodeVisible" title="充电桩二维码" width="400px" align-center>
      <div style="text-align: center;">
        <img v-if="qrcodeUrl" :src="qrcodeUrl" style="width: 300px; height: 300px;" />
        <p style="margin-top: 10px; color: #666;">充电桩编号：{{ qrcodeChargerId }}</p>
      </div>
      <template #footer>
        <el-button @click="qrcodeVisible = false">关闭</el-button>
        <el-button type="primary" @click="downloadQrcode">下载二维码</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Plus, Edit, Delete, Connection, Picture } from '@element-plus/icons-vue'
import { getChargerList, getStationSelectList, addCharger, updateCharger, deleteCharger, getGunList, addGun, updateGun, deleteGun } from '@/api/charger'
import request from '@/api/request'

const loading = ref(false)
const gunLoading = ref(false)
const tableData = ref([])
const stationList = ref([])
const gunList = ref([])
const page = ref(1)
const size = ref(10)
const total = ref(0)
const dialogVisible = ref(false)
const dialogTitle = ref('')
const gunDialogVisible = ref(false)
const gunFormVisible = ref(false)
const currentCharger = ref(null)
const formRef = ref(null)
const gunFormRef = ref(null)
const qrcodeVisible = ref(false)
const qrcodeUrl = ref('')
const qrcodeChargerId = ref(null)

const searchForm = reactive({
  keyword: '',
  stationId: null
})

const form = reactive({
  id: null,
  stationId: null,
  code: '',
  name: '',
  type: 1,
  power: '',
  price: 1.00,
  status: 1
})

const gunForm = reactive({
  id: null,
  chargerId: null,
  code: '',
  status: 0
})

const rules = {
  stationId: [{ required: true, message: '请选择所属站点', trigger: 'change' }],
  code: [{ required: true, message: '请输入编号', trigger: 'blur' }],
  name: [{ required: true, message: '请输入名称', trigger: 'blur' }],
  type: [{ required: true, message: '请选择类型', trigger: 'change' }],
  power: [{ required: true, message: '请输入功率', trigger: 'blur' }],
  price: [{ required: true, message: '请输入价格', trigger: 'blur' }]
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await getChargerList({
      page: page.value,
      size: size.value,
      keyword: searchForm.keyword,
      stationId: searchForm.stationId
    })
    tableData.value = res.data.records
    total.value = res.data.total
  } catch (error) {
    console.error(error)
  }
  loading.value = false
}

const loadStations = async () => {
  try {
    const res = await getStationSelectList()
    stationList.value = res.data
  } catch (error) {
    console.error(error)
  }
}

const handleSearch = () => {
  page.value = 1
  loadData()
}

const resetSearch = () => {
  searchForm.keyword = ''
  searchForm.stationId = null
  page.value = 1
  loadData()
}

const handleAdd = () => {
  dialogTitle.value = '新增充电桩'
  form.id = null
  form.stationId = null
  form.code = ''
  form.name = ''
  form.type = 1
  form.power = ''
  form.price = 1.00
  form.status = 1
  dialogVisible.value = true
}

const handleEdit = (row) => {
  dialogTitle.value = '编辑充电桩'
  Object.assign(form, row)
  dialogVisible.value = true
}

const handleStatusChange = async (row, val) => {
  try {
    await updateCharger({ ...row, status: val })
    ElMessage.success('状态更新成功')
  } catch (error) {
    row.status = val === 1 ? 0 : 1
    ElMessage.error('状态更新失败')
  }
}

const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (valid) {
      try {
        if (form.id) {
          await updateCharger(form)
          ElMessage.success('更新成功')
        } else {
          await addCharger(form)
          ElMessage.success('添加成功')
        }
        dialogVisible.value = false
        loadData()
      } catch (error) {
        ElMessage.error('操作失败')
      }
    }
  })
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定删除该充电桩吗？', '提示', { type: 'warning' })
    .then(async () => {
      await deleteCharger(row.id)
      ElMessage.success('删除成功')
      loadData()
    })
    .catch(() => {})
}

const handleManageGun = async (row) => {
  currentCharger.value = row
  gunDialogVisible.value = true
  gunLoading.value = true
  try {
    const res = await getGunList(row.id)
    gunList.value = res.data
  } catch (error) {
    console.error(error)
  }
  gunLoading.value = false
}

const handleAddGun = () => {
  gunForm.id = null
  gunForm.chargerId = currentCharger.value.id
  gunForm.code = ''
  gunForm.status = 0
  gunFormVisible.value = true
}

const handleEditGun = (row) => {
  Object.assign(gunForm, row)
  gunFormVisible.value = true
}

const handleSubmitGun = async () => {
  try {
    if (gunForm.id) {
      await updateGun(gunForm)
      ElMessage.success('更新成功')
    } else {
      await addGun(gunForm)
      ElMessage.success('添加成功')
    }
    gunFormVisible.value = false
    const res = await getGunList(currentCharger.value.id)
    gunList.value = res.data
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

const handleDeleteGun = (row) => {
  ElMessageBox.confirm('确定删除该充电枪吗？', '提示', { type: 'warning' })
    .then(async () => {
      await deleteGun(row.id)
      ElMessage.success('删除成功')
      const res = await getGunList(currentCharger.value.id)
      gunList.value = res.data
    })
    .catch(() => {})
}

const handleQrcode = async (row) => {
  qrcodeChargerId.value = row.id
  try {
    const userStore = JSON.parse(localStorage.getItem('user-store') || '{}')
    const token = userStore.state?.token || ''
    const res = await fetch(`/api/admin/charger/qrcode/${row.id}`, {
      headers: token ? { Authorization: 'Bearer ' + token } : {}
    })
    if (!res.ok) throw new Error('获取失败')
    const blob = await res.blob()
    qrcodeUrl.value = URL.createObjectURL(blob)
    qrcodeVisible.value = true
  } catch (error) {
    ElMessage.error('获取二维码失败')
  }
}

const downloadQrcode = () => {
  if (!qrcodeUrl.value) return
  const a = document.createElement('a')
  a.href = qrcodeUrl.value
  a.download = `charger-${qrcodeChargerId.value}.png`
  document.body.appendChild(a)
  a.click()
  document.body.removeChild(a)
}

const handleSizeChange = (val) => {
  size.value = val
  loadData()
}

const handlePageChange = (val) => {
  page.value = val
  loadData()
}

onMounted(() => {
  loadData()
  loadStations()
})
</script>

<style scoped>
.charger-page {
  padding: 20px;
}
.search-card {
  margin-bottom: 20px;
}
.search-form {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}
.table-card {
  margin-bottom: 20px;
}
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.pagination {
  margin-top: 20px;
  justify-content: flex-end;
}
.gun-header {
  margin-bottom: 15px;
}
</style>
