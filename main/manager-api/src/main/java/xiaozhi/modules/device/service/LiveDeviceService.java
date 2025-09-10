package xiaozhi.modules.device.service;

import com.baomidou.mybatisplus.extension.service.IService;
import xiaozhi.modules.device.dto.AddLiveDeviceDTO;
import xiaozhi.modules.device.dto.DeviceMessageDTO;
import xiaozhi.modules.device.dto.LiveControlDTO;
import xiaozhi.modules.device.dto.LiveDeviceSyncDTO;
import xiaozhi.modules.device.entity.LiveDeviceEntity;
import xiaozhi.modules.device.vo.LiveDeviceVO;
import xiaozhi.modules.device.vo.DeviceLiveStatusVO;

import java.util.List;
import java.util.Map;

/**
 * 实时设备连接信息 Service
 */
public interface LiveDeviceService extends IService<LiveDeviceEntity> {
    
    /**
     * 获取设备列表
     * @param onlineOnly 是否只查询在线设备
     * @return 设备列表
     */
    List<LiveDeviceVO> getDeviceList(Boolean onlineOnly);
    
    /**
     * 根据设备ID获取设备信息
     * @param deviceId 设备ID
     * @return 设备信息
     */
    LiveDeviceVO getDeviceById(String deviceId);
    
    /**
     * 获取设备统计信息
     * @return 统计信息
     */
    Map<String, Object> getDeviceStatistics();
    
    /**
     * 同步设备连接信息
     * @param syncDTO 同步数据
     */
    void syncDeviceConnected(LiveDeviceSyncDTO syncDTO);
    
    /**
     * 同步设备断开信息
     * @param syncDTO 同步数据
     */
    void syncDeviceDisconnected(LiveDeviceSyncDTO syncDTO);
    
    /**
     * 发送消息到设备
     * @param messageDTO 消息数据
     * @return 是否发送成功
     */
    boolean sendMessageToDevice(DeviceMessageDTO messageDTO);
    
    /**
     * 获取设备bubbble状态列表
     * @return 设备bubbble状态列表
     */
    List<DeviceLiveStatusVO> getDeviceLiveStatusList();
    
    /**
     * 手动添加设备并绑定到当前用户
     * @param addDeviceDTO 添加设备信息
     * @return 是否添加成功
     */
    boolean addDevice(AddLiveDeviceDTO addDeviceDTO);
    
    /**
     * 删除bubbble设备
     * 管理员可以删除任何用户的设备，普通用户只能删除自己的设备
     * @param deviceId 设备ID
     * @return 是否删除成功
     */
    boolean deleteLiveDevice(String deviceId);
    
    /**
     * 获取指定用户的bubbble设备数量
     * @param userId 用户ID
     * @return bubbble设备数量
     */
    Long selectLiveDeviceCountByUserId(Long userId);
    
    /**
     * 更新设备状态
     * @param statusUpdateDTO 设备状态更新DTO
     * @return 是否成功
     */
    boolean updateDeviceStatus(xiaozhi.modules.device.dto.DeviceStatusUpdateDTO statusUpdateDTO);
}
