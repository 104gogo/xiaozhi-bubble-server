<template>
  <div class="live-device-management welcome">
    <HeaderBar/>
    
    <!-- 添加内容容器 -->
    <div class="content-container">
      <div class="page-header">
        <h2 class="page-title">设备管理</h2>
        <div class="header-actions">
          <el-button 
            :type="showOnlyOnline ? 'primary' : 'default'" 
            size="small"
            @click="toggleOnlineFilter"
          >
            {{ showOnlyOnline ? '显示全部' : '仅显示在线' }}
          </el-button>
          <el-button size="small" @click="refreshData">
            <i class="el-icon-refresh"></i> 刷新
          </el-button>
        </div>
      </div>

      <!-- 连接设备统计 -->
      <div class="connection-stats">
        <el-card class="stats-card">
          <div class="stats-content">
            <div class="stat-item">
              <div class="stat-number">{{ statistics.online_count }}</div>
              <div class="stat-label">在线设备</div>
            </div>
            <div class="stat-item">
              <div class="stat-number">{{ statistics.total_count }}</div>
              <div class="stat-label">总设备数</div>
            </div>
          </div>
        </el-card>
      </div>

      <!-- 主要内容区域 -->
      <div class="main-content">
        <!-- 左侧设备列表 -->
        <div class="left-panel">
          <el-card class="device-list-card" shadow="never">
            <div slot="header" class="card-header">
              <span>设备列表</span>
              <el-button size="mini" type="primary" @click="showAddDeviceDialog">
                <i class="el-icon-plus"></i> 添加设备
              </el-button>
            </div>
            <div class="device-list">
              <div 
                v-for="device in deviceList" 
                :key="device.deviceId"
                class="device-item"
                :class="{ 'active': selectedDevice && selectedDevice.deviceId === device.deviceId }"
                @click="selectDevice(device)"
              >
                <div class="device-basic-info">
                  <div class="device-id">{{ device.deviceId }}</div>
                  <!-- 超级管理员模式下显示用户信息 -->
                  <div v-if="isSuperAdmin && device.userId" class="device-user-info">
                    <span class="user-label">用户:</span>
                    <span class="user-name">{{ device.username || `ID:${device.userId}` }}</span>
                  </div>
                  <div class="device-status-tags">
                    <el-tag 
                      :type="device.isOnline ? 'success' : 'danger'" 
                      size="mini"
                    >
                      {{ device.isOnline ? '在线' : '离线' }}
                    </el-tag>
                  </div>
                </div>
                <div class="device-meta">
                  <span class="device-alias">{{ device.alias || '未命名设备' }}</span>
                  <div class="device-actions">
                    <el-button 
                      type="primary" 
                      size="mini" 
                      @click.stop="openMessageDialogForDevice(device)"
                      :disabled="!device.isOnline"
                      class="test-device-btn"
                    >
                      测试设备
                    </el-button>
                    <el-button 
                      type="danger" 
                      size="mini" 
                      @click.stop="handleDeleteDevice(device)"
                      class="delete-device-btn"
                      icon="el-icon-delete"
                    >
                      删除
                    </el-button>
                  </div>
                </div>
              </div>
              <div v-if="deviceList.length === 0" class="empty-list">
                <i class="el-icon-box"></i>
                <p>暂无设备</p>
              </div>
            </div>
          </el-card>
        </div>

        <!-- 右侧设备详情和配置 -->
        <div class="right-panel">
          <el-card class="device-detail-card" shadow="never">
            <div slot="header" class="card-header">
              <span>设备详情与配置</span>
            </div>
            <div v-if="selectedDevice" class="device-detail-content">
              <!-- 设备详细信息 -->
              <div class="detail-section">
                <h3>设备信息</h3>
                <div class="detail-grid">
                  <div class="detail-item">
                    <label>MAC地址:</label>
                    <span>{{ selectedDevice.deviceId }}</span>
                  </div>
                  <div class="detail-item">
                    <label>在线状态:</label>
                    <el-tag 
                      :type="selectedDevice.isOnline ? 'success' : 'danger'" 
                      size="mini"
                    >
                      {{ selectedDevice.isOnline ? '在线' : '离线' }}
                    </el-tag>
                  </div>
                  <!-- 超级管理员模式下显示用户信息 -->
                  <div v-if="isSuperAdmin && selectedDevice.userId" class="detail-item">
                    <label>设备用户:</label>
                    <span>{{ selectedDevice.username || `ID:${selectedDevice.userId}` }}</span>
                  </div>
                  <!-- <div class="detail-item">
                    <label>MAC地址:</label>
                    <span>{{ selectedDevice.macAddress || '未知' }}</span>
                  </div> -->
                  <div class="detail-item">
                    <label>客户端IP:</label>
                    <span>{{ selectedDevice.clientIp }}</span>
                  </div>
                  
                  <div class="detail-item">
                    <label>设备型号:</label>
                    <span>{{ selectedDevice.board || '未知' }}</span>
                  </div>
                  <div class="detail-item">
                    <label>固件版本:</label>
                    <span>{{ selectedDevice.appVersion || '未知' }}</span>
                  </div>
                  <div class="detail-item">
                    <label>连接次数:</label>
                    <span>{{ selectedDevice.connectionCount || 0 }}</span>
                  </div>
                  <div class="detail-item">
                    <label>总连接时长:</label>
                    <span>{{ formatDuration(selectedDevice.totalDuration) }}</span>
                  </div>
                  <div class="detail-item" v-if="selectedDevice.lastConnectedAt">
                    <label>上次连接:</label>
                    <span>{{ formatTime(selectedDevice.lastConnectedAt) }}</span>
                  </div>
                </div>
              </div>

              <!-- 设备状态信息 -->
              <div class="detail-section" v-if="hasDeviceStatus">
                <h3>设备状态</h3>
                <div class="detail-grid">
                  <div class="detail-item detail-item-input" v-if="selectedDevice.audioSpeakerVolume !== null && selectedDevice.audioSpeakerVolume !== undefined">
                    <label>音量:</label>
                    <div class="input-container">
                      <el-input
                        v-model="selectedDevice.audioSpeakerVolume"
                        size="mini"
                        :disabled="!selectedDevice.isOnline"
                        @blur="handleAudioVolumeBlur"
                        placeholder="0-100"
                        style="width: 80px;"
                      ></el-input>
                      <span class="unit">%</span>
                    </div>
                  </div>
                  <div class="detail-item detail-item-input" v-if="selectedDevice.screenBrightness !== null && selectedDevice.screenBrightness !== undefined">
                    <label>屏幕亮度:</label>
                    <div class="input-container">
                      <el-input
                        v-model="selectedDevice.screenBrightness"
                        size="mini"
                        :disabled="!selectedDevice.isOnline"
                        @blur="handleScreenBrightnessBlur"
                        placeholder="0-100"
                        style="width: 80px;"
                      ></el-input>
                      <span class="unit">%</span>
                    </div>
                  </div>
                  <div class="detail-item" v-if="selectedDevice.screenTheme">
                    <label>屏幕主题:</label>
                    <span>{{ selectedDevice.screenTheme }}</span>
                  </div>
                  <div class="detail-item" v-if="selectedDevice.batteryLevel !== null && selectedDevice.batteryLevel !== undefined">
                    <label>电池电量:</label>
                    <span>{{ selectedDevice.batteryLevel }}%</span>
                  </div>
                  <div class="detail-item" v-if="selectedDevice.batteryCharging !== null && selectedDevice.batteryCharging !== undefined">
                    <label>充电状态:</label>
                    <el-tag 
                      :type="selectedDevice.batteryCharging === 1 ? 'success' : 'info'" 
                      size="mini"
                    >
                      {{ selectedDevice.batteryCharging === 1 ? '充电中' : '未充电' }}
                    </el-tag>
                  </div>
                  <div class="detail-item" v-if="selectedDevice.networkType">
                    <label>网络类型:</label>
                    <span>{{ selectedDevice.networkType }}</span>
                  </div>
                  <div class="detail-item" v-if="selectedDevice.networkSsid">
                    <label>网络SSID:</label>
                    <span>{{ selectedDevice.networkSsid }}</span>
                  </div>
                  <div class="detail-item" v-if="selectedDevice.networkCarrier">
                    <label>网络运营商:</label>
                    <span>{{ selectedDevice.networkCarrier }}</span>
                  </div>
                </div>
              </div>

              <!-- 发送消息弹出框 -->
              <el-dialog
                :title="currentDevice ? `测试设备 - ${currentDevice.deviceId}` : '测试设备'"
                :visible.sync="messageDialog.visible"
                width="400px"
                :before-close="handleMessageDialogClose"
              >
                <el-form>
                  <el-form-item label="消息类型:">
                    <el-select 
                      v-model="messageDialog.messageType" 
                      placeholder="请选择消息类型"
                      style="width: 100%"
                    >
                      <el-option
                        label="文本消息 (text)"
                        value="text"
                      ></el-option>
                      <el-option
                        label="控制消息 (control)"
                        value="control"
                      ></el-option>
                    </el-select>
                  </el-form-item>
                  <el-form-item label="消息内容:">
                    <el-input
                      type="textarea"
                      :rows="4"
                      placeholder="请输入要发送的消息内容"
                      v-model="messageDialog.content"
                    ></el-input>
                  </el-form-item>
                </el-form>
                <span slot="footer" class="dialog-footer">
                  <el-button @click="handleMessageDialogClose">取 消</el-button>
                  <el-button 
                    type="primary" 
                    @click="sendMessage" 
                    :loading="messageDialog.loading"
                    :disabled="!messageDialog.content.trim()"
                  >
                    确 定
                  </el-button>
                </span>
              </el-dialog>
            </div>
            <div v-else class="no-device-selected">
              <i class="el-icon-monitor"></i>
              <p>请从左侧选择一个设备</p>
            </div>
          </el-card>
        </div>
      </div>
    </div>
    
    <!-- 添加设备弹出框 -->
    <el-dialog
      title="添加设备"
      :visible.sync="addDeviceDialog.visible"
      width="500px"
      :before-close="handleAddDeviceDialogClose"
    >
      <el-form ref="addDeviceForm" :model="addDeviceDialog.form" :rules="addDeviceRules" label-width="120px">
        <el-form-item label="设备MAC地址" prop="deviceId">
          <el-input
            v-model="addDeviceDialog.form.deviceId"
            placeholder="请输入设备的MAC地址，如：AA:BB:CC:DD:EE:FF"
          ></el-input>
          <div class="form-tip">这是设备的唯一标识符，必须是MAC地址格式</div>
        </el-form-item>
        <el-form-item label="设备别名" prop="alias">
          <el-input
            v-model="addDeviceDialog.form.alias"
            placeholder="为设备起一个容易识别的名称（可选）"
          ></el-input>
        </el-form-item>
      </el-form>
      <span slot="footer" class="dialog-footer">
        <el-button @click="handleAddDeviceDialogClose">取 消</el-button>
        <el-button 
          type="primary" 
          @click="handleAddDevice" 
          :loading="addDeviceDialog.loading"
        >
          确 定
        </el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
