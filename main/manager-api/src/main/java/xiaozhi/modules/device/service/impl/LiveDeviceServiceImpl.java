package xiaozhi.modules.device.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import xiaozhi.modules.device.dao.LiveDeviceDao;
import xiaozhi.modules.device.dto.AddLiveDeviceDTO;
import xiaozhi.modules.device.dto.DeviceMessageDTO;
import xiaozhi.modules.device.dto.LiveDeviceSyncDTO;
import xiaozhi.modules.device.entity.LiveDeviceEntity;
import xiaozhi.modules.device.service.LiveDeviceService;
import xiaozhi.modules.device.vo.LiveDeviceVO;
import xiaozhi.modules.device.vo.DeviceLiveStatusVO;
import xiaozhi.common.user.UserDetail;
import xiaozhi.modules.security.user.SecurityUser;
import xiaozhi.modules.sys.service.SysUserUtilService;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 实时设备连接信息 Service实现
 */
@Slf4j
@Service
public class LiveDeviceServiceImpl extends ServiceImpl<LiveDeviceDao, LiveDeviceEntity> implements LiveDeviceService {
    
    @Value("${xiaozhi.server.url:http://localhost:8203}")
    private String xiaozhiServerUrl;
    
    private final RestTemplate restTemplate = new RestTemplate();
    
    
    @Autowired
    private SysUserUtilService sysUserUtilService;
    
    @Override
    public List<LiveDeviceVO> getDeviceList(Boolean onlineOnly) {
        LambdaQueryWrapper<LiveDeviceEntity> wrapper = new LambdaQueryWrapper<>();
        
        // 获取当前用户信息
        UserDetail user = SecurityUser.getUser();
        
        // 非超级管理员只能查看自己的设备
        if (user.getSuperAdmin() == null || user.getSuperAdmin() != 1) {
            wrapper.eq(LiveDeviceEntity::getUserId, user.getId());
        }
        
        // 如果只查询在线设备
        if (onlineOnly != null && onlineOnly) {
            wrapper.eq(LiveDeviceEntity::getIsOnline, 1);
        }
        
        // 按最后连接时间倒序排列
        wrapper.orderByDesc(LiveDeviceEntity::getLastConnectedAt);
        
        List<LiveDeviceEntity> entityList = this.list(wrapper);
        
        return entityList.stream().map(entity -> {
            LiveDeviceVO vo = new LiveDeviceVO();
            BeanUtils.copyProperties(entity, vo);
            
            // 超级管理员模式下，添加用户信息
            if (user.getSuperAdmin() != null && user.getSuperAdmin() == 1 && entity.getUserId() != null) {
                sysUserUtilService.assignUsername(entity.getUserId(), username -> {
                    vo.setUsername(username);
                });
            }
            
            return vo;
        }).collect(Collectors.toList());
    }
    
    @Override
    public LiveDeviceVO getDeviceById(String deviceId) {
        LambdaQueryWrapper<LiveDeviceEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(LiveDeviceEntity::getDeviceId, deviceId);
        
        // 获取当前用户信息
        UserDetail user = SecurityUser.getUser();
        
        // 非超级管理员只能查看自己的设备
        if (user.getSuperAdmin() == null || user.getSuperAdmin() != 1) {
            wrapper.eq(LiveDeviceEntity::getUserId, user.getId());
        }
        
        LiveDeviceEntity entity = this.getOne(wrapper);
        if (entity == null) {
            return null;
        }
        
        LiveDeviceVO vo = new LiveDeviceVO();
        BeanUtils.copyProperties(entity, vo);
        
        // 超级管理员模式下，添加用户信息
        UserDetail currentUser = SecurityUser.getUser();
        if (currentUser.getSuperAdmin() != null && currentUser.getSuperAdmin() == 1 && entity.getUserId() != null) {
            sysUserUtilService.assignUsername(entity.getUserId(), username -> {
                vo.setUsername(username);
            });
        }
        
        return vo;
    }
    
