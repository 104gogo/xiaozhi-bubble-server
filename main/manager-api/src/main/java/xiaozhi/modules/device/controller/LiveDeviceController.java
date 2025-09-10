package xiaozhi.modules.device.controller;

import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import xiaozhi.common.utils.Result;
import xiaozhi.modules.device.dto.AddLiveDeviceDTO;
import xiaozhi.modules.device.dto.DeviceMessageDTO;
import xiaozhi.modules.device.dto.LiveControlDTO;
import xiaozhi.modules.device.dto.LiveDeviceSyncDTO;
import xiaozhi.modules.device.service.LiveDeviceService;
import xiaozhi.modules.device.vo.LiveDeviceVO;
import xiaozhi.modules.device.vo.DeviceLiveStatusVO;

import java.util.List;
import java.util.Map;

/**
 * 实时设备管理
 *
 * @since 1.0.0
 */
@Slf4j
@RestController
@RequestMapping("device/live")
@Tag(name = "实时设备管理")
@AllArgsConstructor
public class LiveDeviceController {
    private final LiveDeviceService liveDeviceService;

    @GetMapping("list")
    @Operation(summary = "获取设备列表")
    public Result<List<LiveDeviceVO>> getDeviceList(@RequestParam(required = false) Boolean onlineOnly) {
        List<LiveDeviceVO> list = liveDeviceService.getDeviceList(onlineOnly);
        return new Result<List<LiveDeviceVO>>().ok(list);
    }

    @GetMapping("statistics")
    @Operation(summary = "获取设备统计信息")
    public Result<Map<String, Object>> getDeviceStatistics() {
        Map<String, Object> statistics = liveDeviceService.getDeviceStatistics();
        return new Result<Map<String, Object>>().ok(statistics);
    }

    @PostMapping("sync/connected")
    @Operation(summary = "同步设备连接信息")
    public Result<Void> syncDeviceConnected(@Valid @RequestBody LiveDeviceSyncDTO syncDTO) {
        log.info("收到设备连接同步请求: deviceId={}, macAddress={}", syncDTO.getDeviceId(), syncDTO.getMacAddress());
        liveDeviceService.syncDeviceConnected(syncDTO);
        return new Result<Void>().ok(null);
    }

    @PostMapping("sync/disconnected")
    @Operation(summary = "同步设备断开信息")
    public Result<Void> syncDeviceDisconnected(@Valid @RequestBody LiveDeviceSyncDTO syncDTO) {
        log.info("收到设备断开同步请求: deviceId={}, macAddress={}", syncDTO.getDeviceId(), syncDTO.getMacAddress());
        liveDeviceService.syncDeviceDisconnected(syncDTO);
        return new Result<Void>().ok(null);
    }

    @GetMapping("{deviceId}")
    @Operation(summary = "根据设备ID获取设备信息")
    public Result<LiveDeviceVO> getDeviceById(@PathVariable String deviceId) {
        LiveDeviceVO device = liveDeviceService.getDeviceById(deviceId);
        return new Result<LiveDeviceVO>().ok(device);
    }
    
    @PostMapping("send-message")
    @Operation(summary = "发送消息到设备")
    public Result<Void> sendMessageToDevice(@Valid @RequestBody DeviceMessageDTO messageDTO) {
        log.info("收到发送消息请求: deviceId={}, messageType={}, content={}", 
                messageDTO.getDeviceId(), messageDTO.getMessageType(), messageDTO.getContent());
        
        boolean success = liveDeviceService.sendMessageToDevice(messageDTO);
        if (success) {
            return new Result<Void>().ok(null);
        } else {
            return new Result<Void>().error("消息发送失败，设备可能不在线或xiaozhi-server不可用");
        }
    }
    
    @GetMapping("status")
    @Operation(summary = "获取设备直播状态列表")
    public Result<List<DeviceLiveStatusVO>> getDeviceLiveStatusList() {
        log.info("收到获取设备直播状态列表请求");
        
        List<DeviceLiveStatusVO> statusList = liveDeviceService.getDeviceLiveStatusList();
        return new Result<List<DeviceLiveStatusVO>>().ok(statusList);
    }
    
    @PostMapping("add")
    @Operation(summary = "手动添加设备")
    public Result<Void> addDevice(@Valid @RequestBody AddLiveDeviceDTO addDeviceDTO) {
        log.info("收到添加设备请求: deviceId={}, alias={}", addDeviceDTO.getDeviceId(), addDeviceDTO.getAlias());
        
        boolean success = liveDeviceService.addDevice(addDeviceDTO);
        if (success) {
            return new Result<Void>().ok(null);
        } else {
            return new Result<Void>().error("设备添加失败，可能已被其他用户绑定");
        }
    }
}