import HeaderBar from '../components/HeaderBar.vue'
import DeviceApi from '../apis/module/device'
import AgentApi from '../apis/module/agent'
import { mapGetters } from 'vuex'

export default {
  name: 'LiveDeviceManagement',
  components: {
    HeaderBar
  },
  data() {
    return {
      loading: false,
      showOnlyOnline: false, // 默认显示所有设备
      deviceList: [],
      selectedDevice: null,
      statistics: {
        total_count: 0,
        online_count: 0,
        offline_count: 0,
        living_count: 0
      },
      refreshTimer: null,
      // 设备bubbble状态数据
      deviceLiveStatusMap: {}, // deviceId -> status info
      liveConfig: {
        selectedRoom: null // 选中的房间对象
      },
      configLoading: false,
      liveActionLoading: false,
      // 发送消息弹出框相关数据
      messageDialog: {
        visible: false,
        content: '',
        messageType: 'text', // 默认为文本消息
        loading: false
      },
      // 当前消息对话的设备
      currentDevice: null,
      // 添加设备弹出框相关数据
      addDeviceDialog: {
        visible: false,
        loading: false,
        form: {
          deviceId: '',
          alias: ''
        }
      },
      // 添加设备表单验证规则
      addDeviceRules: {
        deviceId: [
          { required: true, message: '请输入设备MAC地址', trigger: 'blur' },
          { min: 1, max: 100, message: '设备MAC地址长度不能超过100个字符', trigger: 'blur' }
        ]
      }
    }
  },
  computed: {
    ...mapGetters(['getIsSuperAdmin']),
    isSuperAdmin() {
      return this.getIsSuperAdmin;
    },
    // 获取当前选中房间的类型名称
    selectedRoomTypeName() {
      if (!this.liveConfig.selectedRoom || !this.liveConfig.selectedRoom.roomType) {
        return '未设置';
      }
      return '房间功能已移除';
    },
    // 判断是否有设备状态信息
    hasDeviceStatus() {
      if (!this.selectedDevice) return false;
      
      return (
        (this.selectedDevice.audioSpeakerVolume !== null && this.selectedDevice.audioSpeakerVolume !== undefined) ||
        (this.selectedDevice.screenBrightness !== null && this.selectedDevice.screenBrightness !== undefined) ||
        this.selectedDevice.screenTheme ||
        (this.selectedDevice.batteryLevel !== null && this.selectedDevice.batteryLevel !== undefined) ||
        (this.selectedDevice.batteryCharging !== null && this.selectedDevice.batteryCharging !== undefined) ||
        this.selectedDevice.networkType ||
        this.selectedDevice.networkSsid ||
        this.selectedDevice.networkCarrier
      );
    }
  },
  mounted() {
    this.loadDeviceList()
    this.loadDeviceLiveStatus()
    // 每30秒自动刷新一次
    this.refreshTimer = setInterval(() => {
      this.loadDeviceList()
      this.loadDeviceLiveStatus()
    }, 30000)
  },
  beforeDestroy() {
    if (this.refreshTimer) {
      clearInterval(this.refreshTimer)
    }
  },
  methods: {
    // 获取设备bubbble状态
    getDeviceLiveStatus(deviceId) {
      const statusInfo = this.deviceLiveStatusMap[deviceId]
      return statusInfo ? statusInfo.status : 'idle'
    },
    
    // 获取选中设备的bubbble详细信息
    getSelectedDeviceLiveInfo() {
      if (!this.selectedDevice) return null
      return this.deviceLiveStatusMap[this.selectedDevice.deviceId] || null
    },
    
    // 格式化时间戳
    formatTimestamp(timestamp) {
      if (!timestamp || timestamp === 0) return ''
      try {
        let ts = timestamp
        
        // 处理不同类型的时间戳
        if (typeof timestamp === 'string') {
          // 如果是字符串，尝试解析为数字
          ts = parseInt(timestamp)
          if (isNaN(ts)) {
            // 如果不能解析为数字，可能是日期字符串
            ts = new Date(timestamp).getTime()
          }
        } else if (typeof timestamp === 'number') {
          ts = timestamp
        } else {
          console.warn('不支持的时间戳类型:', typeof timestamp, timestamp)
          return '时间格式错误'
        }
        
        // 如果时间戳无效，返回空
        if (isNaN(ts) || ts <= 0) {
          console.warn('无效的时间戳值:', ts, '原始值:', timestamp)
          return ''
        }
        
        // 确保时间戳在合理范围内（1970年之后，2100年之前）
        if (ts < 0 || ts > 4102444800000) { // 2100年的时间戳
          console.warn('时间戳超出合理范围:', ts)
          return '时间超出范围'
        }
        
        const date = new Date(ts)
        
        // 检查日期是否有效
        if (isNaN(date.getTime())) {
          console.warn('无效的日期对象:', date, '时间戳:', ts)
          return '时间格式错误'
        }
        
        return date.toLocaleString('zh-CN', {
          year: 'numeric',
          month: '2-digit',
          day: '2-digit',
          hour: '2-digit',
          minute: '2-digit',
          second: '2-digit'
        })
      } catch (e) {
        console.error('格式化时间戳失败:', e, '原始时间戳:', timestamp)
        return '时间格式错误'
      }
    },
    
    // 加载设备bubbble状态列表
    loadDeviceLiveStatus() {
      DeviceApi.getDeviceLiveStatusList((response) => {
        if (response.code === 0 && response.data) {
          const statusMap = {}
          response.data.forEach(item => {
            statusMap[item.deviceId] = {
              status: item.status,
              roomUrl: item.roomUrl,
              startTime: item.startTime,
              isOnline: item.isOnline
            }
          })
          this.deviceLiveStatusMap = statusMap
        } else {
          console.warn('获取设备bubbble状态失败:', response.msg)
        }
      })
    },
    
    getDeviceLiveConfigsSafely() {
      try {
        const raw = localStorage.getItem('deviceLiveConfigs')
        if (!raw) return {}
        const parsed = JSON.parse(raw)
        if (parsed && typeof parsed === 'object' && !Array.isArray(parsed)) {
          return parsed
        }
        return {}
      } catch (e) {
        return {}
      }
    },
    setDeviceLiveConfigsSafely(configs) {
      try {
        localStorage.setItem('deviceLiveConfigs', JSON.stringify(configs))
      } catch (e) {
        // swallow
      }
    },
    loadDeviceList() {
      this.loading = true
      const params = {
        online_only: this.showOnlyOnline
      }
      
      DeviceApi.getLiveDevices(params, (response) => {
        this.loading = false
        if (response.code === 0) {
          this.deviceList = response.data || []
          
          // 按用户分组排序，组内按bubbble中 > 在线 > 离线排序，用户组按重要性排序
          this.deviceList.sort((a, b) => {
            const aUserId = a.userId || 'unknown'
            const bUserId = b.userId || 'unknown'
            const aUsername = a.username || `用户${aUserId}`
            const bUsername = b.username || `用户${bUserId}`
            
            // 如果是同一用户，按设备状态排序
            if (aUserId === bUserId) {
              const aLiveStatus = this.getDeviceLiveStatus(a.deviceId)
              const bLiveStatus = this.getDeviceLiveStatus(b.deviceId)
              const aIsOnline = a.isOnline === 1
              const bIsOnline = b.isOnline === 1
              
              // bubbble中的设备优先级最高
              if (aLiveStatus === 'living' && bLiveStatus !== 'living') return -1
              if (bLiveStatus === 'living' && aLiveStatus !== 'living') return 1
              
              // 如果都在bubbble或都不在bubbble，则按在线状态排序
              if (aIsOnline && !bIsOnline) return -1
              if (bIsOnline && !aIsOnline) return 1
              
              // 如果状态相同，按设备ID排序
              return a.deviceId.localeCompare(b.deviceId)
            }
            
            // 不同用户，按用户组重要性排序
            const aUserDevices = this.deviceList.filter(d => (d.userId || 'unknown') === aUserId)
            const bUserDevices = this.deviceList.filter(d => (d.userId || 'unknown') === bUserId)
            
            // 计算用户组的重要性得分
            const getUserGroupScore = (userDevices) => {
              let score = 0
              for (const device of userDevices) {
                const liveStatus = this.getDeviceLiveStatus(device.deviceId)
                const isOnline = device.isOnline === 1
                
                if (liveStatus === 'living') {
                  score += 1000 // bubbble中权重最高
                } else if (isOnline) {
                  score += 100 // 在线权重次之
                } else {
                  score += 1 // 离线权重最低
                }
              }
              return score
            }
            
            const aScore = getUserGroupScore(aUserDevices)
            const bScore = getUserGroupScore(bUserDevices)
            
            // 按得分降序排序，得分高的用户组排在前面
            if (aScore !== bScore) {
              return bScore - aScore
            }
            
            // 得分相同时按用户名排序
            return aUsername.localeCompare(bUsername, 'zh-CN')
          })
          
          this.calculateStatistics()
          
          if (this.selectedDevice) {
            const currentDevice = this.deviceList.find(d => d.deviceId === this.selectedDevice.deviceId)
            if (!currentDevice) {
              this.selectedDevice = null
              this.liveConfig.selectedRoom = null
            } else {
              // 使用本地配置为准
              this.selectDevice(currentDevice)
            }
          } else if (this.deviceList.length > 0) {
            this.selectDevice(this.deviceList[0])
          }
        } else {
          this.$message.error(response.msg || '获取设备列表失败')
        }
      })
    },
    
    calculateStatistics() {
      const totalCount = this.deviceList.length
      const onlineCount = this.deviceList.filter(device => device.isOnline === 1).length
      const offlineCount = totalCount - onlineCount
      const livingCount = this.deviceList.filter(device => this.getDeviceLiveStatus(device.deviceId) === 'living').length
      
      this.statistics = {
        total_count: totalCount,
        online_count: onlineCount,
        offline_count: offlineCount,
        living_count: livingCount
      }
    },
    
    selectDevice(device) {
      this.selectedDevice = device
      
      // Room 功能已移除
      this.liveConfig.selectedRoom = null
    },
    
    saveLiveConfig() {
      this.$message.info('房间功能已移除')
    },
    
    startLive() {
      this.$message.info('直播功能已移除')
    },
    
    stopLive() {
      if (!this.selectedDevice) return
      
      this.liveActionLoading = true
      // 调用停止bubbble接口
      DeviceApi.stopLive(this.selectedDevice.deviceId, (response) => {
        this.liveActionLoading = false
        if (response.code === 0) {
          this.$message.success('bubbble已停止')
          // 立即刷新bubbble状态
          this.loadDeviceLiveStatus()
        } else {
          this.$message.error(response.msg || '停止bubbble失败')
        }
      })
    },
    
    toggleOnlineFilter() {
      this.showOnlyOnline = !this.showOnlyOnline
      this.loadDeviceList()
    },
    
    refreshData() {
      this.loadDeviceList()
      this.loadDeviceLiveStatus()
      this.$message.success('数据已刷新')
    },
    
    formatTime(timeStr) {
      if (!timeStr) return ''
      try {
        return timeStr.replace('T', ' ').substring(0, 19)
      } catch (e) {
        return timeStr
      }
    },
    
    formatDuration(seconds) {
      if (!seconds || seconds === 0) return '0秒'
      
      const hours = Math.floor(seconds / 3600)
      const minutes = Math.floor((seconds % 3600) / 60)
      const secs = seconds % 60
      
      let result = ''
      if (hours > 0) result += `${hours}小时`
      if (minutes > 0) result += `${minutes}分钟`
      if (secs > 0 || result === '') result += `${secs}秒`
      
      return result
    },

    
    // 打开发送消息弹出框 (旧方法，保留兼容性)
    openMessageDialog() {
      if (!this.selectedDevice) {
        this.$message.warning('请先选择一个设备');
        return;
      }
      
      this.currentDevice = this.selectedDevice;
      this.messageDialog.visible = true;
      this.messageDialog.content = '';
      this.messageDialog.loading = false;
    },

    // 为指定设备打开发送消息弹出框
    openMessageDialogForDevice(device) {
      if (!device.isOnline) {
        this.$message.warning('设备不在线，无法发送消息');
        return;
      }
      
      this.currentDevice = device;
      this.messageDialog.visible = true;
      this.messageDialog.content = '';
      this.messageDialog.messageType = 'text'; // 重置为默认值
      this.messageDialog.loading = false;
    },
    
    // 关闭发送消息弹出框
    handleMessageDialogClose() {
      this.messageDialog.visible = false;
      this.messageDialog.content = '';
      this.messageDialog.messageType = 'text'; // 重置为默认值
      this.messageDialog.loading = false;
      this.currentDevice = null;
    },
    
    // 发送消息
    sendMessage() {
      if (!this.currentDevice) {
        this.$message.warning('请先选择一个设备');
        return;
      }
      
      if (!this.messageDialog.content.trim()) {
        this.$message.warning('请输入消息内容');
        return;
      }
      
      this.messageDialog.loading = true;
      
      // 构造消息参数
      const messageParams = {
        deviceId: this.currentDevice.deviceId,
        content: this.messageDialog.content,
        messageType: this.messageDialog.messageType, // 使用选择的消息类型
        sender: '管理员'
      };
      
      // 调用发送消息接口
      DeviceApi.sendMessageToDevice(messageParams, (response) => {
        this.messageDialog.loading = false;
        if (response.code === 0) {
          this.$message.success('消息发送成功');
          this.handleMessageDialogClose();
        } else {
          this.$message.error(response.msg || '消息发送失败');
        }
      });
    },



    // 显示添加设备弹出框
    showAddDeviceDialog() {
      this.addDeviceDialog.visible = true;
      this.addDeviceDialog.form = {
        deviceId: '',
        alias: ''
      };
    },

    // 关闭添加设备弹出框
    handleAddDeviceDialogClose() {
      this.addDeviceDialog.visible = false;
      this.addDeviceDialog.loading = false;
      this.addDeviceDialog.form = {
        deviceId: '',
        alias: ''
      };
      // 清除表单验证
      if (this.$refs.addDeviceForm) {
        this.$refs.addDeviceForm.clearValidate();
      }
    },

    // 处理添加设备
    handleAddDevice() {
      this.$refs.addDeviceForm.validate((valid) => {
        if (valid) {
          this.addDeviceDialog.loading = true;
          
          // 调用添加设备接口
          DeviceApi.addLiveDevice(this.addDeviceDialog.form)
            .then(() => {
              this.$message.success('设备添加成功');
              this.handleAddDeviceDialogClose();
              // 刷新设备列表
              this.loadDeviceList();
            })
            .catch((error) => {
              console.error('添加设备失败:', error);
              this.$message.error('设备添加失败，可能已被其他用户绑定');
            })
            .finally(() => {
              this.addDeviceDialog.loading = false;
            });
        }
      });
    },

    // 删除设备方法
    handleDeleteDevice(device) {
      this.$confirm(
        `确认要永久删除设备 "${device.deviceId}" 吗？\n此操作不可恢复，设备数据将被彻底清除。`, 
        '危险操作', 
        {
          confirmButtonText: '确认删除',
          cancelButtonText: '取消',
          type: 'error',
          dangerouslyUseHTMLString: true
        }
      ).then(() => {
        DeviceApi.deleteDevice(device.deviceId, (response) => {
          if (response.data.code === 0) {
            this.$message.success({
              message: '设备删除成功',
              showClose: true
            });
            // 如果删除的是当前选中的设备，清空选择
            if (this.selectedDevice && this.selectedDevice.deviceId === device.deviceId) {
              this.selectedDevice = null;
              this.liveConfig.selectedRoom = null;
            }
            // 刷新设备列表
            this.loadDeviceList();
            // 清除localStorage中的设备数据
            this.removeDeviceFromLocalStorage(device.deviceId);
          } else {
            this.$message.error({
              message: response.data.msg || '设备删除失败',
              showClose: true
            });
          }
        });
      }).catch(() => {
        // 用户取消删除
      });
    },

    // 清除localStorage中指定设备的数据
    removeDeviceFromLocalStorage(deviceId) {
      try {
        // 获取现有的设备连接信息
        const storageKeys = Object.keys(localStorage);
        storageKeys.forEach(key => {
          // 清除与该设备相关的所有localStorage数据
          if (key.includes(deviceId) || 
              (key.includes('device_') && localStorage.getItem(key) && 
               JSON.stringify(localStorage.getItem(key)).includes(deviceId))) {
            localStorage.removeItem(key);
          }
        });
        
        // 特别处理deviceLiveConfigs
        const configs = this.getDeviceLiveConfigsSafely();
        if (configs[deviceId]) {
          delete configs[deviceId];
          this.setDeviceLiveConfigsSafely(configs);
        }
        
        console.log('已清除localStorage中的设备数据:', deviceId);
      } catch (error) {
        console.error('清除localStorage设备数据时出错:', error);
      }
    },

    // 校验数值范围
    validateRange(value, min = 0, max = 100) {
      const num = parseInt(value);
      if (isNaN(num)) {
        return false;
      }
      return num >= min && num <= max;
    },

    // 处理音响音量输入框失焦
    handleAudioVolumeBlur(event) {
      if (!this.selectedDevice || !this.selectedDevice.isOnline) {
        return;
      }
      
      const value = event.target.value;
      
      // 校验数值范围
      if (!this.validateRange(value)) {
        this.$message.error('音响音量必须是0-100之间的数字');
        // 恢复原值
        this.$nextTick(() => {
          event.target.value = this.selectedDevice.audioSpeakerVolume;
        });
        return;
      }
      
      const numValue = parseInt(value);
      
      // 检查数值是否发生变化
      if (numValue === this.selectedDevice.audioSpeakerVolume) {
        console.log('音响音量未发生变化，跳过发送控制消息');
        return;
      }
      
      this.selectedDevice.audioSpeakerVolume = numValue;
      
      // 构造控制消息
      const messageParams = {
        deviceId: this.selectedDevice.deviceId,
        content: JSON.stringify({
          type: 'audio_speaker_volume',
          data: numValue
        }),
        messageType: 'control',
        sender: '管理员'
      };
      
      // 发送控制消息
      DeviceApi.sendMessageToDevice(messageParams, (response) => {
        if (response.code === 0) {
          console.log('音响音量设置成功:', numValue);
          this.$message.success('音响音量设置成功');
        } else {
          console.error('音响音量设置失败:', response.msg);
          this.$message.error('音响音量设置失败');
        }
      });
    },

    // 处理屏幕亮度输入框失焦
    handleScreenBrightnessBlur(event) {
      if (!this.selectedDevice || !this.selectedDevice.isOnline) {
        return;
      }
      
      const value = event.target.value;
      
      // 校验数值范围
      if (!this.validateRange(value)) {
        this.$message.error('屏幕亮度必须是0-100之间的数字');
        // 恢复原值
        this.$nextTick(() => {
          event.target.value = this.selectedDevice.screenBrightness;
        });
        return;
      }
      
      const numValue = parseInt(value);
      
      // 检查数值是否发生变化
      if (numValue === this.selectedDevice.screenBrightness) {
        console.log('屏幕亮度未发生变化，跳过发送控制消息');
        return;
      }
      
      this.selectedDevice.screenBrightness = numValue;
      
      // 构造控制消息
      const messageParams = {
        deviceId: this.selectedDevice.deviceId,
        content: JSON.stringify({
          type: 'screen_brightness',
          data: numValue
        }),
        messageType: 'control',
        sender: '管理员'
      };
      
      // 发送控制消息
      DeviceApi.sendMessageToDevice(messageParams, (response) => {
        if (response.code === 0) {
          console.log('屏幕亮度设置成功:', numValue);
          this.$message.success('屏幕亮度设置成功');
        } else {
          console.error('屏幕亮度设置失败:', response.msg);
          this.$message.error('屏幕亮度设置失败');
        }
      });
    },

    // 处理新增bubbble间
  }
}
</script>