    @Override
    public Map<String, Object> getDeviceStatistics() {
        UserDetail user = SecurityUser.getUser();
        
        // 超级管理员查看所有设备统计
        if (user.getSuperAdmin() != null && user.getSuperAdmin() == 1) {
            return baseMapper.getDeviceStatistics();
        } else {
            // 普通用户只查看自己的设备统计
            return baseMapper.getDeviceStatisticsByUserId(user.getId());
        }
    }
    
    @Override
    public void syncDeviceConnected(LiveDeviceSyncDTO syncDTO) {
        LambdaQueryWrapper<LiveDeviceEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(LiveDeviceEntity::getDeviceId, syncDTO.getDeviceId());
        
        LiveDeviceEntity entity = this.getOne(wrapper);
        
        if (entity == null) {
            // 设备不存在，只记录日志，不创建新记录
            // 设备必须通过管理界面手动添加，确保有正确的用户关联
            log.warn("Received a connection synchronization request from an unregistered device {}, ignoring the request.", syncDTO.getDeviceId());
            return;
        }
        
        // 现有设备，更新连接次数和状态
        entity.setConnectionCount(entity.getConnectionCount() + 1);
        
        // 更新设备连接信息
        entity.setMacAddress(syncDTO.getMacAddress());
        entity.setClientIp(syncDTO.getClientIp());
        entity.setSessionId(syncDTO.getSessionId());
        entity.setIsOnline(1);
        
        if (syncDTO.getLastConnectedAt() != null) {
            entity.setLastConnectedAt(LocalDateTime.parse(syncDTO.getLastConnectedAt(), 
                DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        } else {
            entity.setLastConnectedAt(LocalDateTime.now());
        }
        
        // 更新设备硬件信息（如果提供了）
        if (syncDTO.getBoard() != null) {
            entity.setBoard(syncDTO.getBoard());
        }
        if (syncDTO.getAppVersion() != null) {
            entity.setAppVersion(syncDTO.getAppVersion());
        }
        if (syncDTO.getAudioFormat() != null) {
            entity.setAudioFormat(syncDTO.getAudioFormat());
        }
        if (syncDTO.getWebsocketUrl() != null) {
            entity.setWebsocketUrl(syncDTO.getWebsocketUrl());
        }
        
        // 更新设备状态信息（如果提供了）
        if (syncDTO.getAudioSpeakerVolume() != null) {
            entity.setAudioSpeakerVolume(syncDTO.getAudioSpeakerVolume());
        }
        if (syncDTO.getScreenBrightness() != null) {
            entity.setScreenBrightness(syncDTO.getScreenBrightness());
        }
        if (syncDTO.getScreenTheme() != null) {
            entity.setScreenTheme(syncDTO.getScreenTheme());
        }
        if (syncDTO.getBatteryLevel() != null) {
            entity.setBatteryLevel(syncDTO.getBatteryLevel());
        }
        if (syncDTO.getBatteryCharging() != null) {
            entity.setBatteryCharging(syncDTO.getBatteryCharging());
        }
        if (syncDTO.getNetworkType() != null) {
            entity.setNetworkType(syncDTO.getNetworkType());
        }
        if (syncDTO.getNetworkSsid() != null) {
            entity.setNetworkSsid(syncDTO.getNetworkSsid());
        }
        if (syncDTO.getNetworkCarrier() != null) {
            entity.setNetworkCarrier(syncDTO.getNetworkCarrier());
        }
        
        entity.setUpdatedAt(LocalDateTime.now());
        
        this.updateById(entity);
        log.info("设备 {} 连接状态同步完成，连接次数: {}", syncDTO.getDeviceId(), entity.getConnectionCount());
    }
    
    @Override
    public void syncDeviceDisconnected(LiveDeviceSyncDTO syncDTO) {
        LambdaQueryWrapper<LiveDeviceEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(LiveDeviceEntity::getDeviceId, syncDTO.getDeviceId());
        
        LiveDeviceEntity entity = this.getOne(wrapper);
        
        if (entity != null) {
            entity.setIsOnline(0);
            
            if (syncDTO.getLastDisconnectedAt() != null) {
                entity.setLastDisconnectedAt(LocalDateTime.parse(syncDTO.getLastDisconnectedAt(), 
                    DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            } else {
                entity.setLastDisconnectedAt(LocalDateTime.now());
            }
            
            // 计算本次连接时长
            if (entity.getLastConnectedAt() != null && entity.getLastDisconnectedAt() != null) {
                long duration = java.time.Duration.between(entity.getLastConnectedAt(), entity.getLastDisconnectedAt()).getSeconds();
                entity.setTotalDuration((entity.getTotalDuration() != null ? entity.getTotalDuration() : 0L) + duration);
            }
            
            entity.setUpdatedAt(LocalDateTime.now());
            
            this.updateById(entity);
        }
    }
    
    /**
     * 检查用户是否有权限操作指定设备
     * @param deviceId 设备ID
     * @return 是否有权限
     */
    private boolean checkDevicePermission(String deviceId) {
        UserDetail user = SecurityUser.getUser();
        
        // 超级管理员有所有权限
        if (user.getSuperAdmin() != null && user.getSuperAdmin() == 1) {
            return true;
        }
        
        // 检查设备是否属于当前用户
        LambdaQueryWrapper<LiveDeviceEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(LiveDeviceEntity::getDeviceId, deviceId);
        wrapper.eq(LiveDeviceEntity::getUserId, user.getId());
        
        LiveDeviceEntity device = this.getOne(wrapper);
        return device != null;
    }
    
    @Override
    public boolean sendMessageToDevice(DeviceMessageDTO messageDTO) {
        // 检查权限
        if (!checkDevicePermission(messageDTO.getDeviceId())) {
            log.warn("用户 {} 没有权限操作设备 {}", SecurityUser.getUserId(), messageDTO.getDeviceId());
            return false;
        }
        try {
            // 构建发送给xiaozhi-server的请求数据
            Map<String, Object> requestData = new HashMap<>();
            requestData.put("deviceId", messageDTO.getDeviceId());
            requestData.put("content", messageDTO.getContent());
            requestData.put("messageType", messageDTO.getMessageType());
            requestData.put("sender", messageDTO.getSender());
            requestData.put("timestamp", System.currentTimeMillis());
            
            // 设置请求头
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            
            HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestData, headers);
            
            // 调用xiaozhi-server的API
            String url = xiaozhiServerUrl + "/api/device/send-message";
            @SuppressWarnings("unchecked")
            ResponseEntity<Map<String, Object>> response = restTemplate.postForEntity(url, request, (Class<Map<String, Object>>) (Class<?>) Map.class);
            
            if (response.getStatusCode().is2xxSuccessful()) {
                Map<String, Object> responseBody = response.getBody();
                if (responseBody != null && "success".equals(responseBody.get("status"))) {
                    log.info("Message sent successfully: deviceId={}, messageType={}", messageDTO.getDeviceId(), messageDTO.getMessageType());
                    return true;
                } else {
                    log.warn("xiaozhi-server returned an error: {}", responseBody);
                    return false;
                }
            } else {
                log.error("Failed to call xiaozhi-server, HTTP status code: {}", response.getStatusCode());
                return false;
            }
            
        } catch (org.springframework.web.client.ResourceAccessException e) {
            // 连接异常（如xiaozhi-server未启动）
            log.warn("xiaozhi-server service is unavailable, unable to send message to device: deviceId={}, error={}", messageDTO.getDeviceId(), e.getMessage());
            return false;
        } catch (Exception e) {
            log.error("An exception occurred while sending a message to xiaozhi-server: deviceId={}, error={}", messageDTO.getDeviceId(), e.getMessage(), e);
            return false;
        }
    }
    
    @Override
    public List<DeviceLiveStatusVO> getDeviceLiveStatusList() {
        try {
            UserDetail user = SecurityUser.getUser();
            
            // 调用xiaozhi-server的API获取设备状态
            String url = xiaozhiServerUrl + "/api/device/status";
            @SuppressWarnings("unchecked")
            ResponseEntity<Map<String, Object>> response = restTemplate.getForEntity(url, (Class<Map<String, Object>>) (Class<?>) Map.class);
            
            if (response.getStatusCode().is2xxSuccessful()) {
                Map<String, Object> responseBody = response.getBody();
                if (responseBody != null && "success".equals(responseBody.get("status"))) {
                    @SuppressWarnings("unchecked")
                    List<Map<String, Object>> dataList = (List<Map<String, Object>>) responseBody.get("data");
                    if (dataList != null) {
                        return dataList.stream()
                            .map(data -> {
                                DeviceLiveStatusVO vo = new DeviceLiveStatusVO();
                                vo.setDeviceId((String) data.get("device_id"));
                                
                                // 处理在线状态
                                Object isOnline = data.get("is_online");
                                if (isOnline instanceof Boolean) {
                                    vo.setIsOnline((Boolean) isOnline);
                                }
                                
                                return vo;
                            })
                            // 过滤用户权限：超级管理员看所有设备，普通用户只看自己的设备
                            .filter(vo -> {
                                if (user.getSuperAdmin() != null && user.getSuperAdmin() == 1) {
                                    return true; // 超级管理员看所有设备
                                } else {
                                    return checkDevicePermission(vo.getDeviceId()); // 普通用户只看自己的设备
                                }
                            })
                            .collect(Collectors.toList());
                    }
                } else {
                    log.warn("xiaozhi-server returned an error: {}", responseBody);
                }
            } else {
                log.error("Failed to retrieve status by calling xiaozhi-server, HTTP status code: {}", response.getStatusCode());
            }
            
        } catch (org.springframework.web.client.ResourceAccessException e) {
            // 连接异常（如xiaozhi-server未启动），记录警告日志但不抛出异常
            log.warn("xiaozhi-server service is unavailable, unable to retrieve device status: {}", e.getMessage());
        } catch (Exception e) {
            log.error("An exception occurred while retrieving device status: error={}", e.getMessage(), e);
        }
        
        return List.of(); // 返回空列表
    }
    
    @Override
    public boolean addDevice(AddLiveDeviceDTO addDeviceDTO) {
        try {
            // 获取当前用户信息
            UserDetail user = SecurityUser.getUser();
            
            // 检查设备是否已存在
            LambdaQueryWrapper<LiveDeviceEntity> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(LiveDeviceEntity::getDeviceId, addDeviceDTO.getDeviceId());
            LiveDeviceEntity existingDevice = this.getOne(wrapper);
            
            if (existingDevice != null) {
                // 设备已存在，检查是否已经绑定到其他用户
                if (existingDevice.getUserId() != null && !user.getId().equals(existingDevice.getUserId())) {
                    log.warn("设备 {} 已被其他用户绑定", addDeviceDTO.getDeviceId());
                    return false;
                }
                
                // 如果设备存在但未绑定用户，则绑定到当前用户
                if (existingDevice.getUserId() == null) {
                    existingDevice.setUserId(user.getId());
                    if (addDeviceDTO.getAlias() != null && !addDeviceDTO.getAlias().trim().isEmpty()) {
                        existingDevice.setAlias(addDeviceDTO.getAlias());
                    }
                    existingDevice.setUpdatedAt(LocalDateTime.now());
                    this.updateById(existingDevice);
                    log.info("设备 {} 已绑定到用户 {}", addDeviceDTO.getDeviceId(), user.getId());
                    return true;
                }
                
                // 设备已经绑定到当前用户，更新别名
                if (addDeviceDTO.getAlias() != null && !addDeviceDTO.getAlias().trim().isEmpty()) {
                    existingDevice.setAlias(addDeviceDTO.getAlias());
                }
                existingDevice.setUpdatedAt(LocalDateTime.now());
                this.updateById(existingDevice);
                log.info("设备 {} 信息已更新", addDeviceDTO.getDeviceId());
                return true;
            } else {
                // 设备不存在，创建新设备记录
                LiveDeviceEntity newDevice = new LiveDeviceEntity();
                newDevice.setDeviceId(addDeviceDTO.getDeviceId());
                newDevice.setUserId(user.getId());
                newDevice.setAlias(addDeviceDTO.getAlias());
                newDevice.setIsOnline(0); // 默认离线
                newDevice.setConnectionCount(0);
                newDevice.setTotalDuration(0L);
                newDevice.setCreatedAt(LocalDateTime.now());
                newDevice.setUpdatedAt(LocalDateTime.now());
                
                this.save(newDevice);
                log.info("新设备 {} 已添加并绑定到用户 {}", addDeviceDTO.getDeviceId(), user.getId());
                return true;
            }
            
        } catch (Exception e) {
            log.error("添加设备失败: deviceId={}, error={}", addDeviceDTO.getDeviceId(), e.getMessage(), e);
            return false;
        }
    }
    
    @Override
    public boolean deleteLiveDevice(String deviceId) {
        try {
            // 获取当前用户信息
            UserDetail user = SecurityUser.getUser();
            
            // 构建查询条件
            LambdaQueryWrapper<LiveDeviceEntity> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(LiveDeviceEntity::getDeviceId, deviceId);
            
            // 非超级管理员只能删除自己的设备
            if (user.getSuperAdmin() == null || user.getSuperAdmin() != 1) {
                wrapper.eq(LiveDeviceEntity::getUserId, user.getId());
            }
            
            // 查询设备是否存在
            LiveDeviceEntity device = this.getOne(wrapper);
            if (device == null) {
                log.warn("设备不存在或用户 {} 没有权限删除设备 {}", user.getId(), deviceId);
                return false;
            }
            
            // 删除设备
            boolean deleted = this.remove(wrapper);
            if (deleted) {
                log.info("用户 {} 成功删除设备 {}", user.getId(), deviceId);
                return true;
            } else {
                log.error("删除设备 {} 失败", deviceId);
                return false;
            }
            
        } catch (Exception e) {
            log.error("删除设备失败: deviceId={}, error={}", deviceId, e.getMessage(), e);
            return false;
        }
    }
    
    @Override
    public Long selectLiveDeviceCountByUserId(Long userId) {
        LambdaQueryWrapper<LiveDeviceEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(LiveDeviceEntity::getUserId, userId);
        return this.count(wrapper);
    }
    
    @Override
    public boolean updateDeviceStatus(xiaozhi.modules.device.dto.DeviceStatusUpdateDTO statusUpdateDTO) {
        try {
            String deviceId = statusUpdateDTO.getDeviceId();
            String controlType = statusUpdateDTO.getControlType();
            Object value = statusUpdateDTO.getValue();
            Boolean success = statusUpdateDTO.getSuccess();
            
            if (deviceId == null || controlType == null || success == null) {
                log.warn("设备状态更新参数不完整: deviceId={}, controlType={}, success={}", deviceId, controlType, success);
                return false;
            }
            
            // 只有成功的状态更新才保存到数据库
            if (!success) {
                log.info("设备状态更新失败，不更新数据库: deviceId={}, controlType={}", deviceId, controlType);
                return true; // 返回true表示消息处理成功，但不更新数据库
            }
            
            // 查找设备
            LambdaQueryWrapper<LiveDeviceEntity> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(LiveDeviceEntity::getDeviceId, deviceId);
            LiveDeviceEntity device = this.getOne(wrapper);
            
            if (device == null) {
                log.warn("设备状态更新失败，设备不存在: deviceId={}", deviceId);
                return false;
            }
            
            // 根据控制类型更新对应字段
            boolean updated = false;
            switch (controlType) {
                case "audio_speaker_volume":
                    if (value instanceof Number) {
                        device.setAudioSpeakerVolume(((Number) value).intValue());
                        updated = true;
                    }
                    break;
                case "screen_brightness":
                    if (value instanceof Number) {
                        device.setScreenBrightness(((Number) value).intValue());
                        updated = true;
                    }
                    break;
                // 可以继续添加其他控制类型
                default:
                    log.debug("未知的控制类型: {}", controlType);
                    break;
            }
            
            // 如果有更新则保存到数据库
            if (updated) {
                device.setUpdatedAt(LocalDateTime.now());
                this.updateById(device);
                log.info("设备状态已更新: deviceId={}, controlType={}, value={}", deviceId, controlType, value);
                return true;
            } else {
                log.warn("设备状态更新失败，未识别的控制类型或数据类型: deviceId={}, controlType={}, value={}", deviceId, controlType, value);
                return false;
            }
            
        } catch (Exception e) {
            log.error("设备状态更新异常: {}", e.getMessage(), e);
            return false;
        }
    }
    
}