<style scoped>
.live-device-management {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

.welcome {
  background: linear-gradient(to bottom right, #dce8ff, #e4eeff, #e6cbfd) center;
}

.content-container {
  max-width: 1400px;
  margin: 0 auto;
  padding: 0 20px;
  flex: 1;
  width: 100%;
}

.page-header {
  padding: 20px 0px 0px 0px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.page-title {
  margin: 0;
  color: #303133;
  font-size: 20px;
  font-weight: 500;
}

.connection-stats {
  padding: 20px 0 0 0;
}

.stats-card {
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.stats-content {
  display: flex;
  justify-content: flex-start;
  align-items: center;
  height: 80px;
}

.stat-item {
  text-align: center;
  padding: 0 30px;
  border-right: 1px solid #EBEEF5;
}

.stat-item:last-child {
  border-right: none;
}

.stat-number {
  font-size: 28px;
  font-weight: bold;
  color: #606266;
  margin-bottom: 5px;
}

.stat-item:first-child .stat-number {
  color: #67C23A;
}

.stat-item:nth-child(2) .stat-number {
  color: #E6A23C;
}

.stat-label {
  font-size: 14px;
  color: #909399;
}

.main-content {
  display: flex;
  padding: 20px 0;
  gap: 20px;
  margin-bottom: 20px;
}

.left-panel {
  flex: 1;
  max-width: 400px;
}

.right-panel {
  flex: 2;
}

.device-list-card,
.device-detail-card {
  min-height: 400px;
}

.device-list-card >>> .el-card__body,
.device-detail-card >>> .el-card__body {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.device-list {
  flex: 1;
}

.device-list::-webkit-scrollbar {
  width: 6px;
}

.device-list::-webkit-scrollbar-track {
  background: #f1f1f1;
  border-radius: 3px;
}

.device-list::-webkit-scrollbar-thumb {
  background: #c1c1c1;
  border-radius: 3px;
}

.device-list::-webkit-scrollbar-thumb:hover {
  background: #a8a8a8;
}

.device-detail-content {
  padding: 20px;
  /* 移除滚动条相关样式 */
}

.device-detail-content::-webkit-scrollbar {
  width: 6px;
}

.device-detail-content::-webkit-scrollbar-track {
  background: #f1f1f1;
  border-radius: 3px;
}

.device-detail-content::-webkit-scrollbar-thumb {
  background: #c1c1c1;
  border-radius: 3px;
}

.device-detail-content::-webkit-scrollbar-thumb:hover {
  background: #a8a8a8;
}

.device-item {
  padding: 12px 15px;
  border-bottom: 1px solid #EBEEF5;
  cursor: pointer;
  transition: background-color 0.2s;
}

.device-item:hover {
  background-color: #f5f7fa;
}

.device-item.active {
  background-color: #ecf5ff;
  border-left: 3px solid #409EFF;
}

.device-basic-info {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 5px;
}

.device-status-tags {
  display: flex;
  gap: 5px;
  align-items: center;
}

.live-status-tag {
  margin-left: 5px;
}

.device-id {
  font-weight: 500;
  color: #303133;
  font-size: 14px;
}

.device-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 12px;
  color: #909399;
}

.device-actions {
  display: flex;
  gap: 5px;
  align-items: center;
}

.test-device-btn {
  padding: 4px 8px !important;
  font-size: 11px !important;
  height: auto !important;
  line-height: 1.2 !important;
}

.delete-device-btn {
  padding: 4px 8px !important;
  font-size: 11px !important;
  height: auto !important;
  line-height: 1.2 !important;
}

.empty-list {
  text-align: center;
  padding: 40px 0;
  color: #909399;
}

.empty-list i {
  font-size: 48px;
  margin-bottom: 10px;
}

.no-device-selected {
  text-align: center;
  padding: 60px 20px;
  color: #909399;
}

.no-device-selected i {
  font-size: 48px;
  margin-bottom: 10px;
}

.detail-section {
  margin-bottom: 25px;
}

.detail-section h3 {
  margin: 0 0 15px 0;
  color: #303133;
  font-size: 16px;
  font-weight: 500;
  text-align: left;
}

.card-header {
  text-align: left;
}

.card-header span {
  text-align: left;
}

.detail-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 15px;
}

.detail-item {
  display: flex;
  align-items: center;
}

.detail-item label {
  width: 80px;
  color: #606266;
  font-size: 14px;
  margin-right: 10px;
}

.detail-item span {
  color: #303133;
  font-size: 14px;
  text-align: left;
}

.detail-item .el-tag {
  flex: none;
  width: auto;
}

/* 输入框样式 */
.detail-item-input {
  display: flex;
  align-items: center;
}

.detail-item-input label {
  width: 80px;
  flex-shrink: 0;
}

.input-container {
  display: flex;
  align-items: center;
  gap: 5px;
}

.input-container .unit {
  color: #606266;
  font-size: 14px;
}

.live-config {
  margin-bottom: 20px;
}

.live-config >>> .el-form-item {
  margin-bottom: 0;
}

/* 房间详情显示样式 - 参考设备信息样式 */
.room-details-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 15px;
  margin-top: 15px;
}

/* 响应式：小屏幕时改为单列 */
@media (max-width: 768px) {
  .room-details-grid {
    grid-template-columns: 1fr;
    gap: 8px;
  }
}

.live-status-info {
  margin-bottom: 20px;
  padding: 15px;
}

.live-status-info .status-item {
  display: flex;
  align-items: center;
  margin-bottom: 8px;
}

.live-status-info .status-item:last-child {
  margin-bottom: 0;
}

.live-status-info .status-item label {
  width: 80px;
  color: #606266;
  font-size: 14px;
  margin-right: 10px;
  font-weight: 500;
}

.live-status-info .status-item span {
  color: #303133;
  font-size: 14px;
}

.live-actions {
  display: flex;
  flex-direction: row;
  gap: 10px;
  flex-wrap: wrap;
}

.tip-text {
  margin: 0;
  font-size: 12px;
  color: #E6A23C;
}

@media (max-width: 1200px) {
  .main-content {
    flex-direction: column;
  }
  
  .left-panel {
    max-width: none;
  }
  
  .detail-grid {
    grid-template-columns: 1fr;
  }
}

/* 添加设备弹出框样式 */
.form-tip {
  font-size: 12px;
  color: #999;
  margin-top: 5px;
  line-height: 1.4;
}

/* 用户信息显示样式 */
.device-user-info {
  font-size: 12px;
  color: #606266;
  margin: 2px 0;
}

.user-label {
  color: #909399;
  margin-right: 4px;
}

.user-name {
  color: #409EFF;
  font-weight: 500;
}

/* 设备别名样式 */
.device-alias {
  color: #606266;
  font-size: 12px;
  font-weight: 400;
}

/* 卡片头部样式 */
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

/* 房间选择容器样式 */
.room-select-container {
  display: flex;
  align-items: center;
  width: 100%;
}

/* 表单提示样式 */
.form-tip {
  font-size: 12px;
  color: #909399;
  margin-top: 5px;
  line-height: 1.4;
}

/* 房间跳转链接按钮样式 */
.room-link-btn {
  margin-left: 8px !important;
  padding: 0 4px !important;
  font-size: 12px !important;
  color: #409EFF !important;
}

/* 移动端适配 */
@media (max-width: 768px) {
  /* 内容容器移动端适配 */
  .content-container {
    padding: 0;
  }
  
  /* 移动端卡片适配 */
  ::v-deep .el-card {
    border-radius: 0;
  }
  
  ::v-deep .el-card__body {
    padding: 0 !important;
  }
  
  /* 弹框适配 */
  ::v-deep .el-dialog {
    width: 90% !important;
    min-width: 320px !important;
    max-width: 400px !important;
    margin-top: 10vh !important;
  }
  
  /* 页面布局适配 */
  .page-header {
    padding: 15px;
    flex-direction: column;
    gap: 10px;
    align-items: stretch;
  }
  
  .connection-stats {
    padding: 15px;
  }
  
  .main-content {
    padding: 15px;
    gap: 15px;
    flex-direction: column;
  }
  
  .left-panel {
    max-width: none;
  }
  
  /* 统计卡片适配 */
  .stats-content {
    flex-wrap: wrap;
    height: auto;
    padding: 10px;
  }
  
  .stat-item {
    padding: 10px 15px;
    min-width: 80px;
  }
}


</style>

